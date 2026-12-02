# Diagrama de Classes

Sprint 4 (Lab05S02) · o [diagrama da Sprint 3](../Sprint%203/Diagrama%20de%20Classes.md) com os [padrões GoF](Padroes%20de%20Projeto.md), dividido em pacotes.

Os pacotes são recortes funcionais dos pacotes Java `model`, `service` e `controller`: cada padrão fica junto de quem o usa. As caixas mostram os membros que importam para o desenho; DTOs, acessores, repositórios (exceto o do Singleton) e infraestrutura ficam de fora. As operações da análise da Sprint 1 (`fazerLogin()`, `cadastrarAluno()`, `enviarMoedas()`, `realizarTroca()`…) continuam no [diagrama da Sprint 3](../Sprint%203/Diagrama%20de%20Classes.md); aqui estão só as do código.

Legenda:

- **Cores.** Roxo é classe nova. Contorno roxo grosso é classe que já existia e passa a usar um padrão. Tracejado é classe de outro pacote (o nome do pacote vem entre «»), só para mostrar a ligação.
- **Setas.** Seta sólida é associação navegável: campo da classe, inclusive dependência injetada. Seta tracejada é dependência de uso (parâmetro, retorno, criação). Losango cheio é composição (parte embutida ou com ciclo de vida da classe dona).
- **Visibilidade.** `+` público, `-` privado, `#` protegido, `~` pacote (os handlers dos controllers). `$` marca método estático.

## Pacotes

Cada seta tracejada diz que o pacote de origem usa classes do pacote de destino. Em roxo, os pacotes dos padrões.

```mermaid
%%{init: {'theme': 'base', 'themeVariables': {'primaryColor': '#161415', 'primaryTextColor': '#fbf9fa', 'primaryBorderColor': '#6a4cff', 'secondaryColor': '#3f25c9', 'tertiaryColor': '#161415', 'lineColor': '#6a4cff', 'textColor': '#6a4cff', 'edgeLabelBackground': '#161415', 'clusterBkg': 'transparent', 'clusterBorder': '#6a4cff', 'titleColor': '#6a4cff', 'noteBkgColor': '#3f25c9', 'noteTextColor': '#fbf9fa', 'noteBorderColor': '#6a4cff', 'classText': '#fbf9fa'}, 'themeCSS': '.relation{stroke-width:1.75px}.edgeTerminals text,.edgeTerminals span{fill:#6a4cff!important;color:#6a4cff!important;font-size:13px!important;font-weight:600;line-height:1.1!important}.edgeTerminals foreignObject{overflow:visible}.edgeLabel p{padding:2px 6px}', 'class': {'nodeSpacing': 90, 'rankSpacing': 110, 'padding': 18, 'diagramPadding': 24, 'hideEmptyMembersBox': true}, 'flowchart': {'curve': 'basis'}}}%%
flowchart LR
  usuarios["usuarios"]
  moedas["moedas"]
  vantagens["vantagens"]
  configuracao["configuracao"]
  resgate["resgate"]
  oferta["oferta"]
  accTitle: Dependências entre os pacotes
  configuracao -.-> usuarios
  moedas -.-> configuracao
  moedas -.-> usuarios
  oferta -.-> configuracao
  oferta -.-> moedas
  oferta -.-> resgate
  oferta -.-> usuarios
  oferta -.-> vantagens
  resgate -.-> configuracao
  resgate -.-> moedas
  resgate -.-> oferta
  resgate -.-> usuarios
  resgate -.-> vantagens
  vantagens -.-> oferta
  vantagens -.-> usuarios
  classDef novo fill:#3f25c9,stroke:#6a4cff,color:#fbf9fa
  class configuracao,resgate,oferta novo
```

## Usuários

Domínio da Sprint 3: perfis, instituição e curso. `Usuario` é `@MappedSuperclass`: cada perfil tem sua própria tabela. `RegrasMoeda` fica embutida (`@Embedded`) no professor.

