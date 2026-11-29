package com.egon.model;

import java.time.LocalDate;
import java.util.List;

/**
 * Nas datas comemorativas da configuração (2.1) o custo cai {@code percentual}%: a redução é
 * arredondada para baixo e o custo nunca fica abaixo de 1 Ego.
 */
public final class BonusDataComemorativa extends BeneficioAdicional {

    private final int percentual;
    private final List<DataComemorativa> datas;

    public BonusDataComemorativa(OfertaVantagem envolvida, int percentual, List<DataComemorativa> datas) {
        super(envolvida);
        this.percentual = percentual;
        this.datas = datas;
    }

    @Override
    public int custo(LocalDate dia) {
        int base = envolvida.custo(dia);
        boolean comemorativo = datas.stream().anyMatch(d -> d.dia() == dia.getDayOfMonth() && d.mes() == dia.getMonthValue());
        return comemorativo ? Math.max(1, base - base * percentual / 100) : base;
    }

    @Override
    public List<String> beneficios() {
        return mais(percentual + "% a menos em datas comemorativas");
    }

}
