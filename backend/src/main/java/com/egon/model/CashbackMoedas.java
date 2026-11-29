package com.egon.model;

import java.util.List;

/**
 * Parte do que o aluno pagou volta quando a empresa confirma o uso. Não cria Ego: devolve do
 * próprio resgate, e quem limita o total ao valor cobrado é a carteira (ver {@link CarteirasDoResgate}).
 */
public final class CashbackMoedas extends BeneficioAdicional {

    private final int egos;

    public CashbackMoedas(OfertaVantagem envolvida, int egos) {
        super(envolvida);
        this.egos = egos;
    }

    @Override
    public List<String> beneficios() {
        return mais(egos == 1 ? "1 Ego de volta" : egos + " Egos de volta");
    }

    @Override
    public void aoConfirmarUso(ContextoUso ctx, Resgate resgate) {
        envolvida.aoConfirmarUso(ctx, resgate);
        ctx.carteiras().devolver(resgate, egos);
    }

}
