package com.egon.model;

import com.egon.exception.ApiException;

/** A validade passou. Fim do ciclo: a empresa que tentar confirmar ouve que o cupom expirou. */
final class Expirado implements EstadoResgate {

    @Override
    public boolean confirmar(Resgate resgate, ContextoUso ctx) {
        throw ApiException.cupomExpirado();
    }

}
