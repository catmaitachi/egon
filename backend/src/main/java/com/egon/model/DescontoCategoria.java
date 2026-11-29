package com.egon.model;

import java.util.List;

/** Desconto na loja numa categoria (ex.: 15% em papelaria). Não muda o custo em Egos: acrescenta à descrição. */
public final class DescontoCategoria extends BeneficioAdicional {

    private final String texto;

    public DescontoCategoria(OfertaVantagem envolvida, int percentual, String categoria) {
        super(envolvida);
        this.texto = percentual + "% de desconto em " + categoria;
    }

    @Override
    public String descricao() {
        return envolvida.descricao() + " Inclui " + texto + ".";
    }

    @Override
    public List<String> beneficios() {
        return mais(texto);
    }

}
