package com.egon.dto;

import java.util.List;

import com.egon.model.DataComemorativa;
import com.egon.service.Configuracoes;
import com.egon.service.RegrasPadrao;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** As faixas aceitas são as da tabela da especificação (2.1). */
public record ConfiguracoesRequest(
        @NotNull(message = "Informe a cota do semestre.")
        @Min(value = 1, message = "Use de 1 a 100.000.") @Max(value = 100_000, message = "Use de 1 a 100.000.")
        Integer cotaSemestral,
        @NotNull(message = "Informe a validade do cupom.")
        @Min(value = 1, message = "Use de 1 a 365 dias.") @Max(value = 365, message = "Use de 1 a 365 dias.")
        Integer validadeCupomDias,
        @NotNull(message = "Informe o percentual máximo.")
        @Min(value = 0, message = "Use de 0 a 100.") @Max(value = 100, message = "Use de 0 a 100.")
        Integer percentualMaximoBeneficios,
        @NotNull(message = "Diga se o resgate expirado devolve os Egos.") Boolean estornarAoExpirar,
        @NotNull(message = "Envie a lista de datas, mesmo vazia.") List<@Valid Data> datasComemorativas,
        @NotNull(message = "Informe as regras padrão.") @Valid RegrasRequest regrasPadrao) {

    public record Data(
            @NotNull(message = "Informe o dia.") @Min(value = 1, message = "Dia de 1 a 31.") @Max(value = 31, message = "Dia de 1 a 31.")
            Integer dia,
            @NotNull(message = "Informe o mês.") @Min(value = 1, message = "Mês de 1 a 12.") @Max(value = 12, message = "Mês de 1 a 12.")
            Integer mes,
            @NotBlank(message = "Dê um nome à data.") @Size(max = 60, message = "Use até 60 caracteres.") String nome) {
    }

    public Configuracoes paraConfiguracoes() {
        return new Configuracoes(cotaSemestral, validadeCupomDias, percentualMaximoBeneficios, estornarAoExpirar,
                datasComemorativas.stream().map(d -> new DataComemorativa(d.dia(), d.mes(), d.nome().strip())).toList(),
                new RegrasPadrao(regrasPadrao.permiteRepasse(), regrasPadrao.exigeAprovacao(), regrasPadrao.valorMaximo(),
                        regrasPadrao.limiteMensal(), regrasPadrao.mesmoCurso()));
    }

}
