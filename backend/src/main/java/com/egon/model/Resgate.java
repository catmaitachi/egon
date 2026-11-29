package com.egon.model;

import java.time.Instant;

import org.hibernate.annotations.ColumnDefault;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * O contexto do State (2.3), que substitui o antigo {@code Cupom}: guarda o código, o status, a
 * validade e as datas, e entrega cada operação ao objeto de estado do status atual. Os estados
 * mudam os campos pelos métodos de pacote; de fora só se lê.
 */
@Getter
@NoArgsConstructor
@Entity
@Table(name = "resgate")
public class Resgate {

    @Id
    @Column(length = 14)
    private String codigo;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "troca_id", nullable = false, unique = true)
    private Troca troca;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 25)
    private StatusResgate status;

    @Column(nullable = false)
    private Instant validade;

    private Instant dataUso;

    /** Quando os Egos voltaram às carteiras (cancelado, ou expirado com estorno); nulo se não voltaram. */
    private Instant dataEstorno;

    /** Egos devolvidos pelo cashback na confirmação (2.5); descontados do que foi gasto. */
    @Column(nullable = false)
    @ColumnDefault("0")
    private int cashback;

    public Resgate(Troca troca) {
        this.troca = troca;
        this.status = StatusResgate.SOLICITADO;
    }

    public void gerarCupom(String codigo, ContextoUso ctx) {
        status.estado().gerarCupom(this, codigo, ctx);
    }

    public boolean confirmar(ContextoUso ctx) {
        return status.estado().confirmar(this, ctx);
    }

    public void cancelar(ContextoUso ctx) {
        status.estado().cancelar(this, ctx);
    }

    public void expirar(ContextoUso ctx) {
        status.estado().expirar(this, ctx);
    }

    /** Quem credita o cashback anota aqui o total devolvido. */
    public void somarCashback(int egos) {
        this.cashback += egos;
    }

    void emitir(String codigo, Instant validade) {
        this.codigo = codigo;
        this.validade = validade;
        this.status = StatusResgate.AGUARDANDO_UTILIZACAO;
    }

    void confirmado(Instant quando) {
        this.dataUso = quando;
        this.status = StatusResgate.CONFIRMADO;
    }

    void encerrar(StatusResgate fim, Instant estorno) {
        this.status = fim;
        this.dataEstorno = estorno;
    }

}
