# 08 - Visualizar transacoes

Sprint 3 · página "Visualizar transações" de `Diagramas de Sequencia.drawio`.

```mermaid
---
title: sd Visualizar transações
---
%%{init: {'theme': 'base', 'themeVariables': {'primaryColor': '#161415', 'primaryTextColor': '#fbf9fa', 'primaryBorderColor': '#6a4cff', 'secondaryColor': '#3f25c9', 'tertiaryColor': '#161415', 'lineColor': '#6a4cff', 'textColor': '#6a4cff', 'edgeLabelBackground': '#161415', 'clusterBkg': 'transparent', 'clusterBorder': '#6a4cff', 'titleColor': '#6a4cff', 'noteBkgColor': '#3f25c9', 'noteTextColor': '#fbf9fa', 'noteBorderColor': '#6a4cff', 'actorBkg': '#161415', 'actorBorder': '#6a4cff', 'actorTextColor': '#fbf9fa', 'actorLineColor': '#6a4cff', 'signalColor': '#6a4cff', 'signalTextColor': '#6a4cff', 'labelBoxBkgColor': '#161415', 'labelBoxBorderColor': '#6a4cff', 'labelTextColor': '#fbf9fa', 'loopTextColor': '#6a4cff', 'activationBkgColor': '#3f25c9', 'activationBorderColor': '#6a4cff', 'sequenceNumberColor': '#fbf9fa'}, 'themeCSS': 'text.actor-man,text.actor-man tspan{fill:#6a4cff!important}.messageLine0,.messageLine1{stroke-width:1.75px}', 'sequence': {'mirrorActors': false, 'actorMargin': 24, 'width': 130, 'boxMargin': 8, 'messageMargin': 34, 'noteMargin': 10, 'wrap': true, 'diagramMarginX': 16, 'diagramMarginY': 12, 'messageFontSize': 14, 'actorFontSize': 14}}}%%
sequenceDiagram
  actor P0 as Pessoa
  participant P1 as :PainelAluno
  participant P2 as :PainelProfessor
  participant P3 as :AlunoController
  participant P4 as :ProfessorController
  participant P5 as :AlunoService
  participant P6 as :ProfessorService
  participant P7 as :TransacaoRepository
  participant P8 as :TransferenciaRepository
  participant P9 as :CupomRepository
  participant P10 as :CotaSemestralRepository
  P0->>P1: 1 [aluno]: verExtrato()
  activate P1
  P1->>P3: 1.1: extrato(id)
  activate P3
  P3->>P5: 1.1.1: extrato(id)
  activate P5
  P5->>P7: 1.1.1.1: findByAlunoIdOrderByDataDesc(id)
  activate P7
  P7-->>P5: moedas recebidas
  deactivate P7
  P5->>P8: 1.1.1.2: findByRemetenteIdOrDestinatarioIdOrderByDataDesc(id, id)
  activate P8
  P8-->>P5: repasses
  deactivate P8
  P5->>P9: 1.1.1.3: findByTrocaAlunoIdOrderByTrocaDataDesc(id)
  activate P9
  P9-->>P5: resgates (com cupom)
  deactivate P9
  P5-->>P3: ExtratoResponse(…, movimentos por data)
  deactivate P5
  P3-->>P1: 200: extrato
  deactivate P3
  P1-->>P0: entradas e saídas, mais recentes primeiro
  deactivate P1
  P0->>P2: 2 [professor]: verExtrato()
  activate P2
  P2->>P4: 2.1: extrato(id)
  activate P4
  P4->>P6: 2.1.1: extrato(id)
  activate P6
  P6->>P7: 2.1.1.1: findByProfessorIdOrderByDataDesc(id)
  activate P7
  P7-->>P6: envios
  deactivate P7
  P6->>P10: 2.1.1.2: findByProfessorIdOrderByDataDesc(id)
  activate P10
  P10-->>P6: cotas semestrais
  deactivate P10
  P6-->>P4: ExtratoResponse(…, movimentos por data)
  deactivate P6
  P4-->>P2: 200: extrato
  deactivate P4
  P2-->>P0: envios e cotas, mais recentes primeiro
  deactivate P2
```
