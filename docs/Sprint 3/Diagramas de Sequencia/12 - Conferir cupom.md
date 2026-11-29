# 12 - Conferir cupom

Sprint 3 · página "Conferir cupom" de `Diagramas de Sequencia.drawio`.

```mermaid
---
title: sd Conferir cupom
---
%%{init: {'theme': 'base', 'themeVariables': {'primaryColor': '#161415', 'primaryTextColor': '#fbf9fa', 'primaryBorderColor': '#6a4cff', 'secondaryColor': '#3f25c9', 'tertiaryColor': '#161415', 'lineColor': '#6a4cff', 'textColor': '#6a4cff', 'edgeLabelBackground': '#161415', 'clusterBkg': 'transparent', 'clusterBorder': '#6a4cff', 'titleColor': '#6a4cff', 'noteBkgColor': '#3f25c9', 'noteTextColor': '#fbf9fa', 'noteBorderColor': '#6a4cff', 'actorBkg': '#161415', 'actorBorder': '#6a4cff', 'actorTextColor': '#fbf9fa', 'actorLineColor': '#6a4cff', 'signalColor': '#6a4cff', 'signalTextColor': '#6a4cff', 'labelBoxBkgColor': '#161415', 'labelBoxBorderColor': '#6a4cff', 'labelTextColor': '#fbf9fa', 'loopTextColor': '#6a4cff', 'activationBkgColor': '#3f25c9', 'activationBorderColor': '#6a4cff', 'sequenceNumberColor': '#fbf9fa'}, 'themeCSS': 'text.actor-man,text.actor-man tspan{fill:#6a4cff!important}.messageLine0,.messageLine1{stroke-width:1.75px}', 'sequence': {'mirrorActors': false, 'actorMargin': 24, 'width': 130, 'boxMargin': 8, 'messageMargin': 34, 'noteMargin': 10, 'wrap': true, 'diagramMarginX': 16, 'diagramMarginY': 12, 'messageFontSize': 14, 'actorFontSize': 14}}}%%
sequenceDiagram
  actor P0 as Empresa
  participant P1 as :ConferirCupom
  participant P2 as :ResgateController
  participant P3 as :ResgateService
  participant P4 as :CupomRepository
  participant P5 as cupom:Cupom
  participant P6 as :ApplicationEventPublisher
  P0->>P1: 1: conferir(codigo)
  activate P1
  P1->>P2: 1.1: buscar(id, codigo)
  activate P2
  P2->>P3: 1.1.1: buscar(empresa, digitado)
  activate P3
  P3->>P3: 1.1.1.1: codigo(digitado)
  activate P3
  deactivate P3
  P3->>P4: 1.1.1.2: findWithTrocaByCodigo(codigo)
  activate P4
  P4-->>P3: cupom da empresa
  deactivate P4
  P3-->>P2: CupomResponse
  deactivate P3
  P2-->>P1: 200: vantagem, aluno e status
  deactivate P2
  P1-->>P0: cupom pronto para usar
  deactivate P1
  P0->>P1: 2: confirmarTroca()
  activate P1
  P1->>P2: 2.1: confirmar(id, codigo)
  activate P2
  P2->>P3: 2.1.1: confirmar(empresa, digitado)
  activate P3
  P3->>P4: 2.1.1.1: findBloqueadoByCodigo(codigo)
  activate P4
  P4-->>P3: cupom
  deactivate P4
  P3->>P5: 2.1.1.2 [status EMITIDO]: usar(agora)
  activate P5
  deactivate P5
  P3->>P6: 2.1.1.3: publishEvent(CupomNotificado)
  activate P6
  deactivate P6
  P3-->>P2: CupomResponse
  deactivate P3
  P2-->>P1: 200: cupom USADO
  deactivate P2
  P1-->>P0: troca confirmada
  deactivate P1
```
