package com.egon.resgate;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;

import com.egon.Dados;
import com.egon.dto.AlunoCadastroRequest;
import com.egon.dto.EmpresaCadastroRequest;
import com.egon.dto.TransacaoRequest;
import com.egon.dto.VantagemRequest;
import com.egon.exception.ApiException;
import com.egon.model.Professor;
import com.egon.model.TipoVantagem;
import com.egon.repository.AlunoRepository;
import com.egon.repository.CarteiraRepository;
import com.egon.repository.ResgateRepository;
import com.egon.repository.CursoRepository;
import com.egon.repository.InstituicaoRepository;
import com.egon.repository.ProfessorRepository;
import com.egon.repository.TransacaoRepository;
import com.egon.repository.TrocaDebitoRepository;
import com.egon.repository.TrocaRepository;
import com.egon.service.AlunoService;
import com.egon.service.EmpresaService;
import com.egon.service.ResgateService;
import com.egon.service.ConfiguracaoSistema;
import com.egon.service.Configuracoes;
import com.egon.model.StatusResgate;
import com.egon.security.ContaLogada;
import com.egon.security.Perfil;
import org.springframework.jdbc.core.JdbcTemplate;
import java.time.Instant;
import com.egon.service.TransacaoService;
import com.egon.service.VantagemService;

/** Resgates e confirmações ao mesmo tempo, cada um na sua transação de verdade; tudo é apagado no fim. */
@SpringBootTest
class ResgateConcorrenciaTest {

    @Autowired ResgateService resgates;
    @Autowired TransacaoService transacoes;
    @Autowired AlunoService alunoService;
    @Autowired EmpresaService empresas;
    @Autowired VantagemService vantagens;
    @Autowired AlunoRepository alunos;
    @Autowired ProfessorRepository professores;
    @Autowired InstituicaoRepository instituicoes;
    @Autowired CursoRepository cursos;
    @Autowired CarteiraRepository carteiras;
    @Autowired TransacaoRepository transacaoRepository;
    @Autowired ResgateRepository cupons;
    @Autowired ConfiguracaoSistema configuracao;
    @Autowired JdbcTemplate jdbc;
    @Autowired TrocaDebitoRepository debitos;
    @Autowired TrocaRepository trocas;

    private UUID helena;
    private UUID ricardo;
    private UUID ana;
    private UUID livraria;
    private UUID livro;
    private int saldoHelena;
    private int saldoRicardo;

    @BeforeEach
    void preparar() {
        helena = professores.findByCpf(Dados.HELENA).orElseThrow().getId();
        ricardo = professores.findByCpf(Dados.RICARDO).orElseThrow().getId();
        saldoHelena = professores.findById(helena).orElseThrow().getSaldo();
        saldoRicardo = professores.findById(ricardo).orElseThrow().getSaldo();
        ana = alunoService.cadastrar(new AlunoCadastroRequest("Ana Souza", "ana@email.com", Dados.ANA, "1", "Rua A",
                instituicoes.findByCnpj(Dados.HORIZONTE).orElseThrow().getId(),
                cursos.findAllByOrderByNomeAsc().getFirst().getId(), "ana", "segredo123")).id();
        transacoes.enviar(helena, new TransacaoRequest(ana, 100, "Monitoria"));
        transacoes.enviar(ricardo, new TransacaoRequest(ana, 60, "Participação"));
        livraria = empresas.cadastrar(new EmpresaCadastroRequest("Livraria", "45218073000192", "l@livraria.com",
                "livraria", "segredo123")).id();
        livro = vantagens.cadastrar(livraria, new VantagemRequest("Livro", "Um livro", 100, TipoVantagem.PRODUTO),
                new MockMultipartFile("foto", "f.png", "image/png", Dados.PNG)).id();
    }

    @AfterEach
    void limpar() {
        cupons.deleteAll();
        debitos.deleteAll();
        trocas.deleteAll();
        empresas.excluir(livraria);
        transacaoRepository.deleteAll(transacaoRepository.findByAlunoIdOrderByDataDesc(ana));
        carteiras.deleteAll(carteiras.findByAlunoIdOrderByProfessorNomeAsc(ana));
        alunos.deleteById(ana);
        restaurar(helena, saldoHelena);
        restaurar(ricardo, saldoRicardo);
    }

    private void restaurar(UUID id, int saldo) {
        Professor professor = professores.findById(id).orElseThrow();
        professor.setSaldo(saldo);
        professores.save(professor);
    }

