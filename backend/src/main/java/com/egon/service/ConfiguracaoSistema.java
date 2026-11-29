package com.egon.service;

import java.time.DateTimeException;
import java.time.MonthDay;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import com.egon.exception.ApiException;
import com.egon.model.DataComemorativa;
import com.egon.model.ParametrosSistema;
import com.egon.repository.ParametrosSistemaRepository;

import jakarta.annotation.PostConstruct;

/**
 * Singleton (2.1): a única fonte das configurações vigentes. O escopo singleton é o do contêiner do
 * Spring, sem {@code getInstance()} (ver {@code Padroes de Projeto.md}). A consulta não toca no banco:
 * devolve o {@link Configuracoes} atual, imutável, guardado numa referência {@code volatile}. A
 * atualização grava e só troca a referência depois do commit; num rollback, nada muda para quem lê.
 */
@Component
public class ConfiguracaoSistema {

    private final ParametrosSistemaRepository parametros;
    private volatile Configuracoes atual;

    public ConfiguracaoSistema(ParametrosSistemaRepository parametros) {
        this.parametros = parametros;
    }

    /** Na subida: os últimos valores salvos, ou os iniciais na primeira vez. */
    @PostConstruct
    public void carregar() {
        atual = de(parametros.findComDatasById(ParametrosSistema.ID)
                .orElseGet(() -> parametros.save(new ParametrosSistema())));
    }

    public Configuracoes consultar() {
        return atual;
    }

    @Transactional
    public Configuracoes atualizar(Configuracoes novos) {
        validarDatas(novos);
        ParametrosSistema gravados = parametros.findComDatasById(ParametrosSistema.ID).orElseGet(ParametrosSistema::new);
        gravados.setCotaSemestral(novos.cotaSemestral());
        gravados.setValidadeCupomDias(novos.validadeCupomDias());
        gravados.setPercentualMaximoBeneficios(novos.percentualMaximoBeneficios());
        gravados.setEstornarAoExpirar(novos.estornarAoExpirar());
        gravados.setDatasComemorativas(new ArrayList<>(novos.datasComemorativas()));
        gravados.setRegrasPadrao(novos.regrasPadrao().paraRegrasMoeda());
        parametros.save(gravados);
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                atual = novos;
            }
        });
        return novos;
    }

    /** 29/02 vale (repete nos anos bissextos); 31/02 não existe; o mesmo dia não entra duas vezes. */
    private static void validarDatas(Configuracoes novos) {
        Set<MonthDay> vistos = new HashSet<>();
        for (DataComemorativa data : novos.datasComemorativas()) {
            MonthDay dia;
            try {
                dia = MonthDay.of(data.mes(), data.dia());
            } catch (DateTimeException e) {
                throw ApiException.dataComemorativaInvalida(data.dia(), data.mes());
            }
            if (!vistos.add(dia)) {
                throw ApiException.dataComemorativaRepetida(data.dia(), data.mes());
            }
        }
    }

    private static Configuracoes de(ParametrosSistema p) {
        return new Configuracoes(p.getCotaSemestral(), p.getValidadeCupomDias(), p.getPercentualMaximoBeneficios(),
                p.isEstornarAoExpirar(), p.getDatasComemorativas(), RegrasPadrao.de(p.getRegrasPadrao()));
    }

}
