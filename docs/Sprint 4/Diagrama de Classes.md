# Diagrama de Classes

Sprint 4 (Lab05S02) · o [diagrama da Sprint 3](../Sprint%203/Diagrama%20de%20Classes.md) com os [padrões GoF](Padroes%20de%20Projeto.md). Roxo: classe nova. Contorno roxo: já existia e passa a usar um padrão.

```mermaid
%%{init: {'theme': 'base', 'themeVariables': {'primaryColor': '#161415', 'primaryTextColor': '#fbf9fa', 'primaryBorderColor': '#6a4cff', 'secondaryColor': '#3f25c9', 'tertiaryColor': '#161415', 'lineColor': '#6a4cff', 'textColor': '#6a4cff', 'edgeLabelBackground': '#161415', 'clusterBkg': 'transparent', 'clusterBorder': '#6a4cff', 'titleColor': '#6a4cff', 'noteBkgColor': '#3f25c9', 'noteTextColor': '#fbf9fa', 'noteBorderColor': '#6a4cff', 'classText': '#fbf9fa'}, 'themeCSS': '.relation{stroke-width:1.75px}.edgeTerminals text,.edgeTerminals span{fill:#6a4cff!important;color:#6a4cff!important;font-size:13px!important;font-weight:600;line-height:1.1!important}.edgeTerminals foreignObject{overflow:visible}.edgeLabel p{padding:2px 6px}', 'class': {'nodeSpacing': 70, 'rankSpacing': 80, 'padding': 14, 'diagramPadding': 16}, 'flowchart': {'curve': 'linear'}}}%%
classDiagram
  class Usuario {
    <<abstract>>
    -login: String
    -senha: String
    +fazerLogin() boolean
  }
  class Admin {
    -nome: String
    +manterCadastros() void
  }
  class Aluno {
    -nome: String
    -email: String
    -cpf: String
    -rg: String
    -endereco: String
    +cadastrarAluno() void
  }
  class Professor {
    -nome: String
    -cpf: String
    -email: String
    -departamento: String
    -saldo: int
    +cadastrarProfessor() void
  }
  class Empresa {
    -nome: String
    -cnpj: String
    -email: String
    +cadastrarEmpresa() void
  }
  class Instituicao {
    -nome: String
    -cnpj: String
    -tipo: String
    -/quantidadeProfessores: int
  }
  class Curso {
    -nome: String
  }
  class CotaSemestral {
    -semestre: String
    -valor: int
    -data: Instant
    +creditarCota() void
  }
  class Transacao {
    -idTransacao: UUID
    -data: Instant
    -valor: int
    -motivo: String
    +enviarMoedas() void
  }
  class Carteira {
    -saldo: int
    +creditar(valor: int) void
    +debitar(valor: int) void
  }
  class Transferencia {
    -id: UUID
    -data: Instant
    -valor: int
    -motivo: String
    -status: StatusTransferencia
    -dataDecisao: Instant
    +decidir(decisao: StatusTransferencia, quando: Instant) void
  }
  class RegrasMoeda {
    -permiteRepasse: boolean
    -exigeAprovacao: boolean
    -valorMaximo: Integer
    -limiteMensal: Integer
    -mesmoCurso: boolean
  }
  class Vantagem {
    -nome: String
    -descricao: String
    -foto: String
    -custo: int
    -tipo: TipoVantagem
    +cadastrarVantagem() void
  }
  class Troca {
    -idTroca: UUID
    -data: Instant
    -valor: int
    +realizarTroca() void
  }
  class TrocaDebito {
    -valor: int
  }
  class TipoVantagem {
    <<enumeration>>
    DESCONTO
    PRODUTO
    SERVICO
  }
  class StatusTransferencia {
    <<enumeration>>
    PENDENTE
    APROVADA
    RECUSADA
    CANCELADA
  }

  %% ---- 2.1 Singleton ----
  class ConfiguracaoController {
    +consultar() ConfiguracoesResponse
    +atualizar(req: ConfiguracoesRequest) ConfiguracoesResponse
  }
  class ConfiguracaoSistema {
    <<singleton>>
    -atual: Configuracoes
    +carregar() void
    +consultar() Configuracoes
    +atualizar(novos: Configuracoes) Configuracoes
  }
  class Configuracoes {
    <<record>>
    cotaSemestral: int
    validadeCupomDias: int
    percentualMaximoBeneficios: int
    estornarAoExpirar: boolean
    datasComemorativas: List~DataComemorativa~
    regrasPadrao: RegrasPadrao
  }
  class RegrasPadrao {
    <<record>>
    permiteRepasse: boolean
    exigeAprovacao: boolean
    valorMaximo: Integer
    limiteMensal: Integer
    mesmoCurso: boolean
    +paraRegrasMoeda() RegrasMoeda
  }
  class DataComemorativa {
    <<record>>
    dia: int
    mes: int
    nome: String
  }
  class ParametrosSistema {
    <<entity>>
    -id: int = 1
    -cotaSemestral: int
    -validadeCupomDias: int
    -percentualMaximoBeneficios: int
    -estornarAoExpirar: boolean
    -datasComemorativas: List~DataComemorativa~
    -regrasPadrao: RegrasMoeda
  }
  class CotaSemestralService {
    <<service>>
    +creditar() void
  }
  class ProfessorService {
    <<service>>
    +cadastrar(requisicao: ProfessorCadastroRequest) ProfessorResponse
  }

  %% ---- 2.3 State ----
  class ResgateController {
    +resgatar(id: UUID, req: ResgateRequest) CupomResponse
    +confirmar(id: UUID, codigo: String) CupomResponse
    +cancelar(codigo: String, conta: ContaLogada) CupomResponse
  }
  class ResgateService {
    <<service>>
    +resgatar(idAluno: UUID, idVantagem: UUID) CupomResponse
    +confirmar(empresa: UUID, digitado: String) ConfirmacaoResultado
    +cancelar(quem: ContaLogada, digitado: String) CupomResponse
    +expirarVencidos() void
  }
  class Resgate {
    -codigo: String
    -status: StatusResgate
    -validade: Instant
    -dataUso: Instant
    -dataEstorno: Instant
    -cashback: int
    +gerarCupom(codigo: String, ctx: ContextoUso) void
    +confirmar(ctx: ContextoUso) boolean
    +cancelar(ctx: ContextoUso) void
    +expirar(ctx: ContextoUso) void
    +somarCashback(egos: int) void
  }
  class EstadoResgate {
    <<interface>>
    +gerarCupom(r: Resgate, codigo: String, ctx: ContextoUso) void
    +confirmar(r: Resgate, ctx: ContextoUso) boolean
    +cancelar(r: Resgate, ctx: ContextoUso) void
    +expirar(r: Resgate, ctx: ContextoUso) void
  }
  class Solicitado {
    +gerarCupom(r: Resgate, codigo: String, ctx: ContextoUso) void
  }
  class AguardandoUtilizacao {
    +confirmar(r: Resgate, ctx: ContextoUso) boolean
    +cancelar(r: Resgate, ctx: ContextoUso) void
    +expirar(r: Resgate, ctx: ContextoUso) void
  }
  class Confirmado
  class Cancelado
  class Expirado
  class StatusResgate {
    <<enumeration>>
    SOLICITADO
    AGUARDANDO_UTILIZACAO
    CONFIRMADO
    CANCELADO
    EXPIRADO
    +estado() EstadoResgate
  }
  class ContextoUso {
    <<record>>
    agora: Instant
    configuracoes: Configuracoes
    carteiras: CarteirasDoResgate
    oferta: OfertaVantagem
  }
  class CarteirasDoResgate {
    <<interface>>
    +estornar(r: Resgate) void
    +devolver(r: Resgate, egos: int) void
  }
  class MovimentoDeEgos {
    <<component>>
  }

  %% ---- 2.5 Decorator ----
  class VantagemController {
    +catalogo() List~VantagemCatalogoResponse~
    +cadastrar(id: UUID, req: VantagemRequest, foto) VantagemResponse
  }
  class VantagemService {
    <<service>>
    +catalogo() List~VantagemCatalogoResponse~
  }
  class OfertaVantagem {
    <<interface>>
    +custo(data: LocalDate) int
    +descricao() String
    +beneficios() List~String~
    +aoConfirmarUso(ctx: ContextoUso, r: Resgate) void
  }
  class VantagemBase {
    -vantagem: Vantagem
  }
  class BeneficioAdicional {
    <<abstract>>
    #envolvida: OfertaVantagem
  }
  class DescontoCategoria {
    -categoria: String
    -percentual: int
    +descricao() String
  }
  class EntregaGratuita {
    +beneficios() List~String~
  }
  class CashbackMoedas {
    -egos: int
    +aoConfirmarUso(ctx: ContextoUso, r: Resgate) void
  }
  class BonusDataComemorativa {
    -percentual: int
    +custo(data: LocalDate) int
  }
  class MontadorDeOferta {
    +montar(v: Vantagem) OfertaVantagem
    +hoje() LocalDate
  }
  class BeneficioCadastrado {
    <<entity>>
    -tipo: TipoBeneficio
    -valor: Integer
    -categoria: String
    -ordem: int
  }
  class TipoBeneficio {
    <<enumeration>>
    DESCONTO_CATEGORIA
    ENTREGA_GRATUITA
    CASHBACK
    BONUS_DATA_COMEMORATIVA
  }

  Usuario <|-- Professor
  Usuario <|-- Aluno
  Usuario <|-- Empresa
  Usuario <|-- Admin
  Curso "1" -- "0..*" Aluno
  Professor "1" -- "0..*" Transacao
  Transacao "0..*" -- "1" Aluno
  Professor "0..*" -- "1" Instituicao
  Professor "1" -- "0..*" CotaSemestral : recebe
  Aluno "0..*" -- "1" Instituicao
  Empresa "1" -- "0..*" Vantagem : oferece
  Vantagem "1" -- "0..*" Troca
  Aluno "1" -- "0..*" Troca
  Aluno "1" -- "0..*" Carteira
  Professor "1" -- "0..*" Carteira : Egos de
  Aluno "remetente 1" -- "0..*" Transferencia
  Aluno "destinatario 1" -- "0..*" Transferencia
  Transferencia "0..*" -- "1" Professor
  Troca "1" *-- "1..*" TrocaDebito
  TrocaDebito "0..*" -- "1" Professor
  Professor "1" *-- "1" RegrasMoeda

  %% ---- padrões e integração MVC ----
  ConfiguracaoController --> ConfiguracaoSistema
  ConfiguracaoSistema --> Configuracoes
  ConfiguracaoSistema --> ParametrosSistema
  CotaSemestralService ..> ConfiguracaoSistema
  ResgateService ..> ConfiguracaoSistema
  VantagemService ..> ConfiguracaoSistema
  ProfessorService ..> ConfiguracaoSistema
  MontadorDeOferta ..> ConfiguracaoSistema
  ResgateService --> Resgate
  Resgate --> EstadoResgate
  Troca "1" *-- "1" Resgate
  EstadoResgate <|.. Solicitado
  EstadoResgate <|.. AguardandoUtilizacao
  EstadoResgate <|.. Confirmado
  EstadoResgate <|.. Cancelado
  EstadoResgate <|.. Expirado
  OfertaVantagem <|.. VantagemBase
  OfertaVantagem <|.. BeneficioAdicional
  BeneficioAdicional o-- OfertaVantagem
  VantagemBase --> Vantagem
  BeneficioAdicional <|-- DescontoCategoria
  BeneficioAdicional <|-- EntregaGratuita
  BeneficioAdicional <|-- CashbackMoedas
  BeneficioAdicional <|-- BonusDataComemorativa
  VantagemService --> MontadorDeOferta
  MontadorDeOferta --> BeneficioCadastrado
  BeneficioCadastrado --> Vantagem
  Configuracoes --> DataComemorativa
  Configuracoes --> RegrasPadrao
  RegrasPadrao ..> RegrasMoeda
  Resgate --> StatusResgate
  StatusResgate ..> EstadoResgate
  CashbackMoedas ..> ContextoUso
  BeneficioCadastrado --> TipoBeneficio
  CotaSemestralService ..> CotaSemestral
  ProfessorService ..> Professor
  ResgateController --> ResgateService
  VantagemController --> VantagemService
  ContextoUso --> OfertaVantagem
  ContextoUso --> CarteirasDoResgate
  CarteirasDoResgate <|.. MovimentoDeEgos
  ResgateService ..> MontadorDeOferta

  note for ConfiguracaoSistema "Singleton: escopo singleton do Spring (@Component).<br/>Valores num record imutável numa referência volatile,<br/>trocada só depois do commit."
  note for Resgate "Contexto do State: delega cada operação<br/>a status.estado(). Substitui Cupom."
  note for BeneficioAdicional "Decorator: repassa tudo à oferta envolvida<br/>e acrescenta um comportamento."
  note "Removido nesta release: Cupom (substituído por Resgate),<br/>StatusCupom (substituído por StatusResgate) e Cupom.usar()<br/>(virou ação do estado AguardandoUtilizacao)."

  style ConfiguracaoController fill:#3f25c9,stroke:#6a4cff,color:#fbf9fa
  style ConfiguracaoSistema fill:#3f25c9,stroke:#6a4cff,color:#fbf9fa
  style Configuracoes fill:#3f25c9,stroke:#6a4cff,color:#fbf9fa
  style DataComemorativa fill:#3f25c9,stroke:#6a4cff,color:#fbf9fa
  style ParametrosSistema fill:#3f25c9,stroke:#6a4cff,color:#fbf9fa
  style Resgate fill:#3f25c9,stroke:#6a4cff,color:#fbf9fa
  style EstadoResgate fill:#3f25c9,stroke:#6a4cff,color:#fbf9fa
  style Solicitado fill:#3f25c9,stroke:#6a4cff,color:#fbf9fa
  style AguardandoUtilizacao fill:#3f25c9,stroke:#6a4cff,color:#fbf9fa
  style Confirmado fill:#3f25c9,stroke:#6a4cff,color:#fbf9fa
  style Cancelado fill:#3f25c9,stroke:#6a4cff,color:#fbf9fa
  style Expirado fill:#3f25c9,stroke:#6a4cff,color:#fbf9fa
  style StatusResgate fill:#3f25c9,stroke:#6a4cff,color:#fbf9fa
  style ContextoUso fill:#3f25c9,stroke:#6a4cff,color:#fbf9fa
  style RegrasPadrao fill:#3f25c9,stroke:#6a4cff,color:#fbf9fa
  style CarteirasDoResgate fill:#3f25c9,stroke:#6a4cff,color:#fbf9fa
  style MovimentoDeEgos fill:#3f25c9,stroke:#6a4cff,color:#fbf9fa
  style OfertaVantagem fill:#3f25c9,stroke:#6a4cff,color:#fbf9fa
  style VantagemBase fill:#3f25c9,stroke:#6a4cff,color:#fbf9fa
  style BeneficioAdicional fill:#3f25c9,stroke:#6a4cff,color:#fbf9fa
  style DescontoCategoria fill:#3f25c9,stroke:#6a4cff,color:#fbf9fa
  style EntregaGratuita fill:#3f25c9,stroke:#6a4cff,color:#fbf9fa
  style CashbackMoedas fill:#3f25c9,stroke:#6a4cff,color:#fbf9fa
  style BonusDataComemorativa fill:#3f25c9,stroke:#6a4cff,color:#fbf9fa
  style MontadorDeOferta fill:#3f25c9,stroke:#6a4cff,color:#fbf9fa
  style BeneficioCadastrado fill:#3f25c9,stroke:#6a4cff,color:#fbf9fa
  style TipoBeneficio fill:#3f25c9,stroke:#6a4cff,color:#fbf9fa
  style CotaSemestralService stroke:#6a4cff,stroke-width:3px
  style ResgateService stroke:#6a4cff,stroke-width:3px
  style VantagemService stroke:#6a4cff,stroke-width:3px
  style ProfessorService stroke:#6a4cff,stroke-width:3px
  style ResgateController stroke:#6a4cff,stroke-width:3px
  style VantagemController stroke:#6a4cff,stroke-width:3px
```