```mermaid
%%{init: {'theme': 'base', 'themeVariables': {'primaryColor': '#161415', 'primaryTextColor': '#fbf9fa', 'primaryBorderColor': '#6a4cff', 'secondaryColor': '#3f25c9', 'tertiaryColor': '#161415', 'lineColor': '#6a4cff', 'textColor': '#6a4cff', 'edgeLabelBackground': '#161415', 'clusterBkg': 'transparent', 'clusterBorder': '#6a4cff', 'titleColor': '#6a4cff', 'noteBkgColor': '#3f25c9', 'noteTextColor': '#fbf9fa', 'noteBorderColor': '#6a4cff', 'classText': '#fbf9fa'}, 'themeCSS': '.relation{stroke-width:1.75px}.edgeTerminals text,.edgeTerminals span{fill:#6a4cff!important;color:#6a4cff!important;font-size:13px!important;font-weight:600;line-height:1.1!important}.edgeTerminals foreignObject{overflow:visible}.edgeLabel p{padding:2px 6px}', 'class': {'nodeSpacing': 90, 'rankSpacing': 110, 'padding': 18, 'diagramPadding': 24, 'hideEmptyMembersBox': true}, 'flowchart': {'curve': 'linear'}}}%%
classDiagram
  direction TB
  class Aluno {
    -nome: String
    -email: String
    -cpf: String
    -rg: String
    -endereco: String
  }
  class Usuario {
    <<abstract>>
    -id: UUID
    -login: String
    -senha: String
  }
  class Empresa {
    -nome: String
    -cnpj: String
    -email: String
  }
  class Professor {
    -nome: String
    -cpf: String
    -email: String
    -departamento: String
    -saldo: int
  }
  class Instituicao {
    -id: UUID
    -nome: String
    -cnpj: String
    -tipo: String
  }
  class Curso {
    -id: Integer
    -nome: String
  }
  class Admin {
    -nome: String
  }
  class RegrasMoeda {
    <<embeddable>>
    -permiteRepasse: boolean
    -exigeAprovacao: boolean
    -valorMaximo: Integer
    -limiteMensal: Integer
    -mesmoCurso: boolean
  }

  Usuario <|-- Empresa
  Aluno "0..*" --> "1" Curso
  Usuario <|-- Aluno
  Usuario <|-- Admin
  Professor "1" *-- "1" RegrasMoeda : regras
  Professor "0..*" --> "1" Instituicao
  Usuario <|-- Professor
  Aluno "0..*" --> "1" Instituicao

```

## Moedas

Domínio da Sprint 3: carteiras, envios, repasses e cota semestral. Há uma carteira por par aluno e professor (restrição única em `aluno_id` e `professor_id`), por isso cada lado da carteira continua `0..*`.

```mermaid
%%{init: {'theme': 'base', 'themeVariables': {'primaryColor': '#161415', 'primaryTextColor': '#fbf9fa', 'primaryBorderColor': '#6a4cff', 'secondaryColor': '#3f25c9', 'tertiaryColor': '#161415', 'lineColor': '#6a4cff', 'textColor': '#6a4cff', 'edgeLabelBackground': '#161415', 'clusterBkg': 'transparent', 'clusterBorder': '#6a4cff', 'titleColor': '#6a4cff', 'noteBkgColor': '#3f25c9', 'noteTextColor': '#fbf9fa', 'noteBorderColor': '#6a4cff', 'classText': '#fbf9fa'}, 'themeCSS': '.relation{stroke-width:1.75px}.edgeTerminals text,.edgeTerminals span{fill:#6a4cff!important;color:#6a4cff!important;font-size:13px!important;font-weight:600;line-height:1.1!important}.edgeTerminals foreignObject{overflow:visible}.edgeLabel p{padding:2px 6px}', 'class': {'nodeSpacing': 90, 'rankSpacing': 110, 'padding': 18, 'diagramPadding': 24, 'hideEmptyMembersBox': true}, 'flowchart': {'curve': 'linear'}}}%%
classDiagram
  direction TB
  class CotaSemestralService {
    <<service>>
    +creditar() void
    +creditar(professor: Professor) void
  }
  class Carteira {
    -id: UUID
    -saldo: int
    +creditar(valor: int) void
    +debitar(valor: int) void
  }
  class Professor {
    <<usuarios>>
  }
  class Transacao {
    -id: UUID
    -data: Instant
    -valor: int
    -motivo: String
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
  class StatusTransferencia {
    <<enumeration>>
    PENDENTE
    APROVADA
    RECUSADA
    CANCELADA
  }
  class Aluno {
    <<usuarios>>
  }
  class ProfessorService {
    <<service>>
    +cadastrar(requisicao: ProfessorCadastroRequest) ProfessorResponse
  }
  class CotaSemestral {
    -id: Long
    -semestre: String
    -valor: int
    -data: Instant
  }

  ProfessorService ..> Professor
  Transferencia "0..*" --> "1" Professor
  Transferencia "0..*" --> "1" Aluno : remetente
  CotaSemestralService ..> Professor
  ProfessorService --> CotaSemestralService
  Carteira "0..*" --> "1" Professor : Egos de
  Carteira "0..*" --> "1" Aluno
  CotaSemestralService ..> CotaSemestral
  CotaSemestral "0..*" --> "1" Professor : recebe
  Transacao "0..*" --> "1" Aluno
  Transferencia "0..*" --> "1" Aluno : destinatario
  Transacao "0..*" --> "1" Professor

  style CotaSemestralService stroke:#6a4cff,stroke-width:3px
  style ProfessorService stroke:#6a4cff,stroke-width:3px
  style Aluno fill:#161415,stroke:#6a4cff,stroke-width:1px,stroke-dasharray:5 4,color:#a99cff
  style Professor fill:#161415,stroke:#6a4cff,stroke-width:1px,stroke-dasharray:5 4,color:#a99cff
```

