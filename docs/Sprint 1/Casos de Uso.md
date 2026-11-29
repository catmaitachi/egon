# Diagrama de Casos de Uso

Versão: Sprint 1 (Lab03S01). Transcrito do XML embutido em `Casos de Uso.png`. Atores fora da fronteira do sistema (sem nome no original); casos de uso dentro. A seta "generalização" liga o ator específico ao geral.

```mermaid
---
title: uc
---
%%{init: {'theme':'base','themeVariables':{'primaryColor':'#161415','primaryTextColor':'#fbf9fa','primaryBorderColor':'#6a4cff','secondaryColor':'#3f25c9','tertiaryColor':'#161415','lineColor':'#6a4cff','textColor':'#6a4cff','edgeLabelBackground':'#161415','clusterBkg':'transparent','clusterBorder':'#6a4cff','titleColor':'#6a4cff'}}}%%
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
