# 05 - Cadastrar vantagens

Sprint 3 · página "Cadastrar vantagens" de `Diagramas de Sequencia.drawio`.

```mermaid
---
title: sd Cadastrar vantagens
---
%%{init: {'theme': 'base', 'themeVariables': {'primaryColor': '#161415', 'primaryTextColor': '#fbf9fa', 'primaryBorderColor': '#6a4cff', 'secondaryColor': '#3f25c9', 'tertiaryColor': '#161415', 'lineColor': '#6a4cff', 'textColor': '#6a4cff', 'edgeLabelBackground': '#161415', 'clusterBkg': 'transparent', 'clusterBorder': '#6a4cff', 'titleColor': '#6a4cff', 'noteBkgColor': '#3f25c9', 'noteTextColor': '#fbf9fa', 'noteBorderColor': '#6a4cff', 'actorBkg': '#161415', 'actorBorder': '#6a4cff', 'actorTextColor': '#fbf9fa', 'actorLineColor': '#6a4cff', 'signalColor': '#6a4cff', 'signalTextColor': '#6a4cff', 'labelBoxBkgColor': '#161415', 'labelBoxBorderColor': '#6a4cff', 'labelTextColor': '#fbf9fa', 'loopTextColor': '#6a4cff', 'activationBkgColor': '#3f25c9', 'activationBorderColor': '#6a4cff', 'sequenceNumberColor': '#fbf9fa'}, 'themeCSS': 'text.actor-man,text.actor-man tspan{fill:#6a4cff!important}.messageLine0,.messageLine1{stroke-width:1.75px}', 'sequence': {'mirrorActors': false, 'actorMargin': 24, 'width': 130, 'boxMargin': 8, 'messageMargin': 34, 'noteMargin': 10, 'wrap': true, 'diagramMarginX': 16, 'diagramMarginY': 12, 'messageFontSize': 14, 'actorFontSize': 14}}}%%
sequenceDiagram
  actor P0 as Empresa
  participant P1 as :PainelEmpresa
  participant P2 as :VantagemController
  participant P3 as :VantagemService
  participant P4 as :EmpresaRepository
  participant P5 as nova:Vantagem
  participant P6 as :FotoArmazem
  participant P7 as :VantagemRepository
  P0->>P1: 1: publicarVantagem(nome, descrição, custo, tipo, foto)
  activate P1
  P1->>P2: 1.1: cadastrar(id, VantagemRequest, foto)
  activate P2
  P2->>P3: 1.1.1: cadastrar(empresa, requisicao, foto)
  activate P3
  P3->>P4: 1.1.1.1: findById(empresa)
  activate P4
  P4-->>P3: empresa
  deactivate P4
  P3-->>P5: 1.1.1.2: «create» Vantagem()
  P3->>P3: 1.1.1.3: preencher(vantagem, requisicao)
  activate P3
  deactivate P3
  P3->>P6: 1.1.1.4: gravar(foto)
  activate P6
  P6->>P6: 1.1.1.4.1: extensao(bytes)
  activate P6
  deactivate P6
  P6-->>P3: nome do arquivo
  deactivate P6
  P3->>P7: 1.1.1.5: save(vantagem)
  activate P7
  P7-->>P3: vantagem
  deactivate P7
  P3-->>P2: VantagemResponse
  deactivate P3
  P2-->>P1: 201: VantagemResponse
  deactivate P2
  P1-->>P0: vantagem publicada no catálogo
  deactivate P1
```