## Vantagens

Domínio da Sprint 3: o que a empresa oferece e a troca do aluno. A referência fica no débito (`TrocaDebito.troca`); o resgate grava pelo menos um débito por troca concluída, regra do fluxo e não do mapeamento.

```mermaid
%%{init: {'theme': 'base', 'themeVariables': {'primaryColor': '#161415', 'primaryTextColor': '#fbf9fa', 'primaryBorderColor': '#6a4cff', 'secondaryColor': '#3f25c9', 'tertiaryColor': '#161415', 'lineColor': '#6a4cff', 'textColor': '#6a4cff', 'edgeLabelBackground': '#161415', 'clusterBkg': 'transparent', 'clusterBorder': '#6a4cff', 'titleColor': '#6a4cff', 'noteBkgColor': '#3f25c9', 'noteTextColor': '#fbf9fa', 'noteBorderColor': '#6a4cff', 'classText': '#fbf9fa'}, 'themeCSS': '.relation{stroke-width:1.75px}.edgeTerminals text,.edgeTerminals span{fill:#6a4cff!important;color:#6a4cff!important;font-size:13px!important;font-weight:600;line-height:1.1!important}.edgeTerminals foreignObject{overflow:visible}.edgeLabel p{padding:2px 6px}', 'class': {'nodeSpacing': 90, 'rankSpacing': 110, 'padding': 18, 'diagramPadding': 24, 'hideEmptyMembersBox': true}, 'flowchart': {'curve': 'linear'}}}%%
classDiagram
  direction TB
  class Troca {
    -id: UUID
    -data: Instant
    -valor: int
  }
  class TipoVantagem {
    <<enumeration>>
    DESCONTO
    PRODUTO
    SERVICO
  }
  class Professor {
    <<usuarios>>
  }
  class Aluno {
    <<usuarios>>
  }
  class Vantagem {
    -id: UUID
    -nome: String
    -descricao: String
    -foto: String
    -custo: int
    -tipo: TipoVantagem
  }
  class TrocaDebito {
    -id: UUID
    -valor: int
  }
  class Empresa {
    <<usuarios>>
  }

  TrocaDebito "0..*" --> "1" Troca : troca
  TrocaDebito "0..*" --> "1" Professor
  Troca "0..*" --> "1" Aluno
  Vantagem "0..*" --> "1" Empresa : empresa
  Troca "0..*" --> "1" Vantagem

  style Empresa fill:#161415,stroke:#6a4cff,stroke-width:1px,stroke-dasharray:5 4,color:#a99cff
  style Aluno fill:#161415,stroke:#6a4cff,stroke-width:1px,stroke-dasharray:5 4,color:#a99cff
  style Professor fill:#161415,stroke:#6a4cff,stroke-width:1px,stroke-dasharray:5 4,color:#a99cff
```

## Configuração · Singleton (2.1)

`ConfiguracaoSistema` é singleton do Spring (`@Component`). Os valores ficam num record imutável, numa referência `volatile` trocada só depois do commit. O bean guarda o repositório e usa a entidade só nas operações. As classes tracejadas são os serviços de outros pacotes que leem a configuração.

