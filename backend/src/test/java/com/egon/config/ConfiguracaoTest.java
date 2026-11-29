package com.egon.config;

import static com.egon.Logins.comoAdmin;
import static com.egon.Logins.comoProfessor;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.support.TransactionTemplate;

import com.egon.Dados;
import com.egon.model.DataComemorativa;
import com.egon.model.Professor;
import com.egon.repository.CotaSemestralRepository;
import com.egon.repository.InstituicaoRepository;
import com.egon.repository.ParametrosSistemaRepository;
import com.egon.repository.ProfessorRepository;
import com.egon.service.ConfiguracaoSistema;
import com.egon.service.Configuracoes;
import com.egon.service.CotaSemestralService;
import com.egon.service.RegrasPadrao;

/**
 * 2.1: as configurações do sistema num singleton. Sem {@code @Transactional} na classe: a troca dos
 * valores só acontece depois do commit, e numa transação de teste o commit nunca vem. Quem cria
 * dados roda num {@link TransactionTemplate} desfeito no fim; os valores voltam ao padrão depois
 * de cada teste.
 */
@SpringBootTest
@AutoConfigureMockMvc
class ConfiguracaoTest {

    static final Configuracoes PADRAO = new Configuracoes(1000, 30, 50, true, List.of(),
            new RegrasPadrao(true, true, null, null, false));

    @Autowired MockMvc mvc;
    @Autowired ConfiguracaoSistema configuracao;
    @Autowired ParametrosSistemaRepository parametros;
    @Autowired ProfessorRepository professores;
    @Autowired CotaSemestralRepository cotas;
    @Autowired InstituicaoRepository instituicoes;
    @Autowired TransactionTemplate transacao;

    @AfterEach
    void voltaAoPadrao() {
        configuracao.atualizar(PADRAO);
    }

    private static String corpo(int cota, int validade, int percentual, boolean estornar, String datas, String regras) {
        return """
                {"cotaSemestral": %d, "validadeCupomDias": %d, "percentualMaximoBeneficios": %d,
                 "estornarAoExpirar": %s, "datasComemorativas": %s, "regrasPadrao": %s}
                """.formatted(cota, validade, percentual, estornar, datas, regras);
    }

    private static final String REGRAS = """
            {"permiteRepasse": true, "exigeAprovacao": true, "valorMaximo": null, "limiteMensal": null, "mesmoCurso": false}""";

    private static String corpo(int cota) {
        return corpo(cota, 30, 50, true, "[]", REGRAS);
    }

    private ResultActions salvar(String corpo) throws Exception {
        return mvc.perform(put("/configuracoes").with(comoAdmin()).contentType(MediaType.APPLICATION_JSON).content(corpo));
    }

    private UUID helena() {
        return professores.findByCpf(Dados.HELENA).orElseThrow().getId();
    }

