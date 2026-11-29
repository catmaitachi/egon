package com.egon.model;

import java.time.Instant;

import com.egon.service.Configuracoes;

/**
 * O que um estado precisa para agir, entregue pelo serviço a cada operação: o instante, as
 * configurações vigentes (2.1), quem mexe nas carteiras e a oferta da vantagem já decorada (2.5). Assim os estados não dependem de
 * repositórios nem do relógio.
 */
public record ContextoUso(Instant agora, Configuracoes configuracoes, CarteirasDoResgate carteiras, OfertaVantagem oferta) {
}