```mermaid
%%{init: {'theme': 'base', 'themeVariables': {'primaryColor': '#161415', 'primaryTextColor': '#fbf9fa', 'primaryBorderColor': '#6a4cff', 'secondaryColor': '#3f25c9', 'tertiaryColor': '#161415', 'lineColor': '#6a4cff', 'textColor': '#6a4cff', 'edgeLabelBackground': '#161415', 'clusterBkg': 'transparent', 'clusterBorder': '#6a4cff', 'titleColor': '#6a4cff', 'noteBkgColor': '#3f25c9', 'noteTextColor': '#fbf9fa', 'noteBorderColor': '#6a4cff', 'classText': '#fbf9fa'}, 'themeCSS': '.relation{stroke-width:1.75px}.edgeTerminals text,.edgeTerminals span{fill:#6a4cff!important;color:#6a4cff!important;font-size:13px!important;font-weight:600;line-height:1.1!important}.edgeTerminals foreignObject{overflow:visible}.edgeLabel p{padding:2px 6px}', 'class': {'nodeSpacing': 90, 'rankSpacing': 110, 'padding': 18, 'diagramPadding': 24, 'hideEmptyMembersBox': true}, 'flowchart': {'curve': 'linear'}}}%%
classDiagram
  direction TB
  class ConfiguracaoController {
    ~consultar() ConfiguracoesResponse
    ~atualizar(req: ConfiguracoesRequest) ConfiguracoesResponse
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
    +de(regras: RegrasMoeda)$ RegrasPadrao
  }
  class DataComemorativa {
    <<record>>
    dia: int
    mes: int
    nome: String
  }
  class ParametrosSistema {
    <<entity>>
    -id: Integer = 1
    -cotaSemestral: int
    -validadeCupomDias: int
    -percentualMaximoBeneficios: int
    -estornarAoExpirar: boolean
    -datasComemorativas: List~DataComemorativa~
    -regrasPadrao: RegrasMoeda
  }
  class ParametrosSistemaRepository {
    <<interface>>
  }
  class RegrasMoeda {
    <<usuarios>>
  }
  class CotaSemestralService {
    <<moedas>>
  }
  class ProfessorService {
    <<moedas>>
  }
  class ResgateService {
    <<resgate>>
  }
  class VantagemService {
    <<oferta>>
  }
  class MontadorDeOferta {
    <<oferta>>
  }

  ConfiguracaoController --> ConfiguracaoSistema
  ConfiguracaoSistema --> "1" Configuracoes : atual
  ConfiguracaoSistema --> ParametrosSistemaRepository : parametros
  ConfiguracaoSistema ..> ParametrosSistema
  Configuracoes --> "1" RegrasPadrao
  Configuracoes --> "0..*" DataComemorativa
  ParametrosSistema "1" *-- "0..*" DataComemorativa
  ParametrosSistema "1" *-- "1" RegrasMoeda : regrasPadrao
  RegrasPadrao ..> RegrasMoeda
  CotaSemestralService --> ConfiguracaoSistema
  ProfessorService --> ConfiguracaoSistema
  ResgateService --> ConfiguracaoSistema
  VantagemService --> ConfiguracaoSistema
  MontadorDeOferta --> ConfiguracaoSistema

  style ConfiguracaoController fill:#3f25c9,stroke:#6a4cff,color:#fbf9fa
  style ConfiguracaoSistema fill:#3f25c9,stroke:#6a4cff,color:#fbf9fa
  style Configuracoes fill:#3f25c9,stroke:#6a4cff,color:#fbf9fa
  style RegrasPadrao fill:#3f25c9,stroke:#6a4cff,color:#fbf9fa
  style DataComemorativa fill:#3f25c9,stroke:#6a4cff,color:#fbf9fa
  style ParametrosSistema fill:#3f25c9,stroke:#6a4cff,color:#fbf9fa
  style RegrasMoeda fill:#161415,stroke:#6a4cff,stroke-width:1px,stroke-dasharray:5 4,color:#a99cff
  style CotaSemestralService fill:#161415,stroke:#6a4cff,stroke-width:1px,stroke-dasharray:5 4,color:#a99cff
  style ProfessorService fill:#161415,stroke:#6a4cff,stroke-width:1px,stroke-dasharray:5 4,color:#a99cff
  style ResgateService fill:#161415,stroke:#6a4cff,stroke-width:1px,stroke-dasharray:5 4,color:#a99cff
  style VantagemService fill:#161415,stroke:#6a4cff,stroke-width:1px,stroke-dasharray:5 4,color:#a99cff
  style MontadorDeOferta fill:#161415,stroke:#6a4cff,stroke-width:1px,stroke-dasharray:5 4,color:#a99cff
```

