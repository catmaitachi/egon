package com.egon.dto;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import com.egon.model.TipoVantagem;
import com.egon.model.OfertaVantagem;
import com.egon.model.Vantagem;

/** Um item do catálogo dos alunos (HU09): a vantagem e a empresa que oferece. */
public record VantagemCatalogoResponse(
        UUID id,
        String nome,
        String descricao,
        int custo,
        TipoVantagem tipo,
        String fotoUrl,
        PessoaResponse empresa,
        int custoEfetivo,
        List<String> beneficios) {

    /** {@code custo} é o cadastrado; {@code custoEfetivo}, o de hoje com os benefícios (2.5). */
    public static VantagemCatalogoResponse de(Vantagem vantagem, OfertaVantagem oferta, LocalDate hoje) {
        return new VantagemCatalogoResponse(vantagem.getId(), vantagem.getNome(), oferta.descricao(),
                vantagem.getCusto(), vantagem.getTipo(), VantagemResponse.fotoUrl(vantagem),
                PessoaResponse.de(vantagem.getEmpresa()), oferta.custo(hoje), oferta.beneficios());
    }

}
