# Diagrama de Estados — OfertaVantagem (2.5)

Versão: Sprint 4 (Lab05S01). Transcrito de `Diagramas de Estados.drawio`, página "2.5 - OfertaVantagem".

```mermaid
---
title: stm OfertaVantagem
---
%%{init: {'theme':'base','themeVariables':{'primaryColor':'#161415','primaryTextColor':'#fbf9fa','primaryBorderColor':'#6a4cff','secondaryColor':'#3f25c9','tertiaryColor':'#161415','lineColor':'#6a4cff','textColor':'#6a4cff','stateLabelColor':'#fbf9fa','transitionLabelColor':'#6a4cff','stateBkg':'#161415','compositeBackground':'transparent','compositeTitleBackground':'#161415','altBackground':'#161415','edgeLabelBackground':'#161415','noteBkgColor':'#3f25c9','noteTextColor':'#fbf9fa','noteBorderColor':'#6a4cff','specialStateColor':'#6a4cff','innerEndBackground':'#6a4cff'}}}%%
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
