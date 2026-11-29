# Diagrama de Estados — OfertaVantagem (2.5)

Sprint 4 (Lab05S01) · página "2.5 - OfertaVantagem" de `Diagramas de Estados.drawio`.

```mermaid
---
title: stm OfertaVantagem
---
%%{init: {'theme': 'base', 'themeVariables': {'primaryColor': '#161415', 'primaryTextColor': '#fbf9fa', 'primaryBorderColor': '#6a4cff', 'secondaryColor': '#3f25c9', 'tertiaryColor': '#161415', 'lineColor': '#6a4cff', 'textColor': '#6a4cff', 'edgeLabelBackground': '#161415', 'clusterBkg': 'transparent', 'clusterBorder': '#6a4cff', 'titleColor': '#6a4cff', 'noteBkgColor': '#3f25c9', 'noteTextColor': '#fbf9fa', 'noteBorderColor': '#6a4cff', 'stateLabelColor': '#fbf9fa', 'transitionLabelColor': '#6a4cff', 'stateBkg': '#161415', 'compositeBackground': 'transparent', 'compositeTitleBackground': '#161415', 'altBackground': '#161415', 'specialStateColor': '#6a4cff', 'innerEndBackground': '#6a4cff'}, 'themeCSS': '.transition{stroke-width:1.75px}.edgeLabel p{padding:2px 6px}', 'state': {'nodeSpacing': 60, 'rankSpacing': 70, 'padding': 14}, 'flowchart': {'curve': 'linear'}}}%%
stateDiagram-v2
  state "Simples" as Simples
  Simples : oferta = VantagemBase
  Simples : custo = custo cadastrado
  Simples : adicionarBenefício [excede o limite] / recusa
  state "Composta" as Composta {
    state "Preço normal" as Normal
    state "Bônus ativo" as Bonus
    Bonus : custo reduzido
    [*] --> Normal
    Normal --> Bonus : when(hoje é data comemorativa)<br/>[tem BonusDataComemorativa]
    Bonus --> Normal : when(a data passou)
  }
  note right of Composta
    oferta = Decorator(…(VantagemBase))
    adicionarBenefício [dentro do limite] / envolve a cadeia
    removerBenefício [restam outros] / remonta a cadeia
    adicionarBenefício [excede o limite] / recusa
  end note

  [*] --> Simples : cadastrar(vantagem)<br/>[dados e foto válidos]
  Simples --> Composta : adicionarBenefício(tipo, parâmetros)<br/>[dentro do limite]<br/>/ envolve a oferta num decorator
  Composta --> Simples : removerBenefício<br/>[era o último]<br/>/ volta à VantagemBase
  Simples --> [*] : excluir()
  Composta --> [*] : excluir()
```
