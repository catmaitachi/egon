# Diagrama de Classes

Sprint 1 · transcrito de `Diagrama de Classes.png`.

```mermaid
%%{init: {'theme': 'base', 'themeVariables': {'primaryColor': '#161415', 'primaryTextColor': '#fbf9fa', 'primaryBorderColor': '#6a4cff', 'secondaryColor': '#3f25c9', 'tertiaryColor': '#161415', 'lineColor': '#6a4cff', 'textColor': '#6a4cff', 'edgeLabelBackground': '#161415', 'clusterBkg': 'transparent', 'clusterBorder': '#6a4cff', 'titleColor': '#6a4cff', 'noteBkgColor': '#3f25c9', 'noteTextColor': '#fbf9fa', 'noteBorderColor': '#6a4cff', 'classText': '#fbf9fa'}, 'themeCSS': '.relation{stroke-width:1.75px}.edgeTerminals text,.edgeTerminals span{fill:#6a4cff!important;color:#6a4cff!important;font-size:13px!important;font-weight:600;line-height:1.1!important}.edgeTerminals foreignObject{overflow:visible}.edgeLabel p{padding:2px 6px}', 'class': {'nodeSpacing': 70, 'rankSpacing': 80, 'padding': 14, 'diagramPadding': 16}, 'flowchart': {'curve': 'linear'}}}%%
classDiagram
  class Usuario {
    <<abstract>>
    -login: String
    -senha: String
    +fazerLogin() boolean
  }
  class Aluno {
    -nome: String
    -email: String
    -cpf: String
    -rg: String
    -endereco: String
    -saldo: int
    +cadastrarAluno() void
  }
  class Professor {
    -nome: String
    -cpf: String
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
    -data: LocalDate
    +creditarCota() void
  }
  class Transacao {
    -idTransacao: UUID
    -data: LocalDate
    -valor: int
    -motivo: String
    +enviarMoedas() void
  }
  class Vantagem {
    -nome: String
    -descricao: String
    -foto: String
    -custo: int
    -tipo: TipoVantagem
    +cadastrarVantagem() void
  }
  class TipoVantagem {
    <<enumeration>>
    DESCONTO
    PRODUTO
    SERVICO
  }
  class Troca {
    -idTroca: UUID
    -data: LocalDate
    -valor: int
    +realizarTroca() void
  }
  class Cupom {
    -codigo: String
    +gerarCupom() void
  }
  class Notificacao {
    -descricao: String
    +enviarNotificacao() void
  }

  Usuario <|-- Professor
  Usuario <|-- Aluno
  Usuario <|-- Empresa
  Curso "0..*" -- "1..*" Professor : dá aula
  Curso "1" -- "0..*" Aluno
  Professor "1" -- "0..*" Transacao
  Transacao "0..*" -- "1" Aluno
  Professor "0..*" -- "1" Instituicao
  Professor "1" -- "0..*" CotaSemestral : recebe
  Aluno "0..*" -- "1" Instituicao
  Notificacao "0..*" -- "1" Empresa
  Notificacao "0..*" -- "1" Aluno
  Notificacao "0..*" -- "1" Cupom
  Empresa "1" -- "0..*" Vantagem : oferece
  Vantagem "1" -- "0..*" Troca
  Aluno "1" -- "0..*" Troca
  Troca "1" *-- "1" Cupom
```
