package com.egon.model;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * As configurações do sistema gravadas (2.1): uma linha só, {@code id = 1}. Quem lê os valores é o
 * {@code ConfiguracaoSistema}, que guarda uma cópia imutável; esta entidade só persiste entre reinícios.
 * Os valores iniciais são os da especificação.
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "parametros_sistema")
public class ParametrosSistema {

    public static final int ID = 1;

    @Id
    private Integer id = ID;

    @Column(nullable = false)
    private int cotaSemestral = 1000;

    @Column(nullable = false)
    private int validadeCupomDias = 30;

    @Column(nullable = false)
    private int percentualMaximoBeneficios = 50;

    @Column(nullable = false)
    private boolean estornarAoExpirar = true;

    @ElementCollection
    @CollectionTable(name = "data_comemorativa", joinColumns = @JoinColumn(name = "parametros_id"))
    private List<DataComemorativa> datasComemorativas = new ArrayList<>();

    @Embedded
    private RegrasMoeda regrasPadrao = new RegrasMoeda();

}
