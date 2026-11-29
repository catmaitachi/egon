package com.egon.dto;

import java.util.List;

import com.egon.model.TipoVantagem;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/** Campos de texto do formulário de vantagem (HU08) e os benefícios (2.5); a foto vem à parte, no multipart. */
public record VantagemRequest(
        @NotBlank(message = "Informe o nome da vantagem.")
        @Size(max = 100, message = "Use até 100 caracteres.") String nome,
        @NotBlank(message = "Descreva a vantagem.")
        @Size(max = 1000, message = "Use até 1.000 caracteres.") String descricao,
        @NotNull(message = "Informe o custo.")
        @Positive(message = "O custo precisa ser maior que zero.") Integer custo,
        @NotNull(message = "Escolha o tipo.") TipoVantagem tipo,
        List<@Valid BeneficioRequest> beneficios) {

    public VantagemRequest {
        nome = Campos.aparar(nome);
        descricao = Campos.aparar(descricao);
        // Sem nenhum benefício o multipart nem manda o campo: lista vazia, que na edição apaga os de antes.
        beneficios = beneficios == null ? List.of() : beneficios;
    }

    public VantagemRequest(String nome, String descricao, Integer custo, TipoVantagem tipo) {
        this(nome, descricao, custo, tipo, List.of());
    }

}
