package com.egon.model;

/**
 * O cupom espera a troca na loja. Daqui ele é confirmado pela empresa, cancelado pelo aluno ou
 * expira. Uma confirmação depois da validade expira o resgate na hora, para nenhum cupom vencido
 * ser aceito entre uma execução e outra da tarefa diária.
 */
final class AguardandoUtilizacao implements EstadoResgate {

    @Override
    public boolean confirmar(Resgate resgate, ContextoUso ctx) {
        if (ctx.agora().isAfter(resgate.getValidade())) {
            expirar(resgate, ctx);
            return false;
        }
        resgate.confirmado(ctx.agora());
        ctx.oferta().aoConfirmarUso(ctx, resgate);
        return true;
    }

    @Override
    public void cancelar(Resgate resgate, ContextoUso ctx) {
        ctx.carteiras().estornar(resgate);
        resgate.encerrar(StatusResgate.CANCELADO, ctx.agora());
    }

    @Override
    public void expirar(Resgate resgate, ContextoUso ctx) {
        if (ctx.configuracoes().estornarAoExpirar()) {
            ctx.carteiras().estornar(resgate);
            resgate.encerrar(StatusResgate.EXPIRADO, ctx.agora());
        } else {
            resgate.encerrar(StatusResgate.EXPIRADO, null);
        }
    }

}
