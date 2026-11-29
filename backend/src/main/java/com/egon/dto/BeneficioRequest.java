package com.egon.dto;

import com.egon.model.TipoBeneficio;

import jakarta.validation.constraints.NotNull;

/** Um benefício no formulário da vantagem (multipart: beneficios[i].tipo/valor/categoria). Quem confere as regras de cada tipo é o serviço. */
public record BeneficioRequest(@NotNull(message = "Escolha o tipo do benefício.") TipoBeneficio tipo, Integer valor,
        String categoria) {

    public BeneficioRequest {
        categoria = Campos.aparar(categoria);
    }

}
