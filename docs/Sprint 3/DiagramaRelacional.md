# Diagrama Relacional

Sprint 3 · transcrito de `DiagramaRelacional.png`.

```mermaid
%%{init: {'theme': 'base', 'themeVariables': {'primaryColor': '#161415', 'primaryTextColor': '#fbf9fa', 'primaryBorderColor': '#6a4cff', 'secondaryColor': '#3f25c9', 'tertiaryColor': '#161415', 'lineColor': '#6a4cff', 'textColor': '#6a4cff', 'edgeLabelBackground': '#161415', 'clusterBkg': 'transparent', 'clusterBorder': '#6a4cff', 'titleColor': '#6a4cff', 'noteBkgColor': '#3f25c9', 'noteTextColor': '#fbf9fa', 'noteBorderColor': '#6a4cff', 'rowOdd': '#161415', 'rowEven': '#0b0a0b', 'relationLabelBackground': '#161415', 'relationLabelColor': '#fbf9fa'}, 'themeCSS': '.labelBkg{background-color:#161415!important}.relationshipLine{stroke-width:1.75px}', 'er': {'nodeSpacing': 70, 'rankSpacing': 80, 'entityPadding': 14, 'diagramPadding': 16}, 'flowchart': {'curve': 'linear'}}}%%
erDiagram
  ADMIN["ADMIN"] {
    UUID id PK
    VARCHAR(100) nome
    VARCHAR(50) login UK
    VARCHAR(255) senha
  }
  COTA_SEMESTRAL["COTA_SEMESTRAL"] {
    BIGINT id PK
    VARCHAR(6) semestre "UK*"
    TIMESTAMP data
    INT valor
    UUID professor_id FK "FK,UK*"
  }
  INSTITUICAO["INSTITUICAO"] {
    UUID id PK
    CHAR(14) cnpj UK
    VARCHAR(100) nome
    VARCHAR(30) tipo
  }
  PROFESSOR["PROFESSOR"] {
    UUID id PK
    CHAR(11) cpf UK
    VARCHAR(100) nome
    VARCHAR(100) email UK
    VARCHAR(100) departamento
    INT saldo
    VARCHAR(50) login UK
    VARCHAR(255) senha
    BOOLEAN regra_permite_repasse
    BOOLEAN regra_exige_aprovacao
    INT regra_valor_maximo
    INT regra_limite_mensal
    BOOLEAN regra_mesmo_curso
    UUID instituicao_id FK
  }
  ALUNO["ALUNO"] {
    UUID id PK
    CHAR(11) cpf UK
    VARCHAR(100) nome
    VARCHAR(100) email UK
    VARCHAR(20) rg
    VARCHAR(255) endereco
    VARCHAR(50) login UK
    VARCHAR(255) senha
    INT curso_id FK
    UUID instituicao_id FK
  }
  CURSO["CURSO"] {
    INT id_curso PK
    VARCHAR(100) nome
  }
  TRANSACAO["TRANSACAO"] {
    UUID id PK
    TIMESTAMP data
    INT valor
    TEXT motivo
    UUID aluno_id FK
    UUID professor_id FK
  }
  CARTEIRA["CARTEIRA"] {
    UUID id PK
    INT saldo
    UUID aluno_id FK "FK,UK*"
    UUID professor_id FK "FK,UK*"
  }
  TRANSFERENCIA["TRANSFERENCIA"] {
    UUID id PK
    TIMESTAMP data
    INT valor
    TEXT motivo
    ENUM status
    TIMESTAMP data_decisao
    UUID destinatario_id FK
    UUID professor_id FK
    UUID remetente_id FK
  }
  EMPRESA["EMPRESA"] {
    UUID id PK
    CHAR(14) cnpj UK
    VARCHAR(100) nome
    VARCHAR(100) email UK
    VARCHAR(50) login UK
    VARCHAR(255) senha
  }
  VANTAGEM["VANTAGEM"] {
    UUID id PK
    VARCHAR(100) nome
    ENUM tipo
    VARCHAR(1000) descricao
    VARCHAR(100) foto
    INT custo
    UUID empresa_id FK
  }
  TROCA["TROCA"] {
    UUID id PK
    TIMESTAMP data
    INT valor
    UUID aluno_id FK
    UUID vantagem_id FK
  }
  CUPOM["CUPOM"] {
    VARCHAR(14) codigo PK
    ENUM status
    TIMESTAMP data_uso
    UUID troca_id FK, UK
  }
  TROCA_DEBITO["TROCA_DEBITO"] {
    UUID id PK
    INT valor
    UUID professor_id FK
    UUID troca_id FK
  }
  CURSO ||--o{ ALUNO : ""
  INSTITUICAO ||--o{ ALUNO : ""
  ALUNO ||--o{ CARTEIRA : ""
  PROFESSOR ||--o{ CARTEIRA : ""
  PROFESSOR ||--o{ COTA_SEMESTRAL : ""
  TROCA ||--|| CUPOM : ""
  INSTITUICAO ||--o{ PROFESSOR : ""
  ALUNO ||--o{ TRANSACAO : ""
  PROFESSOR ||--o{ TRANSACAO : ""
  ALUNO ||--o{ TRANSFERENCIA : ""
  PROFESSOR ||--o{ TRANSFERENCIA : ""
  ALUNO ||--o{ TRANSFERENCIA : ""
  ALUNO ||--o{ TROCA : ""
  VANTAGEM ||--o{ TROCA : ""
  PROFESSOR ||--o{ TROCA_DEBITO : ""
  TROCA ||--o{ TROCA_DEBITO : ""
  EMPRESA ||--o{ VANTAGEM : ""
```

Grupos e notas do original:

- Legenda
- Acadêmico e contas
- Moedas
- Vantagens e trocas
- PK chave primária · FK chave estrangeira · UK valor único · UK* único em conjunto (CARTEIRA: aluno e professor; COTA_SEMESTRAL: professor e semestre). / Linhas: o lado com || é a tabela referenciada; o lado com o< pode ter zero ou muitos; || || é um para um (cada troca gera um cupom). / Valores e custos maiores que zero; saldo da carteira maior ou igual a zero. ENUM: status da transferência e do cupom e tipo da vantagem. / Gerado do esquema que o Hibernate cria a partir das entidades.
