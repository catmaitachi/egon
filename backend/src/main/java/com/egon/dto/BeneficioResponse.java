package com.egon.dto;

import com.egon.model.BeneficioCadastrado;
import com.egon.model.TipoBeneficio;

/** Para a empresa editar: os benefícios como foram cadastrados. */
public record BeneficioResponse(TipoBeneficio tipo, Integer valor, String categoria) {

    public static BeneficioResponse de(BeneficioCadastrado b) {
        return new BeneficioResponse(b.getTipo(), b.getValor(), b.getCategoria());
    }

}