## Resgate · State (2.3)

`Resgate` é o contexto: delega cada operação a `status.estado()`. Cada constante de `StatusResgate` guarda o seu objeto de estado. As operações de `EstadoResgate` são `default` em Java e recusam a ação; cada estado sobrescreve só o que permite (por isso `Cancelado` não tem membros). Substitui `Cupom`.

```mermaid
%%{init: {'theme': 'base', 'themeVariables': {'primaryColor': '#161415', 'primaryTextColor': '#fbf9fa', 'primaryBorderColor': '#6a4cff', 'secondaryColor': '#3f25c9', 'tertiaryColor': '#161415', 'lineColor': '#6a4cff', 'textColor': '#6a4cff', 'edgeLabelBackground': '#161415', 'clusterBkg': 'transparent', 'clusterBorder': '#6a4cff', 'titleColor': '#6a4cff', 'noteBkgColor': '#3f25c9', 'noteTextColor': '#fbf9fa', 'noteBorderColor': '#6a4cff', 'classText': '#fbf9fa'}, 'themeCSS': '.relation{stroke-width:1.75px}.edgeTerminals text,.edgeTerminals span{fill:#6a4cff!important;color:#6a4cff!important;font-size:13px!important;font-weight:600;line-height:1.1!important}.edgeTerminals foreignObject{overflow:visible}.edgeLabel p{padding:2px 6px}', 'class': {'nodeSpacing': 90, 'rankSpacing': 110, 'padding': 18, 'diagramPadding': 24, 'hideEmptyMembersBox': true}, 'flowchart': {'curve': 'linear'}}}%%
classDiagram
  direction TB
  class Confirmado {
    +confirmar(r: Resgate, ctx: ContextoUso) boolean
  }
  class MovimentoDeEgos {
    <<component>>
  }
  class ResgateService {
    <<service>>
    +resgatar(idAluno: UUID, idVantagem: UUID) CupomResponse
    +confirmar(empresa: UUID, digitado: String) ConfirmacaoResultado
    +cancelar(quem: ContaLogada, digitado: String) CupomResponse
    +expirarVencidos() void
  }
  class StatusResgate {
    <<enumeration>>
    SOLICITADO
    AGUARDANDO_UTILIZACAO
    CONFIRMADO
    CANCELADO
    EXPIRADO
    +estado() EstadoResgate
  }
  class CarteirasDoResgate {
    <<interface>>
    +estornar(r: Resgate) void
    +devolver(r: Resgate, egos: int) void
  }
  class Expirado {
    +confirmar(r: Resgate, ctx: ContextoUso) boolean
  }
  class Solicitado {
    +gerarCupom(r: Resgate, codigo: String, ctx: ContextoUso) void
  }
  class Cancelado
  class AguardandoUtilizacao {
    +confirmar(r: Resgate, ctx: ContextoUso) boolean
    +cancelar(r: Resgate, ctx: ContextoUso) void
    +expirar(r: Resgate, ctx: ContextoUso) void
  }
  class EstadoResgate {
    <<interface>>
    +gerarCupom(r: Resgate, codigo: String, ctx: ContextoUso) void
    +confirmar(r: Resgate, ctx: ContextoUso) boolean
    +cancelar(r: Resgate, ctx: ContextoUso) void
    +expirar(r: Resgate, ctx: ContextoUso) void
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
  class OfertaVantagem {
    <<oferta>>
  }
  class MontadorDeOferta {
    <<oferta>>
  }
  class ResgateController {
    ~resgatar(id: UUID, req: ResgateRequest) CupomResponse
    ~confirmar(id: UUID, codigo: String) CupomResponse
    ~cancelar(codigo: String, conta: ContaLogada) CupomResponse
  }
  class Troca {
    <<vantagens>>
  }
  class ContextoUso {
    <<record>>
    agora: Instant
    configuracoes: Configuracoes
    carteiras: CarteirasDoResgate
    oferta: OfertaVantagem
  }
  class Configuracoes {
    <<configuracao>>
  }

  ResgateService --> MovimentoDeEgos
  EstadoResgate <|.. AguardandoUtilizacao
  Resgate ..> EstadoResgate
  EstadoResgate <|.. Confirmado
  ContextoUso --> Configuracoes
  ContextoUso --> CarteirasDoResgate
  Resgate "0..1" --> "1" Troca : troca
  CarteirasDoResgate <|.. MovimentoDeEgos
  ResgateService --> MontadorDeOferta
  ContextoUso --> OfertaVantagem
  EstadoResgate <|.. Expirado
  StatusResgate "1" --> "1" EstadoResgate : estado
  ResgateService ..> ContextoUso : cria
  EstadoResgate <|.. Cancelado
  Resgate ..> ContextoUso
  EstadoResgate ..> ContextoUso
  ResgateController --> ResgateService
  EstadoResgate <|.. Solicitado
  ResgateService ..> Resgate

  style ResgateController stroke:#6a4cff,stroke-width:3px
  style ResgateService stroke:#6a4cff,stroke-width:3px
  style Resgate fill:#3f25c9,stroke:#6a4cff,color:#fbf9fa
  style StatusResgate fill:#3f25c9,stroke:#6a4cff,color:#fbf9fa
  style EstadoResgate fill:#3f25c9,stroke:#6a4cff,color:#fbf9fa
  style Solicitado fill:#3f25c9,stroke:#6a4cff,color:#fbf9fa
  style AguardandoUtilizacao fill:#3f25c9,stroke:#6a4cff,color:#fbf9fa
  style Confirmado fill:#3f25c9,stroke:#6a4cff,color:#fbf9fa
  style Cancelado fill:#3f25c9,stroke:#6a4cff,color:#fbf9fa
  style Expirado fill:#3f25c9,stroke:#6a4cff,color:#fbf9fa
  style ContextoUso fill:#3f25c9,stroke:#6a4cff,color:#fbf9fa
  style CarteirasDoResgate fill:#3f25c9,stroke:#6a4cff,color:#fbf9fa
  style MovimentoDeEgos fill:#3f25c9,stroke:#6a4cff,color:#fbf9fa
  style MontadorDeOferta fill:#161415,stroke:#6a4cff,stroke-width:1px,stroke-dasharray:5 4,color:#a99cff
  style Troca fill:#161415,stroke:#6a4cff,stroke-width:1px,stroke-dasharray:5 4,color:#a99cff
  style Configuracoes fill:#161415,stroke:#6a4cff,stroke-width:1px,stroke-dasharray:5 4,color:#a99cff
  style OfertaVantagem fill:#161415,stroke:#6a4cff,stroke-width:1px,stroke-dasharray:5 4,color:#a99cff
```

