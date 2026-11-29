package com.egon.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/** Um dia do ano em que o {@code BonusDataComemorativa} vale (2.1 e 2.5). Sem ano: repete todo ano. */
@Embeddable
public record DataComemorativa(
        @Column(nullable = false) int dia,
        @Column(nullable = false) int mes,
        @Column(nullable = false, length = 60) String nome) {
}
