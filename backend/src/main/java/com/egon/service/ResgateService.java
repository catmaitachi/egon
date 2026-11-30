package com.egon.service;

import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import com.egon.dto.CupomResponse;
import com.egon.exception.ApiException;
import com.egon.model.Aluno;
import com.egon.model.Carteira;
import com.egon.model.ContextoUso;
import com.egon.model.OfertaVantagem;
import com.egon.model.Resgate;
import com.egon.model.StatusResgate;
import com.egon.model.Troca;
import com.egon.model.TrocaDebito;
import com.egon.model.Vantagem;
import com.egon.repository.AlunoRepository;
import com.egon.repository.CarteiraRepository;
import com.egon.repository.ResgateRepository;
import com.egon.repository.ProfessorRepository;
import com.egon.repository.TrocaDebitoRepository;
import com.egon.repository.TrocaRepository;
import com.egon.repository.VantagemRepository;
import com.egon.security.ContaLogada;
import com.egon.security.Perfil;
import com.egon.service.TransferenciaNotificada.Aviso;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * HU09 e HU10: o aluno troca Egos por uma vantagem e recebe um cupom; a empresa confere o código e
 * confirma o uso na loja.
 *
 * <p>O custo sai das carteiras do aluno, a de maior saldo primeiro, e o quanto saiu de cada uma
 * fica registrado. Os professores dessas carteiras são travados em ordem de id antes das carteiras
 * (a mesma ordem professor → carteira de envios e repasses): dois resgates ao mesmo tempo não gastam
 * os mesmos Egos e ninguém espera em círculo.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ResgateService {

    private final VantagemRepository vantagens;
    private final AlunoRepository alunos;
    private final ProfessorRepository professores;
    private final CarteiraRepository carteiras;
    private final TrocaRepository trocas;
    private final TrocaDebitoRepository debitos;
    private final ResgateRepository cupons;
    private final ConfiguracaoSistema configuracao;
    private final MovimentoDeEgos carteirasDoResgate;
    private final MontadorDeOferta montador;
    private final TransactionTemplate transacao;
    private final Clock relogio;
    private final ApplicationEventPublisher eventos;

    @Transactional
    public CupomResponse resgatar(UUID idAluno, UUID idVantagem) {
        Vantagem vantagem = vantagens.findById(idVantagem).orElseThrow(ApiException::vantagemNaoEncontrada);
        Aluno aluno = alunos.findById(idAluno).orElseThrow(ApiException::alunoNaoEncontrado);
        // 2.5: cobra o custo de hoje, com os benefícios; o valor cobrado fica gravado na troca.
        OfertaVantagem oferta = montador.montar(vantagem);
        int custo = oferta.custo(montador.hoje());

        List<Carteira> doAluno = new ArrayList<>();
        for (UUID professor : carteiras.professoresDoAluno(idAluno).stream().sorted().toList()) {
            professores.findBloqueadoById(professor).orElseThrow();
            doAluno.add(carteiras.findBloqueadaByAlunoIdAndProfessorId(idAluno, professor).orElseThrow());
        }
        int total = doAluno.stream().mapToInt(Carteira::getSaldo).sum();
        if (total < custo) {
            throw ApiException.saldoParaResgate(total);
        }

        Troca troca = trocas.save(new Troca(agora(), custo, aluno, vantagem));
        int falta = custo;
        doAluno.sort(Comparator.comparingInt(Carteira::getSaldo).reversed()
                .thenComparing(c -> c.getProfessor().getNome()));
        for (Carteira carteira : doAluno) {
            int parte = Math.min(falta, carteira.getSaldo());
            if (parte == 0) {
                continue;
            }
            carteira.debitar(parte);
            debitos.save(new TrocaDebito(troca, carteira.getProfessor(), parte));
            falta -= parte;
            if (falta == 0) {
                break;
            }
        }

        String codigo;
        do {
            codigo = CodigoCupom.novo();
        } while (cupons.existsById(codigo));
        Resgate resgate = new Resgate(troca);
        resgate.gerarCupom(codigo, contexto(oferta));
        CupomResponse resposta = CupomResponse.de(cupons.save(resgate));
        eventos.publishEvent(new CupomNotificado("EMITIDO", resposta, List.of(
                new Aviso(Perfil.ALUNO, idAluno, total - custo),
                new Aviso(Perfil.EMPRESA, vantagem.getEmpresa().getId(), 0))));
        return resposta;
    }

    @Transactional(readOnly = true)
    public List<CupomResponse> doAluno(UUID aluno) {
        return cupons.findByTrocaAlunoIdOrderByTrocaDataDesc(aluno).stream().map(CupomResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public List<CupomResponse> daEmpresa(UUID empresa) {
        return cupons.findByTrocaVantagemEmpresaIdOrderByTrocaDataDesc(empresa).stream().map(CupomResponse::de).toList();
    }

    /** Cupom de outra empresa responde como se não existisse: a empresa só confere os das vantagens dela. */
    @Transactional(readOnly = true)
    public CupomResponse buscar(UUID empresa, String digitado) {
        return cupons.findWithTrocaByCodigo(codigo(digitado))
                .filter(c -> c.getTroca().getVantagem().getEmpresa().getId().equals(empresa))
                .map(CupomResponse::de)
                .orElseThrow(ApiException::cupomNaoEncontrado);
    }

    /** Quem já foi confirmado responde CUPOM_USADO; vencido expira agora e volta {@code expirouAgora}. */
    @Transactional
    public ConfirmacaoResultado confirmar(UUID empresa, String digitado) {
        Resgate resgate = cupons.findBloqueadoByCodigo(codigo(digitado))
                .filter(c -> c.getTroca().getVantagem().getEmpresa().getId().equals(empresa))
                .orElseThrow(ApiException::cupomNaoEncontrado);
        boolean confirmado = resgate.confirmar(contexto(resgate));
        CupomResponse resposta = avisar(resgate, confirmado ? "USADO" : "EXPIRADO");
        return new ConfirmacaoResultado(resposta, !confirmado);
    }

    /** O aluno cancela o próprio resgate; o admin, qualquer um. Para outro aluno o cupom não existe. */
    @Transactional
    public CupomResponse cancelar(ContaLogada quem, String digitado) {
        Resgate resgate = cupons.findBloqueadoByCodigo(codigo(digitado))
                .filter(c -> quem.getPerfil() == Perfil.ADMIN || c.getTroca().getAluno().getId().equals(quem.getId()))
                .orElseThrow(ApiException::cupomNaoEncontrado);
        resgate.cancelar(contexto(resgate));
        return avisar(resgate, "CANCELADO");
    }

    /**
     * Uma vez por dia, logo depois da meia-noite: expira os resgates que passaram da validade. Cada um
     * na sua transação: as travas duram só aquele resgate (uma confirmação ou um cancelamento ao mesmo
     * tempo não fica esperando a tarefa inteira), e um que falha não desfaz os outros.
     */
    @Scheduled(cron = "0 10 0 * * *", zone = "America/Sao_Paulo")
    public void expirarVencidos() {
        for (String codigo : cupons.codigosVencidos(agora())) {
            try {
                transacao.executeWithoutResult(t -> {
                    Resgate resgate = cupons.findBloqueadoByCodigo(codigo).orElseThrow();
                    // Entre a lista e a trava alguém pode ter confirmado ou cancelado.
                    if (resgate.getStatus() == StatusResgate.AGUARDANDO_UTILIZACAO) {
                        resgate.expirar(contexto(resgate));
                        avisar(resgate, "EXPIRADO");
                    }
                });
            } catch (RuntimeException e) {
                log.error("Resgate {} não expirou; fica para a próxima execução", codigo, e);
            }
        }
    }

    /** O aviso sai depois do commit: o aluno com o saldo novo; a empresa também, quando o cupom some da fila dela. */
    private CupomResponse avisar(Resgate resgate, String evento) {
        CupomResponse resposta = CupomResponse.de(resgate);
        UUID aluno = resgate.getTroca().getAluno().getId();
        List<Aviso> avisos = new ArrayList<>(List.of(new Aviso(Perfil.ALUNO, aluno, carteiras.somaPorAluno(aluno))));
        if (!"USADO".equals(evento)) {
            avisos.add(new Aviso(Perfil.EMPRESA, resgate.getTroca().getVantagem().getEmpresa().getId(), 0));
        }
        eventos.publishEvent(new CupomNotificado(evento, resposta, avisos));
        return resposta;
    }

    private ContextoUso contexto(Resgate resgate) {
        return contexto(montador.montar(resgate.getTroca().getVantagem()));
    }

    private ContextoUso contexto(OfertaVantagem oferta) {
        return new ContextoUso(agora(), configuracao.consultar(), carteirasDoResgate, oferta);
    }

    private static String codigo(String digitado) {
        String codigo = CodigoCupom.normalizar(digitado);
        if (codigo == null) {
            throw ApiException.cupomNaoEncontrado();
        }
        return codigo;
    }

    private Instant agora() {
        return relogio.instant().truncatedTo(ChronoUnit.MICROS);
    }

}
