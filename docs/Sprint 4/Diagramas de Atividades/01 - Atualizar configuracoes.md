# Diagrama de Atividades — Atualizar configurações (2.1)

Sprint 4 (Lab05S01) · página "2.1 - Atualizar configurações" de `Diagramas de Atividades.drawio`.

```mermaid
---
title: act Atualizar configurações
---
%%{init: {'theme': 'base', 'themeVariables': {'primaryColor': '#161415', 'primaryTextColor': '#fbf9fa', 'primaryBorderColor': '#6a4cff', 'secondaryColor': '#3f25c9', 'tertiaryColor': '#161415', 'lineColor': '#6a4cff', 'textColor': '#6a4cff', 'edgeLabelBackground': '#161415', 'clusterBkg': 'transparent', 'clusterBorder': '#6a4cff', 'titleColor': '#6a4cff', 'noteBkgColor': '#3f25c9', 'noteTextColor': '#fbf9fa', 'noteBorderColor': '#6a4cff'}, 'themeCSS': '.flowchart-link{stroke-width:1.75px}.cluster rect{rx:6px;ry:6px}.edgeLabel p{padding:2px 6px}', 'flowchart': {'curve': 'linear', 'nodeSpacing': 60, 'rankSpacing': 70, 'padding': 14, 'diagramPadding': 16}}}%%
flowchart TD
  subgraph L1["Admin"]
    i((" ")):::ini
    abrir["Abrir a tela de<br/>configurações"]
    m1{" "}
    edit["Editar os valores<br/>e salvar"]
  end
  subgraph L2["Front-end (painel do admin)"]
    get["Pedir os valores vigentes<br/>(GET /configuracoes)"]
    form["Exibir o formulário<br/>com os valores"]
    put["Enviar os valores<br/>(PUT /configuracoes)"]
    e403["Exibir #quot;sem permissão#quot;<br/>(403)"]
    f403(((" "))):::fim
    e400["Mostrar os erros<br/>nos campos (400)"]
    e500["Exibir erro e manter<br/>os valores atuais"]
    f500(((" "))):::fim
    ok["Exibir #quot;configurações<br/>salvas#quot;"]
    fok(((" "))):::fim
  end
  subgraph L3["ConfiguracaoController"]
    perf["Verificar o perfil<br/>da sessão"]
    d1{" "}
  end
  subgraph L4["ConfiguracaoSistema (singleton)"]
    dev["Devolver os valores<br/>em memória"]
    valid["Validar tipos e faixas"]
    d2{" "}
    grav["Gravar ParametrosSistema<br/>(transação)"]
    d3{" "}
    troca["Trocar a referência<br/>em memória (volatile)"]
    fork[" "]:::barra
  end
  subgraph L5["Módulos clientes"]
    uso["Próximas operações leem<br/>os novos valores (cota,<br/>validade, limites)"]
    fuso(((" "))):::fim
  end

  i --> abrir --> get --> dev --> form --> m1 --> edit --> put --> perf --> d1
  d1 -->|"[perfil ≠ ADMIN]"| e403 --> f403
  d1 -->|"[perfil = ADMIN]"| valid --> d2
  d2 -->|"[inválidos]"| e400 --> m1
  d2 -->|"[válidos]"| grav --> d3
  d3 -->|"[falha] / rollback"| e500 --> f500
  d3 -->|"[commit]"| troca --> fork
  fork --> ok --> fok
  fork --> uso --> fuso
  classDef ini fill:#6a4cff,stroke:#6a4cff,color:#6a4cff
  classDef fim fill:#161415,stroke:#6a4cff,stroke-width:3px,color:#fbf9fa
  classDef barra fill:#6a4cff,stroke:#6a4cff,color:#6a4cff
  classDef no fill:#161415,stroke:#6a4cff
```
