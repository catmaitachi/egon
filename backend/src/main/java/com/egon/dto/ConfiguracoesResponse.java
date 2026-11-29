package com.egon.dto;

import java.util.List;

import com.egon.model.DataComemorativa;
import com.egon.service.Configuracoes;
import com.egon.service.RegrasPadrao;

public record ConfiguracoesResponse(
        int cotaSemestral,
        int validadeCupomDias,
        int percentualMaximoBeneficios,
        boolean estornarAoExpirar,
        List<DataComemorativa> datasComemorativas,
        RegrasPadrao regrasPadrao) {

    public static ConfiguracoesResponse de(Configuracoes c) {
        return new ConfiguracoesResponse(c.cotaSemestral(), c.validadeCupomDias(), c.percentualMaximoBeneficios(),
                c.estornarAoExpirar(), c.datasComemorativas(), c.regrasPadrao());
    }

}
