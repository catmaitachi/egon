# 11 - Definir regras de repasse

Sprint 3 · página "Definir regras de repasse" de `Diagramas de Sequencia.drawio`.

```mermaid
---
title: sd Definir regras de repasse
---
%%{init: {'theme': 'base', 'themeVariables': {'primaryColor': '#161415', 'primaryTextColor': '#fbf9fa', 'primaryBorderColor': '#6a4cff', 'secondaryColor': '#3f25c9', 'tertiaryColor': '#161415', 'lineColor': '#6a4cff', 'textColor': '#6a4cff', 'edgeLabelBackground': '#161415', 'clusterBkg': 'transparent', 'clusterBorder': '#6a4cff', 'titleColor': '#6a4cff', 'noteBkgColor': '#3f25c9', 'noteTextColor': '#fbf9fa', 'noteBorderColor': '#6a4cff', 'actorBkg': '#161415', 'actorBorder': '#6a4cff', 'actorTextColor': '#fbf9fa', 'actorLineColor': '#6a4cff', 'signalColor': '#6a4cff', 'signalTextColor': '#6a4cff', 'labelBoxBkgColor': '#161415', 'labelBoxBorderColor': '#6a4cff', 'labelTextColor': '#fbf9fa', 'loopTextColor': '#6a4cff', 'activationBkgColor': '#3f25c9', 'activationBorderColor': '#6a4cff', 'sequenceNumberColor': '#fbf9fa'}, 'themeCSS': 'text.actor-man,text.actor-man tspan{fill:#6a4cff!important}.messageLine0,.messageLine1{stroke-width:1.75px}', 'sequence': {'mirrorActors': false, 'actorMargin': 24, 'width': 130, 'boxMargin': 8, 'messageMargin': 34, 'noteMargin': 10, 'wrap': true, 'diagramMarginX': 16, 'diagramMarginY': 12, 'messageFontSize': 14, 'actorFontSize': 14}}}%%
sequenceDiagram
  actor P0 as Professor
  participant P1 as :PainelProfessor
  participant P2 as :ProfessorController
  participant P3 as :TransferenciaService
  participant P4 as :ProfessorRepository
  participant P5 as professor:Professor
  participant P6 as regras:RegrasMoeda
  P0->>P1: 1: salvarRegras(permite, exigeAprovacao, máximo, limite mensal, mesmo curso)
  activate P1
  P1->>P2: 1.1: definirRegras(id, RegrasRequest)
  activate P2
  P2->>P3: 1.1.1: definirRegras(idProfessor, requisicao)
  activate P3
  P3->>P4: 1.1.1.1: findBloqueadoById(idProfessor)
  activate P4
  P4-->>P3: professor
  deactivate P4
  P3->>P5: 1.1.1.2: getRegras()
  activate P5
  P5-->>P3: regras
  deactivate P5
  P3->>P6: 1.1.1.3: setPermiteRepasse(permiteRepasse)
  activate P6
  deactivate P6
  P3->>P6: 1.1.1.4: setExigeAprovacao(exigeAprovacao)
  activate P6
  deactivate P6
  P3->>P6: 1.1.1.5: setValorMaximo(valorMaximo)
  activate P6
  deactivate P6
  P3->>P6: 1.1.1.6: setLimiteMensal(limiteMensal)
  activate P6
  deactivate P6
  P3->>P6: 1.1.1.7: setMesmoCurso(mesmoCurso)
  activate P6
  deactivate P6
  P3-->>P2: RegrasResponse
  deactivate P3
  P2-->>P1: 200: RegrasResponse
  deactivate P2
  P1-->>P0: regras salvas
  deactivate P1
```
