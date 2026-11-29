package com.egon.model;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Um benefício que a empresa configurou numa vantagem (2.5). Só dados: o comportamento fica no
 * decorator que o {@code MontadorDeOferta} monta a partir daqui. {@code ordem} é o encadeamento.
 */
@Getter
@NoArgsConstructor
@Entity
@Table(name = "beneficio_cadastrado")
public class BeneficioCadastrado {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vantagem_id", nullable = false)
    private Vantagem vantagem;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TipoBeneficio tipo;

    /** Percentual (desconto, bônus) ou Egos (cashback); a entrega grátis não tem valor. */
    private Integer valor;

    @Column(length = 60)
    private String categoria;

    @Column(nullable = false)
    private int ordem;

    public BeneficioCadastrado(Vantagem vantagem, TipoBeneficio tipo, Integer valor, String categoria, int ordem) {
        this.vantagem = vantagem;
        this.tipo = tipo;
        this.valor = valor;
        this.categoria = categoria;
        this.ordem = ordem;
    }

}
