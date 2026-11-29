package com.egon.model;

import java.time.temporal.ChronoUnit;

/** O resgate acabou de ser pago: só falta o cupom, com a validade da configuração vigente. */
final class Solicitado implements EstadoResgate {

    @Override
    public void gerarCupom(Resgate resgate, String codigo, ContextoUso ctx) {
        resgate.emitir(codigo, ctx.agora().plus(ctx.configuracoes().validadeCupomDias(), ChronoUnit.DAYS));
    }

}
