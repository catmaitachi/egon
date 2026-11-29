package com.egon.service;

import java.util.List;

import com.egon.model.DataComemorativa;

/** Os valores de uma versão das configurações (2.1). Imutável: quem lê nunca vê uma troca pela metade. */
public record Configuracoes(int cotaSemestral, int validadeCupomDias, int percentualMaximoBeneficios,
        boolean estornarAoExpirar, List<DataComemorativa> datasComemorativas, RegrasPadrao regrasPadrao) {

    public Configuracoes {
        datasComemorativas = List.copyOf(datasComemorativas);
    }

}
