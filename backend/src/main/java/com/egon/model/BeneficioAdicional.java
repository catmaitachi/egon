package com.egon.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** O decorator abstrato: guarda a oferta envolvida e repassa tudo a ela. Cada subclasse muda só o que acrescenta. */
public abstract class BeneficioAdicional implements OfertaVantagem {

    protected final OfertaVantagem envolvida;

    protected BeneficioAdicional(OfertaVantagem envolvida) {
        this.envolvida = envolvida;
    }

    @Override
    public int custo(LocalDate dia) {
        return envolvida.custo(dia);
    }

    @Override
    public String descricao() {
        return envolvida.descricao();
    }

    @Override
    public List<String> beneficios() {
        return envolvida.beneficios();
    }

    @Override
    public void aoConfirmarUso(ContextoUso ctx, Resgate resgate) {
        envolvida.aoConfirmarUso(ctx, resgate);
    }

    /** Os benefícios de dentro, mais este no fim: a lista sai na ordem do cadastro. */
    protected List<String> mais(String este) {
        List<String> lista = new ArrayList<>(envolvida.beneficios());
        lista.add(este);
        return List.copyOf(lista);
    }

}
