# Diagrama de Casos de Uso

Sprint 1 · transcrito de `Casos de Uso.png`.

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

  subgraph S[" "]
    uc1(["Visualizar transações"])
    uc2(["Visualizar saldo"])
    uc3(["Realizar cadastro"])
    uc4(["Trocar moedas"])
    uc5(["Distribuir moedas"])
    uc6(["Realizar cadastro de empresa"])
    uc7(["Cadastrar vantagens"])
    uc8(["Realizar login"])
  end

  Aluno -->|"generalização"| Pessoa
  Professor -->|"generalização"| Pessoa
  Aluno -->|"generalização"| Usuario
  Empresa -->|"generalização"| Usuario
  Professor -->|"generalização"| Usuario

  Pessoa --- uc1
  Pessoa --- uc2
  Aluno --- uc3
  Aluno --- uc4
  Professor --- uc5
  Empresa --- uc6
  Empresa --- uc7
  Usuario --- uc8
```
