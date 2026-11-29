package com.egon.vantagem;

import static com.egon.Logins.comoAdmin;
import static com.egon.Logins.comoAluno;
import static com.egon.Logins.comoEmpresa;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;
import java.util.function.UnaryOperator;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMultipartHttpServletRequestBuilder;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import com.egon.Dados;
import com.egon.dto.TransacaoRequest;
import com.egon.model.DataComemorativa;
import com.egon.repository.BeneficioCadastradoRepository;
import com.egon.repository.CarteiraRepository;
import com.egon.repository.CursoRepository;
import com.egon.repository.InstituicaoRepository;
import com.egon.repository.ProfessorRepository;
import com.egon.repository.ResgateRepository;
import com.egon.service.ConfiguracaoSistema;
import com.egon.service.Configuracoes;
import com.egon.service.TransacaoService;
import com.jayway.jsonpath.JsonPath;

/**
 * 2.5: benefícios adicionais montados como decorators sobre a vantagem. Cada teste roda numa
 * transação desfeita no fim; a configuração (limite e datas) é trocada numa transação própria,
 * que commita, porque o singleton só troca os valores depois do commit. Ela volta ao que era
 * depois de cada teste.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class BeneficiosTest {

    @Autowired MockMvc mvc;
    @Autowired ConfiguracaoSistema configuracao;
    @Autowired PlatformTransactionManager transacoes;
    @Autowired ProfessorRepository professores;
    @Autowired InstituicaoRepository instituicoes;
    @Autowired CursoRepository cursos;
    @Autowired CarteiraRepository carteiras;
    @Autowired ResgateRepository resgates;
    @Autowired BeneficioCadastradoRepository beneficios;
    @Autowired TransacaoService envios;

    private Configuracoes original;
    private UUID livraria;
    private UUID ana;

    @BeforeEach
    void cenario() throws Exception {
        original = configuracao.consultar();
        livraria = Dados.cadastrarEmpresa(mvc, "Livraria Central", "45218073000192", "livraria");
        UUID horizonte = instituicoes.findByCnpj(Dados.HORIZONTE).orElseThrow().getId();
        ana = Dados.cadastrarAluno(mvc, "Ana Souza", Dados.ANA, "ana", horizonte, cursos.findAllByOrderByNomeAsc().getFirst().getId());
        envios.enviar(professores.findByCpf(Dados.HELENA).orElseThrow().getId(), new TransacaoRequest(ana, 300, "Monitoria"));
    }

    @AfterEach
    void voltaConfiguracao() {
        configurar(c -> original);
    }

    /** Commita a configuração nova numa transação à parte: dentro da do teste ela nunca valeria. */
    private void configurar(UnaryOperator<Configuracoes> mudanca) {
        TransactionTemplate propria = new TransactionTemplate(transacoes);
        propria.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        propria.executeWithoutResult(s -> configuracao.atualizar(mudanca.apply(configuracao.consultar())));
    }

    private void hojeComemorativo() {
        LocalDate hoje = LocalDate.now(ZoneId.of("America/Sao_Paulo"));
        configurar(c -> new Configuracoes(c.cotaSemestral(), c.validadeCupomDias(), c.percentualMaximoBeneficios(),
                c.estornarAoExpirar(), List.of(new DataComemorativa(hoje.getDayOfMonth(), hoje.getMonthValue(), "Hoje")),
                c.regrasPadrao()));
    }

    private void limite(int percentual) {
        configurar(c -> new Configuracoes(c.cotaSemestral(), c.validadeCupomDias(), percentual, c.estornarAoExpirar(),
                c.datasComemorativas(), c.regrasPadrao()));
    }

    /** Vantagem por multipart, com os benefícios em beneficios[i].tipo/valor/categoria. */
    private MockMultipartHttpServletRequestBuilder vantagem(String caminho, int custo, String... beneficio) {
        MockMultipartHttpServletRequestBuilder req = multipart(caminho);
        req.file(new MockMultipartFile("foto", "foto.png", "image/png", Dados.PNG))
                .param("nome", "Livro").param("descricao", "Um livro").param("custo", String.valueOf(custo))
                .param("tipo", "PRODUTO");
        for (int i = 0; i < beneficio.length; i++) {
            String[] partes = beneficio[i].split(":", -1);
            req.param("beneficios[" + i + "].tipo", partes[0]);
            if (partes.length > 1 && !partes[1].isEmpty()) {
                req.param("beneficios[" + i + "].valor", partes[1]);
            }
            if (partes.length > 2) {
                req.param("beneficios[" + i + "].categoria", partes[2]);
            }
        }
        return req;
    }

    private ResultActions cadastrar(int custo, String... beneficio) throws Exception {
        return mvc.perform(vantagem("/empresas/" + livraria + "/vantagens", custo, beneficio).with(comoEmpresa(livraria)));
    }

    private UUID cadastrada(int custo, String... beneficio) throws Exception {
        return Dados.id(cadastrar(custo, beneficio).andExpect(status().isCreated()).andReturn());
    }

    private ResultActions catalogo() throws Exception {
        return mvc.perform(get("/vantagens").with(comoAluno(ana)));
    }

    private String resgatar(UUID vantagem) throws Exception {
        return JsonPath.read(mvc.perform(post("/alunos/" + ana + "/resgates").with(comoAluno(ana))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"vantagemId\": \"%s\"}".formatted(vantagem)))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString(), "$.codigo");
    }

    private void confirmar(String codigo) throws Exception {
        mvc.perform(post("/empresas/" + livraria + "/cupons/" + codigo + "/confirmar").with(comoEmpresa(livraria)))
                .andExpect(status().isOk());
    }

    private void contaFecha() throws Exception {
        var r = JsonPath.parse(mvc.perform(get("/admin/resumo").with(comoAdmin())).andReturn().getResponse().getContentAsString());
        assertThat(r.read("$.egos.emitidos", Long.class)).isEqualTo(r.read("$.egos.comProfessores", Long.class)
                + r.read("$.egos.comAlunos", Long.class) + r.read("$.egos.reservados", Long.class)
                + r.read("$.egos.resgatados", Long.class));
    }

    @Test
    @DisplayName("limite somado: desconto 30% + bônus 30% com máximo 50 é 422 e nada é gravado")
    void limiteSomado() throws Exception {
        cadastrar(100, "DESCONTO_CATEGORIA:30:livros", "BONUS_DATA_COMEMORATIVA:30")
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.codigo").value("LIMITE_BENEFICIOS"))
                .andExpect(jsonPath("$.campos.beneficios").exists());
        assertThat(beneficios.count()).isZero();
        catalogo().andExpect(jsonPath("$[?(@.empresa.nome == 'Livraria Central')]", empty()));
    }

    @Test
    @DisplayName("bônus de 20% em data comemorativa: custo efetivo 80 hoje, 100 num dia comum")
    void custoEfetivoEmDataComemorativa() throws Exception {
        UUID livro = cadastrada(100, "BONUS_DATA_COMEMORATIVA:20");

        catalogo().andExpect(jsonPath("$[?(@.id == '%s')].custoEfetivo".formatted(livro)).value(contains(100)))
                .andExpect(jsonPath("$[?(@.id == '%s')].custo".formatted(livro)).value(contains(100)));
        hojeComemorativo();
        catalogo().andExpect(jsonPath("$[?(@.id == '%s')].custoEfetivo".formatted(livro)).value(contains(80)))
                .andExpect(jsonPath("$[?(@.id == '%s')].custo".formatted(livro)).value(contains(100)));
    }

    @Test
    @DisplayName("resgate em data comemorativa cobra o custo efetivo")
    void resgateCobraCustoEfetivo() throws Exception {
        UUID livro = cadastrada(100, "BONUS_DATA_COMEMORATIVA:20");
        hojeComemorativo();

        String codigo = resgatar(livro);

        assertThat(resgates.findById(codigo).orElseThrow().getTroca().getValor()).isEqualTo(80);
        assertThat(carteiras.somaPorAluno(ana)).isEqualTo(220);
    }

    @Test
    @DisplayName("cashback de 10: a confirmação devolve 10 ao aluno, com CASHBACK no extrato, e a conta fecha")
    void cashbackNaConfirmacao() throws Exception {
        UUID livro = cadastrada(100, "CASHBACK:10");
        String codigo = resgatar(livro);
        assertThat(carteiras.somaPorAluno(ana)).isEqualTo(200);

        confirmar(codigo);

        assertThat(carteiras.somaPorAluno(ana)).isEqualTo(210);
        mvc.perform(get("/alunos/" + ana + "/extrato").with(comoAluno(ana)))
                .andExpect(jsonPath("$.movimentos[?(@.tipo == 'CASHBACK')].valor").value(contains(10)));
        contaFecha();
    }

    @Test
    @DisplayName("cashback igual ou maior que o custo é recusado: 422")
    void cashbackNaoPassaDoCusto() throws Exception {
        cadastrar(100, "CASHBACK:100").andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.codigo").value("LIMITE_BENEFICIOS"));
    }

    @Test
    @DisplayName("o mesmo tipo de benefício duas vezes é recusado: 400 em beneficios")
    void tipoRepetido() throws Exception {
        cadastrar(100, "CASHBACK:10", "CASHBACK:20").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.beneficios").exists());
    }

    @Test
    @DisplayName("cashback nunca devolve tudo: com o bônus cobrando 50, os 60 de volta viram 49")
    void cashbackLimitadoAoCobrado() throws Exception {
        UUID livro = cadastrada(100, "CASHBACK:60", "BONUS_DATA_COMEMORATIVA:50");
        hojeComemorativo();
        String codigo = resgatar(livro);

        confirmar(codigo);

        assertThat(resgates.findById(codigo).orElseThrow().getCashback()).isEqualTo(49);
        assertThat(carteiras.somaPorAluno(ana)).isEqualTo(300 - 50 + 49);
        contaFecha();
    }

    @Test
    @DisplayName("sem benefícios, como hoje: custo efetivo igual ao custo e lista vazia")
    void semBeneficiosComoHoje() throws Exception {
        UUID livro = cadastrada(100);

        catalogo().andExpect(jsonPath("$[?(@.id == '%s')].custoEfetivo".formatted(livro)).value(contains(100)))
                .andExpect(jsonPath("$[?(@.id == '%s')].beneficios[*]".formatted(livro), empty()));
    }

    @Test
    @DisplayName("entrega e cashback aparecem na ordem do cadastro, e a empresa recebe a lista para editar")
    void beneficiosNaOrdem() throws Exception {
        UUID livro = cadastrada(100, "ENTREGA_GRATUITA", "CASHBACK:10", "DESCONTO_CATEGORIA:15:papelaria");

        catalogo().andExpect(jsonPath("$[?(@.id == '%s')].beneficios[*]".formatted(livro))
                .value(contains("Entrega grátis", "10 Egos de volta", "15% de desconto em papelaria")));
        mvc.perform(get("/empresas/" + livraria + "/vantagens").with(comoEmpresa(livraria)))
                .andExpect(jsonPath("$[0].beneficios[*].tipo").value(contains("ENTREGA_GRATUITA", "CASHBACK", "DESCONTO_CATEGORIA")))
                .andExpect(jsonPath("$[0].beneficios[2].categoria").value("papelaria"));
    }

    @Test
    @DisplayName("editar substitui a lista inteira de benefícios")
    void editarSubstituiBeneficios() throws Exception {
        UUID livro = cadastrada(100, "ENTREGA_GRATUITA", "CASHBACK:10");

        MockMultipartHttpServletRequestBuilder edicao = vantagem("/empresas/" + livraria + "/vantagens/" + livro, 100,
                "BONUS_DATA_COMEMORATIVA:10");
        edicao.with(r -> {
            r.setMethod("PUT");
            return r;
        });
        mvc.perform(edicao.with(comoEmpresa(livraria))).andExpect(status().isOk());

        catalogo().andExpect(jsonPath("$[?(@.id == '%s')].beneficios[*]".formatted(livro))
                .value(contains("10% a menos em datas comemorativas")));
    }

    @Test
    @DisplayName("limite baixado depois do cadastro: o catálogo aplica os percentuais na ordem até o limite")
    void limiteRebaixadoDepois() throws Exception {
        UUID livro = cadastrada(100, "DESCONTO_CATEGORIA:30:livros", "BONUS_DATA_COMEMORATIVA:20");
        hojeComemorativo();
        limite(30);

        catalogo().andExpect(jsonPath("$[?(@.id == '%s')].custoEfetivo".formatted(livro)).value(contains(100)))
                .andExpect(jsonPath("$[?(@.id == '%s')].beneficios[*]".formatted(livro))
                        .value(contains("30% de desconto em livros")));
    }

}
