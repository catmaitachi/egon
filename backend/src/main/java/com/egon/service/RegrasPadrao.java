package com.egon.service;

import com.egon.model.RegrasMoeda;

/**
 * As regras de repasse com que um professor nasce (2.1). Imutável, ao contrário da {@link RegrasMoeda}
 * de cada professor: o cadastro cria uma cópia nova, e o professor edita só a dele.
 */
public record RegrasPadrao(boolean permiteRepasse, boolean exigeAprovacao, Integer valorMaximo, Integer limiteMensal,
        boolean mesmoCurso) {

    public static RegrasPadrao de(RegrasMoeda regras) {
        return new RegrasPadrao(regras.isPermiteRepasse(), regras.isExigeAprovacao(), regras.getValorMaximo(),
                regras.getLimiteMensal(), regras.isMesmoCurso());
    }

    public RegrasMoeda paraRegrasMoeda() {
        RegrasMoeda regras = new RegrasMoeda();
        regras.setPermiteRepasse(permiteRepasse);
        regras.setExigeAprovacao(exigeAprovacao);
        regras.setValorMaximo(valorMaximo);
        regras.setLimiteMensal(limiteMensal);
        regras.setMesmoCurso(mesmoCurso);
        return regras;
    }

}
