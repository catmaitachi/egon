package com.egon.model;

/**
 * O que o JPA grava na coluna {@code status} (2.3). Cada constante devolve o seu objeto de estado,
 * onde fica o comportamento: o banco guarda um texto simples, e as transições ficam nas classes.
 */
public enum StatusResgate {

    SOLICITADO(new Solicitado()),
    AGUARDANDO_UTILIZACAO(new AguardandoUtilizacao()),
    CONFIRMADO(new Confirmado()),
    CANCELADO(new Cancelado()),
    EXPIRADO(new Expirado());

    private final EstadoResgate estado;

    StatusResgate(EstadoResgate estado) {
        this.estado = estado;
    }

    public EstadoResgate estado() {
        return estado;
    }

}