    @Test
    @DisplayName("o admin salva a cota e o próximo GET devolve o valor novo")
    void adminAtualiza() throws Exception {
        salvar(corpo(1200)).andExpect(status().isOk()).andExpect(jsonPath("$.cotaSemestral").value(1200));
        mvc.perform(get("/configuracoes").with(comoProfessor(helena())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cotaSemestral").value(1200))
                .andExpect(jsonPath("$.validadeCupomDias").value(30))
                .andExpect(jsonPath("$.regrasPadrao.exigeAprovacao").value(true));
    }

    @Test
    @DisplayName("professor não altera as configurações: 403 e nada muda")
    void professorNaoAtualiza() throws Exception {
        mvc.perform(put("/configuracoes").with(comoProfessor(helena()))
                        .contentType(MediaType.APPLICATION_JSON).content(corpo(1200)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.codigo").value("ACESSO_NEGADO"));
        assertThat(configuracao.consultar().cotaSemestral()).isEqualTo(1000);
    }

    @Test
    @DisplayName("percentual fora da faixa: 400 no campo e nada muda")
    void percentualForaDaFaixa() throws Exception {
        salvar(corpo(1000, 30, 150, true, "[]", REGRAS))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("DADOS_INVALIDOS"))
                .andExpect(jsonPath("$.campos.percentualMaximoBeneficios").exists());
        assertThat(configuracao.consultar().percentualMaximoBeneficios()).isEqualTo(50);
    }

    @Test
    @DisplayName("datas comemorativas: 31/02 e dia/mês repetido recusados, 29/02 aceito")
    void datas() throws Exception {
        salvar(corpo(1000, 30, 50, true, "[{\"dia\": 31, \"mes\": 2, \"nome\": \"Inexistente\"}]", REGRAS))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.datasComemorativas").exists());
        salvar(corpo(1000, 30, 50, true,
                "[{\"dia\": 15, \"mes\": 10, \"nome\": \"Professor\"}, {\"dia\": 15, \"mes\": 10, \"nome\": \"De novo\"}]", REGRAS))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.datasComemorativas").exists());
        assertThat(configuracao.consultar().datasComemorativas()).isEmpty();

        salvar(corpo(1000, 30, 50, true, "[{\"dia\": 29, \"mes\": 2, \"nome\": \"Bissexto\"}]", REGRAS))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.datasComemorativas", hasSize(1)))
                .andExpect(jsonPath("$.datasComemorativas[0].nome").value("Bissexto"));
    }

    @Test
    @DisplayName("com 1200 salvo, a cota do semestre credita 1200 a cada professor e guarda o valor")
    void cotaUsaConfiguracao() throws Exception {
        salvar(corpo(1200)).andExpect(status().isOk());
        CotaSemestralService proximoSemestre = new CotaSemestralService(professores, cotas, configuracao,
                Clock.fixed(Instant.parse("2099-01-02T12:00:00Z"), ZoneOffset.UTC));
        transacao.executeWithoutResult(t -> {
            int antes = professores.findById(helena()).orElseThrow().getSaldo();
            proximoSemestre.creditar();
            assertThat(professores.findById(helena()).orElseThrow().getSaldo()).isEqualTo(antes + 1200);
            assertThat(cotas.findByProfessorIdOrderByDataDesc(helena()).getFirst().getValor()).isEqualTo(1200);
            t.setRollbackOnly();
        });
    }

    @Test
    @DisplayName("se a gravação não chega ao commit, os valores vigentes continuam os anteriores")
    void falhaAoGravarMantemValores() {
        transacao.executeWithoutResult(t -> {
            configuracao.atualizar(new Configuracoes(1200, 30, 50, true, List.of(), PADRAO.regrasPadrao()));
            t.setRollbackOnly();
        });
        assertThat(configuracao.consultar().cotaSemestral()).isEqualTo(1000);
        assertThat(parametros.findComDatasById(1).orElseThrow().getCotaSemestral()).isEqualTo(1000);
    }

    @Test
    @DisplayName("reiniciada, a aplicação volta com os últimos valores salvos, inclusive as datas")
    void reinicioLeOsUltimosValores() throws Exception {
        salvar(corpo(1300, 45, 40, false, "[{\"dia\": 15, \"mes\": 10, \"nome\": \"Dia do Professor\"}]", REGRAS))
                .andExpect(status().isOk());

        ConfiguracaoSistema reiniciada = new ConfiguracaoSistema(parametros);
        reiniciada.carregar();

        Configuracoes lidas = reiniciada.consultar();
        assertThat(lidas.cotaSemestral()).isEqualTo(1300);
        assertThat(lidas.validadeCupomDias()).isEqualTo(45);
        assertThat(lidas.percentualMaximoBeneficios()).isEqualTo(40);
        assertThat(lidas.estornarAoExpirar()).isFalse();
        assertThat(lidas.datasComemorativas()).containsExactly(new DataComemorativa(15, 10, "Dia do Professor"));
    }

    @Test
    @DisplayName("professor cadastrado nasce com as regras padrão; mudar o padrão depois não mexe nas dele")
    void professorNovoRecebeRegrasPadrao() throws Exception {
        salvar(corpo(1000, 30, 50, true, "[]", REGRAS.replace("\"exigeAprovacao\": true", "\"exigeAprovacao\": false")))
                .andExpect(status().isOk());
        UUID horizonte = instituicoes.findByCnpj(Dados.HORIZONTE).orElseThrow().getId();
        transacao.executeWithoutResult(t -> {
            try {
                String id = Dados.id(mvc.perform(post("/professores").with(comoAdmin()).contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {"cpf": "%s", "nome": "Paula Reis", "email": "paula.reis@horizonte.edu.br",
                                         "departamento": "Matemática", "idInstituicao": "%s", "login": "paula.reis",
                                         "senha": "inicial123"}""".formatted(Dados.ANA, horizonte)))
                        .andExpect(status().isCreated()).andReturn()).toString();
                Professor paula = professores.findById(UUID.fromString(id)).orElseThrow();
                assertThat(paula.getRegras().isExigeAprovacao()).isFalse();
                assertThat(paula.getRegras().isPermiteRepasse()).isTrue();

                configuracao.atualizar(PADRAO);
                assertThat(paula.getRegras().isExigeAprovacao()).isFalse();
            } catch (Exception e) {
                throw new IllegalStateException(e);
            } finally {
                t.setRollbackOnly();
            }
        });
    }

}
