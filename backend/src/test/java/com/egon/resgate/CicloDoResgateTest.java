package com.egon.resgate;

import static com.egon.Logins.comoAdmin;
import static com.egon.Logins.comoAluno;
import static com.egon.Logins.comoEmpresa;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.event.ApplicationEvents;
import org.springframework.test.context.event.RecordApplicationEvents;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import com.egon.Dados;
import com.egon.dto.TransacaoRequest;
import com.egon.model.StatusResgate;
import com.egon.repository.CarteiraRepository;
import com.egon.repository.CursoRepository;
import com.egon.repository.InstituicaoRepository;
import com.egon.repository.ProfessorRepository;
import com.egon.repository.ResgateRepository;
import com.egon.service.CupomNotificado;
import com.egon.service.ResgateService;
import com.egon.service.TransacaoService;
import com.jayway.jsonpath.JsonPath;

import jakarta.persistence.EntityManager;

/**
 * 2.3: o resgate passa por cinco estados (State). Ana tem 100 Egos da Helena e 60 do Ricardo e
 * resgata um livro de 120: a carteira da Helena fica com 0 e a do Ricardo com 40. Cada teste é
 * desfeito no fim. Os casos que dependem de commit (configuração trocada, confirmação tardia
 * fora de transação) ficam no {@code ResgateConcorrenciaTest}.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@RecordApplicationEvents
class CicloDoResgateTest {

    @Autowired MockMvc mvc;
    @Autowired ProfessorRepository professores;
    @Autowired InstituicaoRepository instituicoes;
    @Autowired CursoRepository cursos;
    @Autowired CarteiraRepository carteiras;
    @Autowired ResgateRepository resgates;
    @Autowired TransacaoService transacoes;
    @Autowired ResgateService servico;
    @Autowired JdbcTemplate jdbc;
    @Autowired EntityManager em;
    @Autowired ApplicationEvents eventos;

    private UUID helena;
    private UUID ricardo;
    private UUID ana;
    private UUID bruno;
    private UUID livraria;
    private UUID livro;

    @BeforeEach
    void cenario() throws Exception {
        helena = professores.findByCpf(Dados.HELENA).orElseThrow().getId();
        ricardo = professores.findByCpf(Dados.RICARDO).orElseThrow().getId();
        UUID horizonte = instituicoes.findByCnpj(Dados.HORIZONTE).orElseThrow().getId();
        int curso = cursos.findAllByOrderByNomeAsc().getFirst().getId();
        ana = Dados.cadastrarAluno(mvc, "Ana Souza", Dados.ANA, "ana", horizonte, curso);
        bruno = Dados.cadastrarAluno(mvc, "Bruno Lima", Dados.BRUNO, "bruno", horizonte, curso);
        transacoes.enviar(helena, new TransacaoRequest(ana, 100, "Monitoria"));
        transacoes.enviar(ricardo, new TransacaoRequest(ana, 60, "Participação"));
        livraria = Dados.cadastrarEmpresa(mvc, "Livraria Central", "45218073000192", "livraria");
        livro = Dados.cadastrarVantagem(mvc, livraria, "Livro da bibliografia", 120);
    }

    private String resgatar() throws Exception {
        return JsonPath.read(mvc.perform(post("/alunos/" + ana + "/resgates").with(comoAluno(ana))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"vantagemId\": \"%s\"}".formatted(livro)))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString(), "$.codigo");
    }

    private ResultActions confirmar(String codigo) throws Exception {
        return mvc.perform(post("/empresas/" + livraria + "/cupons/" + codigo + "/confirmar").with(comoEmpresa(livraria)));
    }

    private ResultActions cancelar(String codigo, org.springframework.test.web.servlet.request.RequestPostProcessor quem)
            throws Exception {
        return mvc.perform(post("/cupons/" + codigo + "/cancelar").with(quem));
    }

    private int carteira(UUID professor) {
        return carteiras.findByAlunoIdOrderByProfessorNomeAsc(ana).stream()
                .filter(c -> c.getProfessor().getId().equals(professor)).mapToInt(c -> c.getSaldo()).sum();
    }

    /** Põe a validade no passado direto no banco, como se o tempo tivesse passado. */
    private void vencer(String codigo) {
        em.flush();
        jdbc.update("update resgate set validade = ? where codigo = ?", java.sql.Timestamp.from(Instant.now().minusSeconds(60)),
                codigo);
        em.clear();
    }

    private StatusResgate statusNoBanco(String codigo) {
        em.flush();
        em.clear();
        return resgates.findById(codigo).orElseThrow().getStatus();
    }

    @Test
    @DisplayName("o resgate fica aguardando a utilização, com validade de 30 dias")
    void resgateAguardaComValidade() throws Exception {
        String codigo = resgatar();

        mvc.perform(get("/alunos/" + ana + "/cupons").with(comoAluno(ana)))
                .andExpect(jsonPath("$[0].status").value("AGUARDANDO_UTILIZACAO"))
                .andExpect(jsonPath("$[0].validade").exists());
        Instant validade = resgates.findById(codigo).orElseThrow().getValidade();
        assertThat(Duration.between(Instant.now(), validade).toHours()).isBetween(30 * 24L - 1, 30 * 24L);
    }

    @Test
    @DisplayName("resgate confirmado não pode ser cancelado: 409 TRANSICAO_INVALIDA e saldos iguais")
    void naoCancelaConfirmado() throws Exception {
        String codigo = resgatar();
        confirmar(codigo).andExpect(status().isOk());

        cancelar(codigo, comoAluno(ana))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("TRANSICAO_INVALIDA"));
        assertThat(carteira(helena)).isZero();
        assertThat(carteira(ricardo)).isEqualTo(40);
    }

    @Test
    @DisplayName("o aluno cancela: CANCELADO, os Egos voltam às carteiras de origem e sai o aviso")
    void cancelaEEstorna() throws Exception {
        String codigo = resgatar();

        cancelar(codigo, comoAluno(ana))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELADO"));
        assertThat(carteira(helena)).isEqualTo(100);
        assertThat(carteira(ricardo)).isEqualTo(60);
        assertThat(eventos.stream(CupomNotificado.class).map(CupomNotificado::evento)).contains("CANCELADO");
        confirmar(codigo).andExpect(status().isConflict()).andExpect(jsonPath("$.codigo").value("TRANSICAO_INVALIDA"));
    }

    @Test
    @DisplayName("só o dono ou o admin cancelam: outro aluno vê 404, a empresa 403")
    void quemCancela() throws Exception {
        String codigo = resgatar();

        cancelar(codigo, comoAluno(bruno))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value("CUPOM_NAO_ENCONTRADO"));
        cancelar(codigo, comoEmpresa(livraria)).andExpect(status().isForbidden());
        cancelar(codigo, comoAdmin()).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("CANCELADO"));
    }

    @Test
    @DisplayName("vencido e com estorno ligado: a tarefa diária expira e devolve cada parte à sua carteira")
    void expiraComEstorno() throws Exception {
        String codigo = resgatar();
        vencer(codigo);

        servico.expirarVencidos();

        assertThat(statusNoBanco(codigo)).isEqualTo(StatusResgate.EXPIRADO);
        assertThat(carteira(helena)).isEqualTo(100);
        assertThat(carteira(ricardo)).isEqualTo(60);
    }

    @Test
    @DisplayName("vencido sem a tarefa ter rodado: confirmar dá 409 CUPOM_EXPIRADO e o resgate fica EXPIRADO")
    void confirmacaoTardia() throws Exception {
        String codigo = resgatar();
        vencer(codigo);

        confirmar(codigo).andExpect(status().isConflict()).andExpect(jsonPath("$.codigo").value("CUPOM_EXPIRADO"));
        assertThat(statusNoBanco(codigo)).isEqualTo(StatusResgate.EXPIRADO);
        assertThat(carteira(helena)).isEqualTo(100);
        confirmar(codigo).andExpect(status().isConflict()).andExpect(jsonPath("$.codigo").value("CUPOM_EXPIRADO"));
    }

    @Test
    @DisplayName("o extrato mostra o resgate como saída e o estorno como entrada")
    void extratoMostraEstorno() throws Exception {
        String codigo = resgatar();
        cancelar(codigo, comoAluno(ana)).andExpect(status().isOk());

        mvc.perform(get("/alunos/" + ana + "/extrato").with(comoAluno(ana)))
                .andExpect(jsonPath("$.saldo").value(160))
                .andExpect(jsonPath("$.movimentos[?(@.tipo == 'ESTORNO')].valor").value(org.hamcrest.Matchers.contains(120)))
                .andExpect(jsonPath("$.movimentos[?(@.tipo == 'RESGATE')].valor").value(org.hamcrest.Matchers.contains(120)));
    }

    @Test
    @DisplayName("a conta de Egos do resumo fecha depois do estorno, e o resgate estornado não conta como gasto")
    void contaFechaDepoisDoEstorno() throws Exception {
        String codigo = resgatar();
        var antes = JsonPath.parse(mvc.perform(get("/admin/resumo").with(comoAdmin())).andReturn().getResponse()
                .getContentAsString());
        cancelar(codigo, comoAluno(ana)).andExpect(status().isOk());

        var r = JsonPath.parse(mvc.perform(get("/admin/resumo").with(comoAdmin())).andReturn().getResponse()
                .getContentAsString());
        assertThat(r.read("$.egos.resgatados", Long.class)).isEqualTo(antes.read("$.egos.resgatados", Long.class) - 120);
        assertThat(r.read("$.egos.emitidos", Long.class)).isEqualTo(
                r.read("$.egos.comProfessores", Long.class) + r.read("$.egos.comAlunos", Long.class)
                        + r.read("$.egos.reservados", Long.class) + r.read("$.egos.resgatados", Long.class));
    }

}
