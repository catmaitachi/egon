package com.egon.model;

import com.egon.exception.ApiException;

/**
 * State (2.3): o que cada operação faz depende do estado do resgate. Por padrão toda operação é
 * proibida; cada estado sobrescreve só as transições que permite, define o próximo estado e
 * executa a ação dela. Os estados não guardam nada: o resgate é passado em cada chamada.
 */
public interface EstadoResgate {

    default void gerarCupom(Resgate resgate, String codigo, ContextoUso ctx) {
        throw ApiException.transicaoInvalida();
    }

    /** {@code false} quando a validade já tinha passado: o resgate expirou nesta chamada em vez de ser confirmado. */
    default boolean confirmar(Resgate resgate, ContextoUso ctx) {
        throw ApiException.transicaoInvalida();
    }

    default void cancelar(Resgate resgate, ContextoUso ctx) {
        throw ApiException.transicaoInvalida();
    }

    default void expirar(Resgate resgate, ContextoUso ctx) {
        throw ApiException.transicaoInvalida();
    }

}
