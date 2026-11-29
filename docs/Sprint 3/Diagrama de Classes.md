# Diagrama de Classes

Sprint 3 · transcrito de `Diagrama de Classes.png`.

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
  class Cupom {
    -codigo: String
    -status: StatusCupom
    -dataUso: Instant
    +usar(quando: Instant) void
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
  class StatusCupom {
    <<enumeration>>
    EMITIDO
    USADO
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
  Troca "1" *-- "1" Cupom
  Aluno "1" -- "0..*" Carteira
  Professor "1" -- "0..*" Carteira : Egos de
  Aluno "remetente 1" -- "0..*" Transferencia
  Aluno "destinatario 1" -- "0..*" Transferencia
  Transferencia "0..*" -- "1" Professor
  Troca "1" *-- "1..*" TrocaDebito
  TrocaDebito "0..*" -- "1" Professor
  Professor "1" *-- "1" RegrasMoeda

  note "Avisos e e-mails não são entidades.<br/>O aviso ao vivo sai do NotificacaoHandler (WebSocket);<br/>os e-mails de moedas (HU07) saem do EmailsDaTransacao, ao aluno e ao professor,<br/>e os do cupom (HU10) do EmailsDoCupom, ao aluno e à empresa."
```
