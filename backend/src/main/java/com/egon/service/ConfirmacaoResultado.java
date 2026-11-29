package com.egon.service;

import com.egon.dto.CupomResponse;

/**
 * A confirmação de um cupom vencido expira o resgate e precisa gravar isso: por isso o serviço
 * não lança o erro, devolve {@code expirouAgora}, e o controller responde 409 depois do commit.
 */
public record ConfirmacaoResultado(CupomResponse cupom, boolean expirouAgora) {
}
