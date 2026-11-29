# Diagrama de Casos de Uso

Sprint 3 · transcrito de `Casos de Uso.png`.

```mermaid
---
title: uc
---
%%{init: {'theme': 'base', 'themeVariables': {'primaryColor': '#161415', 'primaryTextColor': '#fbf9fa', 'primaryBorderColor': '#6a4cff', 'secondaryColor': '#3f25c9', 'tertiaryColor': '#161415', 'lineColor': '#6a4cff', 'textColor': '#6a4cff', 'edgeLabelBackground': '#161415', 'clusterBkg': 'transparent', 'clusterBorder': '#6a4cff', 'titleColor': '#6a4cff', 'noteBkgColor': '#3f25c9', 'noteTextColor': '#fbf9fa', 'noteBorderColor': '#6a4cff'}, 'themeCSS': '.flowchart-link{stroke-width:1.75px}.cluster rect{rx:6px;ry:6px}.edgeLabel p{padding:2px 6px}', 'flowchart': {'curve': 'linear', 'nodeSpacing': 60, 'rankSpacing': 70, 'padding': 14, 'diagramPadding': 16}}}%%
flowchart LR
  Pessoa["«actor»<br/>Pessoa"]
  Usuario["«actor»<br/>Usuário"]
  Aluno["«actor»<br/>Aluno"]
  Professor["«actor»<br/>Professor"]
  Empresa["«actor»<br/>Empresa"]
  Admin["«actor»<br/>Admin"]

  subgraph S["Sistema Egon"]
    uc1(["Visualizar transações"])
    uc2(["Visualizar saldo"])
    uc3(["Realizar cadastro"])
    uc4(["Trocar moedas"])
    uc5(["Repassar moedas"])
    uc6(["Realizar cadastro de empresa"])
    uc7(["Cadastrar vantagens"])
    uc8(["Conferir cupom"])
    uc9(["Distribuir moedas"])
    uc10(["Aprovar repasse"])
    uc11(["Definir regras de repasse"])
    uc12(["Manter cadastros"])
    uc13(["Acompanhar moedas"])
    uc14(["Realizar login"])
  end

  Aluno -->|"generalização"| Pessoa
  Professor -->|"generalização"| Pessoa
  Aluno -->|"generalização"| Usuario
  Empresa -->|"generalização"| Usuario
  Admin -->|"generalização"| Usuario
  Professor -->|"generalização"| Usuario

  Pessoa --- uc1
  Pessoa --- uc2
  Aluno --- uc3
  Aluno --- uc4
  Aluno --- uc5
  Empresa --- uc6
  Empresa --- uc7
  Empresa --- uc8
  Professor --- uc9
  Professor --- uc10
  Professor --- uc11
  Admin --- uc12
  Admin --- uc13
  Usuario --- uc14
```
