# 10 - Aprovar repasse

Sprint 3 · página "Aprovar repasse" de `Diagramas de Sequencia.drawio`.

```mermaid
---
title: sd Aprovar repasse
---
%%{init: {'theme': 'base', 'themeVariables': {'primaryColor': '#161415', 'primaryTextColor': '#fbf9fa', 'primaryBorderColor': '#6a4cff', 'secondaryColor': '#3f25c9', 'tertiaryColor': '#161415', 'lineColor': '#6a4cff', 'textColor': '#6a4cff', 'edgeLabelBackground': '#161415', 'clusterBkg': 'transparent', 'clusterBorder': '#6a4cff', 'titleColor': '#6a4cff', 'noteBkgColor': '#3f25c9', 'noteTextColor': '#fbf9fa', 'noteBorderColor': '#6a4cff', 'actorBkg': '#161415', 'actorBorder': '#6a4cff', 'actorTextColor': '#fbf9fa', 'actorLineColor': '#6a4cff', 'signalColor': '#6a4cff', 'signalTextColor': '#6a4cff', 'labelBoxBkgColor': '#161415', 'labelBoxBorderColor': '#6a4cff', 'labelTextColor': '#fbf9fa', 'loopTextColor': '#6a4cff', 'activationBkgColor': '#3f25c9', 'activationBorderColor': '#6a4cff', 'sequenceNumberColor': '#fbf9fa'}, 'themeCSS': 'text.actor-man,text.actor-man tspan{fill:#6a4cff!important}.messageLine0,.messageLine1{stroke-width:1.75px}', 'sequence': {'mirrorActors': false, 'actorMargin': 24, 'width': 130, 'boxMargin': 8, 'messageMargin': 34, 'noteMargin': 10, 'wrap': true, 'diagramMarginX': 16, 'diagramMarginY': 12, 'messageFontSize': 14, 'actorFontSize': 14}}}%%
sequenceDiagram
  actor P0 as Professor
  participant P1 as :Pedidos
  participant P2 as :TransferenciaController
  participant P3 as :TransferenciaService
  participant P4 as :TransferenciaRepository
  participant P5 as :ProfessorRepository
  participant P6 as transferencia:Transferencia
  participant P7 as :CarteiraRepository
  participant P8 as carteira:Carteira
  participant P9 as :ApplicationEventPublisher
  P0->>P1: 1: aprovar(pedido)
  activate P1
  P1->>P2: 1.1: aprovar(id, quem)
  activate P2
  P2->>P3: 1.1.1: decidir(id, APROVADA, quem)
  activate P3
  P3->>P4: 1.1.1.1: findProfessorIdById(id)
  activate P4
  P4-->>P3: idProfessor
  deactivate P4
  P3->>P5: 1.1.1.2: findBloqueadoById(idProfessor)
  activate P5
  P5-->>P3: professor
  deactivate P5
  P3->>P4: 1.1.1.3: findBloqueadaById(id)
  activate P4
  P4-->>P3: transferencia
  deactivate P4
  P3->>P6: 1.1.1.4 [professor de origem e PENDENTE]: decidir(APROVADA, agora)
  activate P6
  deactivate P6
  P3->>P3: 1.1.1.5: creditar(destinatario, professor, valor)
  activate P3
  P3->>P7: 1.1.1.5.1: findBloqueadaByAlunoIdAndProfessorId(destinatario, professor)
  activate P7
  P7-->>P3: carteira
  deactivate P7
  P3->>P8: 1.1.1.5.2: creditar(valor)
  activate P8
  deactivate P8
  deactivate P3
  P3->>P3: 1.1.1.6: avisar("APROVADA", transferencia, avisos)
  activate P3
  P3->>P9: 1.1.1.6.1: publishEvent(TransferenciaNotificada)
  activate P9
  deactivate P9
  deactivate P3
  P3-->>P2: TransferenciaResponse
  deactivate P3
  P2-->>P1: 200: TransferenciaResponse
  deactivate P2
  P1-->>P0: repasse aprovado
  deactivate P1
```
