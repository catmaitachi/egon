# Diagrama de Atividades — Ciclo de vida do resgate (2.3)

Sprint 4 (Lab05S01) · página "2.3 - Ciclo do resgate" de `Diagramas de Atividades.drawio`.

```mermaid
---
title: act Ciclo de vida do resgate
---
%%{init: {'theme': 'base', 'themeVariables': {'primaryColor': '#161415', 'primaryTextColor': '#fbf9fa', 'primaryBorderColor': '#6a4cff', 'secondaryColor': '#3f25c9', 'tertiaryColor': '#161415', 'lineColor': '#6a4cff', 'textColor': '#6a4cff', 'edgeLabelBackground': '#161415', 'clusterBkg': 'transparent', 'clusterBorder': '#6a4cff', 'titleColor': '#6a4cff', 'noteBkgColor': '#3f25c9', 'noteTextColor': '#fbf9fa', 'noteBorderColor': '#6a4cff'}, 'themeCSS': '.flowchart-link{stroke-width:1.75px}.cluster rect{rx:6px;ry:6px}.edgeLabel p{padding:2px 6px}', 'flowchart': {'curve': 'linear', 'nodeSpacing': 60, 'rankSpacing': 70, 'padding': 14, 'diagramPadding': 16}}}%%
flowchart TD
  subgraph L1["Aluno"]
    i((" ")):::ini
    esc["Escolher a vantagem<br/>no catálogo"]
    sol["Solicitar o resgate"]
    semsaldo["Ver o aviso de<br/>saldo insuficiente"]
    fsem(((" "))):::fim
    canc["Pedir o cancelamento"]
    fim(((" "))):::fim
  end
  subgraph L2["Sistema (ResgateService, estados, tarefa agendada)"]
    trava["Travar as carteiras e calcular<br/>o custo (oferta.custo)"]
    d1{" "}
    deb["Debitar as carteiras e gravar Troca<br/>→ SOLICITADO"]
    ger["Gerar o código único e a validade<br/>→ AGUARDANDO UTILIZAÇÃO"]
    mail["Enviar o cupom por e-mail<br/>ao aluno e à empresa"]
    d2{"o que ocorre<br/>primeiro?"}
    est["Estornar os Egos às<br/>carteiras de origem<br/>→ CANCELADO"]
    venc["Tarefa diária encontra<br/>o cupom vencido"]
    m2{" "}
    expira["Estornar os Egos<br/>(se configurado)<br/>→ EXPIRADO"]
    d3{" "}
    d4{" "}
    conf["Registrar dataUso,<br/>aoConfirmarUso<br/>→ CONFIRMADO"]
    fork[" "]:::barra
    m3{" "}
    noti["Notificar aluno e empresa<br/>(CupomNotificado + e-mail)"]
  end
  subgraph L3["Empresa parceira"]
    dig["Digitar o código<br/>do cupom"]
    inval["Ver #quot;cupom não<br/>encontrado ou já<br/>utilizado#quot;"]
    finv(("✕")):::fim
    entr["Entregar a vantagem<br/>ao aluno"]
    fent(("✕")):::fim
  end

  i --> esc --> sol --> trava --> d1
  d1 -->|"[saldo < custo]"| semsaldo --> fsem
  d1 -->|"[saldo ≥ custo]"| deb --> ger --> mail --> d2
  d2 -->|"[aluno cancela]"| canc --> est --> m3
  d2 -->|"[validade venceu]"| venc --> m2
  d2 -->|"[empresa apresenta o código]"| dig --> d3
  d3 -->|"[não é da empresa<br/>ou não está aguardando]"| inval --> finv
  d3 -->|"[ok]"| d4
  d4 -->|"[agora > validade]"| m2
  d4 -->|"[agora ≤ validade]"| conf --> fork
  m2 --> expira --> m3
  fork --> entr --> fent
  fork --> m3
  m3 --> noti --> fim
  classDef ini fill:#6a4cff,stroke:#6a4cff,color:#6a4cff
  classDef fim fill:#161415,stroke:#6a4cff,stroke-width:3px,color:#fbf9fa
  classDef barra fill:#6a4cff,stroke:#6a4cff,color:#6a4cff
  classDef no fill:#161415,stroke:#6a4cff
```