## Oferta · Decorator (2.5)

`BeneficioAdicional` repassa tudo à oferta `envolvida` e acrescenta um comportamento. `MontadorDeOferta` monta a cadeia a partir dos `BeneficioCadastrado` da vantagem.

```mermaid
%%{init: {'theme': 'base', 'themeVariables': {'primaryColor': '#161415', 'primaryTextColor': '#fbf9fa', 'primaryBorderColor': '#6a4cff', 'secondaryColor': '#3f25c9', 'tertiaryColor': '#161415', 'lineColor': '#6a4cff', 'textColor': '#6a4cff', 'edgeLabelBackground': '#161415', 'clusterBkg': 'transparent', 'clusterBorder': '#6a4cff', 'titleColor': '#6a4cff', 'noteBkgColor': '#3f25c9', 'noteTextColor': '#fbf9fa', 'noteBorderColor': '#6a4cff', 'classText': '#fbf9fa'}, 'themeCSS': '.relation{stroke-width:1.75px}.edgeTerminals text,.edgeTerminals span{fill:#6a4cff!important;color:#6a4cff!important;font-size:13px!important;font-weight:600;line-height:1.1!important}.edgeTerminals foreignObject{overflow:visible}.edgeLabel p{padding:2px 6px}', 'class': {'nodeSpacing': 90, 'rankSpacing': 110, 'padding': 18, 'diagramPadding': 24, 'hideEmptyMembersBox': true}, 'flowchart': {'curve': 'linear'}}}%%
classDiagram
  direction TB
  class FotoArmazem {
    <<component>>
  }
  class MontadorDeOferta {
    +montar(v: Vantagem) OfertaVantagem
    +hoje() LocalDate
  }
  class TipoBeneficio {
    <<enumeration>>
    DESCONTO_CATEGORIA
    ENTREGA_GRATUITA
    CASHBACK
    BONUS_DATA_COMEMORATIVA
  }
  class EntregaGratuita {
    +beneficios() List~String~
  }
  class DescontoCategoria {
    -texto: String
    +descricao() String
  }
  class ContextoUso {
    <<resgate>>
  }
  class BeneficioCadastrado {
    <<entity>>
    -id: UUID
    -tipo: TipoBeneficio
    -valor: Integer
    -categoria: String
    -ordem: int
  }
  class Resgate {
    <<resgate>>
  }
  class VantagemController {
    ~catalogo() List~VantagemCatalogoResponse~
    ~cadastrar(id: UUID, req: VantagemRequest, foto) VantagemResponse
  }
  class VantagemBase {
    -vantagem: Vantagem
  }
  class Vantagem {
    <<vantagens>>
  }
  class VantagemService {
    <<service>>
    +catalogo() List~VantagemCatalogoResponse~
  }
  class BeneficioAdicional {
    <<abstract>>
    #envolvida: OfertaVantagem
  }
  class OfertaVantagem {
    <<interface>>
    +custo(data: LocalDate) int
    +descricao() String
    +beneficios() List~String~
    +aoConfirmarUso(ctx: ContextoUso, r: Resgate) void
  }
  class CashbackMoedas {
    -egos: int
    +aoConfirmarUso(ctx: ContextoUso, r: Resgate) void
  }
  class BonusDataComemorativa {
    -percentual: int
    -datas: List~DataComemorativa~
    +custo(data: LocalDate) int
  }
  class DataComemorativa {
    <<configuracao>>
  }

  BeneficioAdicional <|-- CashbackMoedas
  BonusDataComemorativa --> "0..*" DataComemorativa : datas
  Vantagem "1" *-- "0..*" BeneficioCadastrado
  BeneficioAdicional <|-- EntregaGratuita
  OfertaVantagem <|.. VantagemBase
  OfertaVantagem ..> Resgate
  OfertaVantagem ..> ContextoUso
  MontadorDeOferta ..> BeneficioCadastrado
  OfertaVantagem <|.. BeneficioAdicional
  BeneficioAdicional <|-- BonusDataComemorativa
  VantagemController --> VantagemService
  VantagemService --> FotoArmazem : fotos
  MontadorDeOferta ..> OfertaVantagem : monta
  VantagemBase --> "1" Vantagem : vantagem
  BeneficioAdicional <|-- DescontoCategoria
  BeneficioAdicional --> "1" OfertaVantagem : envolvida
  VantagemController --> FotoArmazem : fotos
  VantagemService --> MontadorDeOferta
  MontadorDeOferta ..> Vantagem

  style VantagemController stroke:#6a4cff,stroke-width:3px
  style VantagemService stroke:#6a4cff,stroke-width:3px
  style MontadorDeOferta fill:#3f25c9,stroke:#6a4cff,color:#fbf9fa
  style BeneficioCadastrado fill:#3f25c9,stroke:#6a4cff,color:#fbf9fa
  style TipoBeneficio fill:#3f25c9,stroke:#6a4cff,color:#fbf9fa
  style OfertaVantagem fill:#3f25c9,stroke:#6a4cff,color:#fbf9fa
  style VantagemBase fill:#3f25c9,stroke:#6a4cff,color:#fbf9fa
  style BeneficioAdicional fill:#3f25c9,stroke:#6a4cff,color:#fbf9fa
  style DescontoCategoria fill:#3f25c9,stroke:#6a4cff,color:#fbf9fa
  style EntregaGratuita fill:#3f25c9,stroke:#6a4cff,color:#fbf9fa
  style CashbackMoedas fill:#3f25c9,stroke:#6a4cff,color:#fbf9fa
  style BonusDataComemorativa fill:#3f25c9,stroke:#6a4cff,color:#fbf9fa
  style Vantagem fill:#161415,stroke:#6a4cff,stroke-width:1px,stroke-dasharray:5 4,color:#a99cff
  style DataComemorativa fill:#161415,stroke:#6a4cff,stroke-width:1px,stroke-dasharray:5 4,color:#a99cff
  style ContextoUso fill:#161415,stroke:#6a4cff,stroke-width:1px,stroke-dasharray:5 4,color:#a99cff
  style Resgate fill:#161415,stroke:#6a4cff,stroke-width:1px,stroke-dasharray:5 4,color:#a99cff
```

## Removido nesta release

`Cupom` (substituído por `Resgate`), `StatusCupom` (substituído por `StatusResgate`) e `Cupom.usar()`, que virou ação do estado `AguardandoUtilizacao`.
