package com.egon.model;

import java.time.LocalDate;
import java.util.List;

/** O componente concreto: a vantagem cadastrada, sem nenhum benefício. Fica sempre no centro da cadeia. */
public final class VantagemBase implements OfertaVantagem {

    private final Vantagem vantagem;

    public VantagemBase(Vantagem vantagem) {
        this.vantagem = vantagem;
    }

    @Override
    public int custo(LocalDate dia) {
        return vantagem.getCusto();
    }

    @Override
    public String descricao() {
        return vantagem.getDescricao();
    }

    @Override
    public List<String> beneficios() {
        return List.of();
    }

    @Override
    public void aoConfirmarUso(ContextoUso ctx, Resgate resgate) {
        // A vantagem simples não faz nada além da troca.
    }

}
