package com.egon.model;

import java.time.LocalDate;
import java.util.List;

/**
 * Decorator (2.5): o que o sistema sabe de uma vantagem. O catálogo e o resgate tratam uma vantagem
 * com benefícios exatamente como uma simples; cada decorator acrescenta uma característica.
 */
public interface OfertaVantagem {

    /** Quanto custa no dia dado, em Egos. */
    int custo(LocalDate dia);

    String descricao();

    /** Uma frase por benefício, na ordem do cadastro. */
    List<String> beneficios();

    /** Chamado quando a empresa confirma o uso do cupom (2.3). */
    void aoConfirmarUso(ContextoUso ctx, Resgate resgate);

}
