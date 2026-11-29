package com.egon.model;

import java.util.List;

/** A loja entrega sem custo. Só acrescenta o benefício à lista. */
public final class EntregaGratuita extends BeneficioAdicional {

    public EntregaGratuita(OfertaVantagem envolvida) {
        super(envolvida);
    }

    @Override
    public List<String> beneficios() {
        return mais("Entrega grátis");
    }

}
