# Diagrama de Estados — Resgate (2.3)

Sprint 4 (Lab05S01) · página "2.3 - Resgate" de `Diagramas de Estados.drawio`.

```mermaid
---
title: stm Resgate
---
%%{init: {'theme': 'base', 'themeVariables': {'primaryColor': '#161415', 'primaryTextColor': '#fbf9fa', 'primaryBorderColor': '#6a4cff', 'secondaryColor': '#3f25c9', 'tertiaryColor': '#161415', 'lineColor': '#6a4cff', 'textColor': '#6a4cff', 'edgeLabelBackground': '#161415', 'clusterBkg': 'transparent', 'clusterBorder': '#6a4cff', 'titleColor': '#6a4cff', 'noteBkgColor': '#3f25c9', 'noteTextColor': '#fbf9fa', 'noteBorderColor': '#6a4cff', 'stateLabelColor': '#fbf9fa', 'transitionLabelColor': '#6a4cff', 'stateBkg': '#161415', 'compositeBackground': 'transparent', 'compositeTitleBackground': '#161415', 'altBackground': '#161415', 'specialStateColor': '#6a4cff', 'innerEndBackground': '#6a4cff'}, 'themeCSS': '.transition{stroke-width:1.75px}.edgeLabel p{padding:2px 6px}', 'state': {'nodeSpacing': 60, 'rankSpacing': 70, 'padding': 14}, 'flowchart': {'curve': 'linear'}}}%%
stateDiagram-v2
  state "Solicitado" as Solicitado
  Solicitado : entry / debita as carteiras do aluno,
  Solicitado : grava Troca e TrocaDebito
  state "Aguardando utilização" as Aguardando
  Aguardando : entry / publica CupomNotificado(EMITIDO)
  Aguardando : (e-mail ao aluno e à empresa)
  state "Cancelado" as Cancelado
  Cancelado : entry / estorna os Egos às carteiras
  Cancelado : de origem (TrocaDebito) e publica
  Cancelado : CupomNotificado(CANCELADO)
  state "Expirado" as Expirado
  Expirado : entry / estorna os Egos (se configurado)
  Expirado : e publica CupomNotificado(EXPIRADO)
  state "Confirmado" as Confirmado
  Confirmado : entry / publica CupomNotificado(USADO)
  Confirmado : e executa aoConfirmarUso (cashback)

  [*] --> Solicitado : resgatar(vantagem)<br/>[saldo ≥ custo]
  Solicitado --> Aguardando : gerarCupom / código único,<br/>validade = agora + prazo<br/>(ConfiguracaoSistema)
  Solicitado --> Cancelado : cancelar<br/>[falha ao gerar o cupom]
  Aguardando --> Cancelado : cancelar [pedido do aluno ou do admin]
  Aguardando --> Expirado : after(prazo de validade),<br/>confirmar(código) [agora > validade]
  Aguardando --> Confirmado : confirmar(código)<br/>[empresa dona da vantagem<br/>∧ agora ≤ validade]<br/>/ registra dataUso
  Cancelado --> [*]
  Expirado --> [*]
  Confirmado --> [*]

  note right of Confirmado
    Em Confirmado, Cancelado e Expirado
    qualquer outra operação é recusada
    (ApiException: transição inválida).
  end note
```
