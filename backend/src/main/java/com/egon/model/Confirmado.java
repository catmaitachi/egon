package com.egon.model;

import com.egon.exception.ApiException;

/** A troca aconteceu. Fim do ciclo: confirmar de novo diz que já foi usado (o front já trata). */
final class Confirmado implements EstadoResgate {

    @Override
    public boolean confirmar(Resgate resgate, ContextoUso ctx) {
        throw ApiException.cupomUsado();
    }

}