    private List<String> simultaneos(List<Callable<?>> chamadas) throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(chamadas.size());
        CountDownLatch largada = new CountDownLatch(1);
        try {
            List<Future<String>> resultados = chamadas.stream().map(chamada -> executor.submit(() -> {
                largada.await();
                try {
                    chamada.call();
                    return "OK";
                } catch (ApiException e) {
                    return e.getCodigo();
                }
            })).toList();
            largada.countDown();
            List<String> codigos = new ArrayList<>();
            for (Future<String> resultado : resultados) {
                codigos.add(resultado.get(30, TimeUnit.SECONDS));
            }
            return codigos;
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    @DisplayName("dois resgates de 100 com 160 de saldo: só um passa e as carteiras nunca ficam negativas")
    void resgatesSimultaneos() throws Exception {
        List<String> resultados = simultaneos(List.of(() -> resgates.resgatar(ana, livro), () -> resgates.resgatar(ana, livro)));

        assertThat(resultados).containsExactlyInAnyOrder("OK", "SALDO_INSUFICIENTE");
        assertThat(carteiras.somaPorAluno(ana)).isEqualTo(60);
        assertThat(trocas.count()).isEqualTo(1);
    }

    @Test
    @DisplayName("duas confirmações do mesmo cupom ao mesmo tempo: uma vale, a outra é CUPOM_USADO")
    void confirmacoesSimultaneas() throws Exception {
        String codigo = resgates.resgatar(ana, livro).codigo();

        List<String> resultados = simultaneos(List.of(() -> resgates.confirmar(livraria, codigo),
                () -> resgates.confirmar(livraria, codigo)));

        assertThat(resultados).containsExactlyInAnyOrder("OK", "CUPOM_USADO");
    }

    @Test
    @DisplayName("cancelar e confirmar o mesmo cupom ao mesmo tempo: só um vale, o outro é TRANSICAO_INVALIDA")
    void cancelarEConfirmarJuntos() throws Exception {
        String codigo = resgates.resgatar(ana, livro).codigo();
        ContaLogada dona = new ContaLogada(ana, Perfil.ALUNO, "Ana Souza", "ana", "x");

        List<String> resultados = simultaneos(List.of(() -> resgates.confirmar(livraria, codigo),
                () -> resgates.cancelar(dona, codigo)));

        assertThat(resultados).containsExactlyInAnyOrder("OK", "TRANSICAO_INVALIDA");
        StatusResgate fim = cupons.findById(codigo).orElseThrow().getStatus();
        assertThat(carteiras.somaPorAluno(ana)).isEqualTo(fim == StatusResgate.CANCELADO ? 160 : 60);
    }

    /** Validade no passado, gravada e commitada. */
    private void vencer(String codigo) {
        jdbc.update("update resgate set validade = ? where codigo = ?", java.sql.Timestamp.from(Instant.now().minusSeconds(60)),
                codigo);
    }

    @Test
    @DisplayName("confirmação tardia fora de transação de teste: a resposta é expirado e o EXPIRADO com estorno fica gravado")
    void confirmacaoTardiaExpira() {
        String codigo = resgates.resgatar(ana, livro).codigo();
        vencer(codigo);

        assertThat(resgates.confirmar(livraria, codigo).expirouAgora()).isTrue();

        assertThat(cupons.findById(codigo).orElseThrow().getStatus()).isEqualTo(StatusResgate.EXPIRADO);
        assertThat(carteiras.somaPorAluno(ana)).isEqualTo(160);
    }

    @Test
    @DisplayName("com estornarAoExpirar desligado, o resgate expira e os Egos continuam gastos")
    void expiraSemEstorno() {
        Configuracoes antes = configuracao.consultar();
        configuracao.atualizar(new Configuracoes(antes.cotaSemestral(), antes.validadeCupomDias(),
                antes.percentualMaximoBeneficios(), false, antes.datasComemorativas(), antes.regrasPadrao()));
        try {
            String codigo = resgates.resgatar(ana, livro).codigo();
            vencer(codigo);

            resgates.expirarVencidos();

            var resgate = cupons.findById(codigo).orElseThrow();
            assertThat(resgate.getStatus()).isEqualTo(StatusResgate.EXPIRADO);
            assertThat(resgate.getDataEstorno()).isNull();
            assertThat(carteiras.somaPorAluno(ana)).isEqualTo(60);
        } finally {
            configuracao.atualizar(antes);
        }
    }

    @Test
    @DisplayName("a tarefa diária expira cada resgate na sua transação: um que falha não desfaz nem trava os outros")
    void expiracaoIsolaFalhas() {
        UUID caneta = vantagens.cadastrar(livraria, new VantagemRequest("Caneta", "Uma caneta", 50, TipoVantagem.PRODUTO),
                new MockMultipartFile("foto", "f.png", "image/png", Dados.PNG)).id();
        String livroCodigo = resgates.resgatar(ana, livro).codigo();
        String canetaCodigo = resgates.resgatar(ana, caneta).codigo();
        vencer(livroCodigo);
        vencer(canetaCodigo);
        // O livro saiu da carteira da Helena e a caneta da do Ricardo: sem a carteira, o estorno da caneta falha.
        jdbc.update("delete from carteira where aluno_id = ? and professor_id = ?", ana, ricardo);

        resgates.expirarVencidos();

        assertThat(cupons.findById(livroCodigo).orElseThrow().getStatus()).isEqualTo(StatusResgate.EXPIRADO);
        assertThat(cupons.findById(canetaCodigo).orElseThrow().getStatus()).isEqualTo(StatusResgate.AGUARDANDO_UTILIZACAO);
        assertThat(carteiras.somaPorAluno(ana)).isEqualTo(100);
    }

}
