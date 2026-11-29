# 14 - Acompanhar moedas

Sprint 3 · página "Acompanhar moedas" de `Diagramas de Sequencia.drawio`.

```mermaid
---
title: sd Acompanhar moedas
---
%%{init: {'theme': 'base', 'themeVariables': {'primaryColor': '#161415', 'primaryTextColor': '#fbf9fa', 'primaryBorderColor': '#6a4cff', 'secondaryColor': '#3f25c9', 'tertiaryColor': '#161415', 'lineColor': '#6a4cff', 'textColor': '#6a4cff', 'edgeLabelBackground': '#161415', 'clusterBkg': 'transparent', 'clusterBorder': '#6a4cff', 'titleColor': '#6a4cff', 'noteBkgColor': '#3f25c9', 'noteTextColor': '#fbf9fa', 'noteBorderColor': '#6a4cff', 'actorBkg': '#161415', 'actorBorder': '#6a4cff', 'actorTextColor': '#fbf9fa', 'actorLineColor': '#6a4cff', 'signalColor': '#6a4cff', 'signalTextColor': '#6a4cff', 'labelBoxBkgColor': '#161415', 'labelBoxBorderColor': '#6a4cff', 'labelTextColor': '#fbf9fa', 'loopTextColor': '#6a4cff', 'activationBkgColor': '#3f25c9', 'activationBorderColor': '#6a4cff', 'sequenceNumberColor': '#fbf9fa'}, 'themeCSS': 'text.actor-man,text.actor-man tspan{fill:#6a4cff!important}.messageLine0,.messageLine1{stroke-width:1.75px}', 'sequence': {'mirrorActors': false, 'actorMargin': 24, 'width': 130, 'boxMargin': 8, 'messageMargin': 34, 'noteMargin': 10, 'wrap': true, 'diagramMarginX': 16, 'diagramMarginY': 12, 'messageFontSize': 14, 'actorFontSize': 14}}}%%
sequenceDiagram
  actor P0 as Admin
  participant P1 as :PainelAdmin
  participant P2 as :ResumoController
  participant P3 as :ResumoService
  participant P4 as :CotaSemestralRepository
  participant P5 as :ProfessorRepository
  participant P6 as :CarteiraRepository
  participant P7 as :TransferenciaRepository
  participant P8 as :TrocaRepository
  participant P9 as :TransacaoRepository
  participant P10 as :InstituicaoRepository
  P0->>P1: 1: abrirPainel()
  activate P1
  P1->>P2: 1.1: resumo()
  activate P2
  P2->>P3: 1.1.1: resumo()
  activate P3
  P3->>P4: 1.1.1.1: somaEmitida()
  activate P4
  P4-->>P3: emitidos
  deactivate P4
  P3->>P5: 1.1.1.2: somaSaldos()
  activate P5
  P5-->>P3: com professores
  deactivate P5
  P3->>P6: 1.1.1.3: somaTotal()
  activate P6
  P6-->>P3: com alunos
  deactivate P6
  P3->>P7: 1.1.1.4: somaPendente()
  activate P7
  P7-->>P3: reservados
  deactivate P7
  P3->>P8: 1.1.1.5: somaResgatada()
  activate P8
  P8-->>P3: resgatados
  deactivate P8
  P3->>P3: 1.1.1.6: enviosPorMes()
  activate P3
  P3->>P9: 1.1.1.6.1: findByDataGreaterThanEqual(inicio)
  activate P9
  P9-->>P3: envios dos 6 meses
  deactivate P9
  deactivate P3
  P3->>P3: 1.1.1.7: porInstituicao()
  activate P3
  P3->>P9: 1.1.1.7.1: enviadoPorInstituicao()
  activate P9
  P9-->>P3: Egos enviados
  deactivate P9
  P3->>P10: 1.1.1.7.2: findAllByOrderByNomeAsc()
  activate P10
  P10-->>P3: instituicoes
  deactivate P10
  deactivate P3
  P3-->>P2: ResumoResponse(egos, envios, por instituição, contagens)
  deactivate P3
  P2-->>P1: 200: resumo
  deactivate P2
  P1-->>P0: onde estão os Egos
  deactivate P1
```
