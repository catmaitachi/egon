# Diagrama Relacional

Sprint 2 · transcrito de `DiagramaRelacional.png`.

```mermaid
%%{init: {'theme': 'base', 'themeVariables': {'primaryColor': '#161415', 'primaryTextColor': '#fbf9fa', 'primaryBorderColor': '#6a4cff', 'secondaryColor': '#3f25c9', 'tertiaryColor': '#161415', 'lineColor': '#6a4cff', 'textColor': '#6a4cff', 'edgeLabelBackground': '#161415', 'clusterBkg': 'transparent', 'clusterBorder': '#6a4cff', 'titleColor': '#6a4cff', 'noteBkgColor': '#3f25c9', 'noteTextColor': '#fbf9fa', 'noteBorderColor': '#6a4cff', 'rowOdd': '#161415', 'rowEven': '#0b0a0b', 'relationLabelBackground': '#161415', 'relationLabelColor': '#fbf9fa'}, 'themeCSS': '.labelBkg{background-color:#161415!important}.relationshipLine{stroke-width:1.75px}', 'er': {'nodeSpacing': 70, 'rankSpacing': 80, 'entityPadding': 14, 'diagramPadding': 16}, 'flowchart': {'curve': 'linear'}}}%%
erDiagram
  PROFESSOR_CURSO["PROFESSOR_CURSO"] {
    CHAR(11) cpf_professor PK, FK
    INT id_curso PK, FK
  }
  PROFESSOR["PROFESSOR"] {
    CHAR(11) cpf PK
    VARCHAR(100) nome
    VARCHAR(60) departamento
    VARCHAR(50) login UK
    VARCHAR(255) senha
    INT saldo
    CHAR(14) cnpj_instituicao FK
  }
  CURSO["CURSO"] {
    INT id_curso PK
    VARCHAR(100) nome
  }
  TRANSACAO["TRANSACAO"] {
    UUID id_transacao PK
    INT valor
    DATETIME data
    CHAR(11) cpf_professor FK
    CHAR(11) cpf_aluno FK
    TEXT motivo
  }
  INSTITUICAO["INSTITUICAO"] {
    CHAR(14) cnpj PK
    VARCHAR(100) nome
    VARCHAR(30) tipo
  }
  TROCA["TROCA"] {
    UUID id_troca PK
    DATETIME data
    INT valor
    CHAR(11) cpf_aluno FK
    INT id_vantagem FK
  }
  ALUNO["ALUNO"] {
    CHAR(11) cpf PK
    VARCHAR(100) nome
    VARCHAR(100) email UK
    VARCHAR(50) login UK
    VARCHAR(255) senha
    CHAR(14) cnpj_instituicao FK
    INT id_curso FK
    VARCHAR(20) rg
    VARCHAR(255) endereco
    INT saldo
  }
  VANTAGEM["VANTAGEM"] {
    INT id_vantagem PK
    VARCHAR(100) nome
    VARCHAR(30) tipo
    CHAR(14) cnpj_empresa FK
    TEXT descricao
    VARCHAR(255) foto
    INT custo
  }
  CUPOM["CUPOM"] {
    VARCHAR(20) codigo PK
    UUID id_troca FK, UK
  }
  NOTIFICACAO["NOTIFICACAO"] {
    INT id_notificacao PK
    VARCHAR(255) descricao
    VARCHAR(20) codigo_cupom FK
    CHAR(11) cpf_aluno FK
    CHAR(14) cnpj_empresa FK
  }
  EMPRESA["EMPRESA"] {
    CHAR(14) cnpj PK
    VARCHAR(100) nome
    VARCHAR(100) email UK
    VARCHAR(50) login UK
    VARCHAR(255) senha
  }
  COTA_SEMESTRAL["COTA_SEMESTRAL"] {
    INT id_cota PK
    CHAR(11) cpf_professor FK
    VARCHAR(6) semestre
    INT valor
    DATETIME data
  }
  PROFESSOR ||--o{ PROFESSOR_CURSO : ""
  CURSO ||--o{ PROFESSOR_CURSO : ""
  INSTITUICAO ||--o{ PROFESSOR : ""
  PROFESSOR ||--o{ TRANSACAO : ""
  ALUNO ||--o{ TRANSACAO : ""
  INSTITUICAO ||--o{ ALUNO : ""
  CURSO ||--o{ ALUNO : ""
  ALUNO ||--o{ TROCA : ""
  VANTAGEM ||--o{ TROCA : ""
  EMPRESA ||--o{ VANTAGEM : ""
  TROCA ||--o| CUPOM : ""
  CUPOM ||--o{ NOTIFICACAO : ""
  ALUNO ||--o{ NOTIFICACAO : ""
  EMPRESA ||--o{ NOTIFICACAO : ""
  PROFESSOR ||--o{ COTA_SEMESTRAL : ""
```

Grupos e notas do original:

- Legenda
- Acadêmico
- Moedas
- Vantagens
- PK chave primária FK chave estrangeira UK valor único / Linhas: o lado com || é a tabela referenciada (exatamente um); / o lado com o< pode ter zero ou muitos, o| zero ou um.
