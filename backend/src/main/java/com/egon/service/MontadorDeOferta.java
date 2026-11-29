package com.egon.service;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.egon.model.BeneficioCadastrado;
import com.egon.model.BonusDataComemorativa;
import com.egon.model.CashbackMoedas;
import com.egon.model.DescontoCategoria;
import com.egon.model.EntregaGratuita;
import com.egon.model.OfertaVantagem;
import com.egon.model.Vantagem;
import com.egon.model.VantagemBase;

/**
 * Monta a cadeia de decorators de uma vantagem (2.5): a {@link VantagemBase} no centro e cada
 * {@link BeneficioCadastrado} por cima, na ordem do cadastro. Confere de novo o limite dos
 * percentuais com a configuração vigente: se ele baixou depois do cadastro, aplica os percentuais
 * na ordem até onde o limite deixa.
 */
@Component
public class MontadorDeOferta {

    private final ConfiguracaoSistema configuracao;
    private final Clock relogio;
    private final ZoneId fuso;

    MontadorDeOferta(ConfiguracaoSistema configuracao, Clock relogio, @Value("${egon.fuso}") String fuso) {
        this.configuracao = configuracao;
        this.relogio = relogio;
        this.fuso = ZoneId.of(fuso);
    }

    public OfertaVantagem montar(Vantagem vantagem) {
        Configuracoes c = configuracao.consultar();
        OfertaVantagem oferta = new VantagemBase(vantagem);
        int percentuais = 0;
        for (BeneficioCadastrado b : vantagem.getBeneficios()) {
            switch (b.getTipo()) {
                case ENTREGA_GRATUITA -> oferta = new EntregaGratuita(oferta);
                case CASHBACK -> oferta = new CashbackMoedas(oferta, b.getValor());
                case DESCONTO_CATEGORIA, BONUS_DATA_COMEMORATIVA -> {
                    if (percentuais + b.getValor() > c.percentualMaximoBeneficios()) {
                        continue;
                    }
                    percentuais += b.getValor();
                    oferta = b.getTipo() == com.egon.model.TipoBeneficio.DESCONTO_CATEGORIA
                            ? new DescontoCategoria(oferta, b.getValor(), b.getCategoria())
                            : new BonusDataComemorativa(oferta, b.getValor(), c.datasComemorativas());
                }
            }
        }
        return oferta;
    }

    /** O dia de negócio, no fuso da instituição: é por ele que a data comemorativa vale. */
    public LocalDate hoje() {
        return LocalDate.now(relogio.withZone(fuso));
    }

}
