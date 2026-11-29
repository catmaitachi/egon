# Modelo Entidade-Relacionamento

Sprint 3 · transcrito de `Mer.drawio.png`. `_` = atributo sem tipo; (N:1) = cardinalidade.

```mermaid
%%{init: {'theme': 'base', 'themeVariables': {'primaryColor': '#161415', 'primaryTextColor': '#fbf9fa', 'primaryBorderColor': '#6a4cff', 'secondaryColor': '#3f25c9', 'tertiaryColor': '#161415', 'lineColor': '#6a4cff', 'textColor': '#6a4cff', 'edgeLabelBackground': '#161415', 'clusterBkg': 'transparent', 'clusterBorder': '#6a4cff', 'titleColor': '#6a4cff', 'noteBkgColor': '#3f25c9', 'noteTextColor': '#fbf9fa', 'noteBorderColor': '#6a4cff', 'rowOdd': '#161415', 'rowEven': '#0b0a0b', 'relationLabelBackground': '#161415', 'relationLabelColor': '#fbf9fa'}, 'themeCSS': '.labelBkg{background-color:#161415!important}.relationshipLine{stroke-width:1.75px}', 'er': {'nodeSpacing': 70, 'rankSpacing': 80, 'entityPadding': 14, 'diagramPadding': 16}, 'flowchart': {'curve': 'linear'}}}%%
erDiagram
  INSTITUICAO["Instituição"] {
    _ id PK
    _ cnpj
    _ nome
    _ tipo
  }
  CURSO["Curso"] {
    _ id PK
    _ nome
  }
  PROFESSOR["Professor"] {
    _ id PK
    _ cpf
    _ nome
    _ email
    _ departamento
    _ saldo
    _ login
    _ senha
    _ regras
    _ permiteRepasse "parte de regras"
    _ exigeAprovacao "parte de regras"
    _ valorMaximo "parte de regras"
    _ limiteMensal "parte de regras"
    _ mesmoCurso "parte de regras"
  }
  ALUNO["Aluno"] {
    _ id PK
    _ cpf
    _ nome
    _ email
    _ rg
    _ endereco
    _ login
    _ senha
  }
  TRANSACAO["Transação"] {
    _ id PK
    _ data
    _ valor
    _ motivo
  }
  CARTEIRA["Carteira"] {
    _ id PK
    _ saldo
  }
  TRANSFERENCIA["Transferência"] {
    _ id PK
    _ data
    _ valor
    _ motivo
    _ status
    _ dataDecisao
  }
  COTA_SEMESTRAL["Cota Semestral"] {
    _ id PK
    _ semestre
    _ valor
    _ data
  }
  ADMIN["Admin"] {
    _ id PK
    _ nome
    _ login
    _ senha
  }
  EMPRESA["Empresa"] {
    _ id PK
    _ cnpj
    _ nome
    _ email
    _ login
    _ senha
  }
  VANTAGEM["Vantagem"] {
    _ id PK
    _ nome
    _ tipo
    _ descricao
    _ foto
    _ custo
  }
  TROCA["Troca"] {
    _ id PK
    _ data
    _ valor
  }
  CUPOM["Cupom"] {
    _ codigo PK
    _ status
    _ dataUso
  }
  TROCA_DEBITO["Troca Débito"] {
    _ id PK
    _ valor
  }
  PROFESSOR }o--|| INSTITUICAO : "Trabalha em (N:1)"
  ALUNO }o--|| INSTITUICAO : "Estuda em (N:1)"
  ALUNO }o--|| CURSO : "Cursa (N:1)"
  PROFESSOR ||--o{ COTA_SEMESTRAL : "Recebe (1:N)"
  PROFESSOR ||--o{ TRANSACAO : "Envia (1:N)"
  ALUNO ||--o{ TRANSACAO : "Recebe (1:N)"
  PROFESSOR ||--o{ CARTEIRA : "Origem de (1:N)"
  ALUNO ||--o{ CARTEIRA : "Tem (1:N)"
  PROFESSOR ||--o{ TRANSFERENCIA : "Aprova (1:N)"
  ALUNO ||--o{ TRANSFERENCIA : "Repassa (1:N)"
  ALUNO ||--o{ TRANSFERENCIA : "Recebe repasse (1:N)"
  EMPRESA ||--o{ VANTAGEM : "Oferece (1:N)"
  ALUNO ||--o{ TROCA : "Faz (1:N)"
  VANTAGEM ||--o{ TROCA : "Resgatada em (1:N)"
  TROCA ||--|| CUPOM : "Gera (1:1)"
  TROCA ||--o{ TROCA_DEBITO : "Debita (1:N)"
  PROFESSOR ||--o{ TROCA_DEBITO : "Origem dos Egos (1:N)"
```
