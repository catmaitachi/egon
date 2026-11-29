# 04 - Distribuir moedas

Sprint 3 · página "Distribuir moedas" de `Diagramas de Sequencia.drawio`.

```mermaid
---
title: sd Distribuir moedas
---
%%{init: {'theme': 'base', 'themeVariables': {'primaryColor': '#161415', 'primaryTextColor': '#fbf9fa', 'primaryBorderColor': '#6a4cff', 'secondaryColor': '#3f25c9', 'tertiaryColor': '#161415', 'lineColor': '#6a4cff', 'textColor': '#6a4cff', 'edgeLabelBackground': '#161415', 'clusterBkg': 'transparent', 'clusterBorder': '#6a4cff', 'titleColor': '#6a4cff', 'noteBkgColor': '#3f25c9', 'noteTextColor': '#fbf9fa', 'noteBorderColor': '#6a4cff', 'actorBkg': '#161415', 'actorBorder': '#6a4cff', 'actorTextColor': '#fbf9fa', 'actorLineColor': '#6a4cff', 'signalColor': '#6a4cff', 'signalTextColor': '#6a4cff', 'labelBoxBkgColor': '#161415', 'labelBoxBorderColor': '#6a4cff', 'labelTextColor': '#fbf9fa', 'loopTextColor': '#6a4cff', 'activationBkgColor': '#3f25c9', 'activationBorderColor': '#6a4cff', 'sequenceNumberColor': '#fbf9fa'}, 'themeCSS': 'text.actor-man,text.actor-man tspan{fill:#6a4cff!important}.messageLine0,.messageLine1{stroke-width:1.75px}', 'sequence': {'mirrorActors': false, 'actorMargin': 24, 'width': 130, 'boxMargin': 8, 'messageMargin': 34, 'noteMargin': 10, 'wrap': true, 'diagramMarginX': 16, 'diagramMarginY': 12, 'messageFontSize': 14, 'actorFontSize': 14}}}%%
sequenceDiagram
  actor P0 as Professor
  participant P1 as :EnviarEgos
  participant P2 as :ProfessorController
  participant P3 as :TransacaoService
  participant P4 as :ProfessorRepository
  participant P5 as :AlunoRepository
  participant P6 as professor:Professor
  participant P7 as :CarteiraRepository
  participant P8 as carteira:Carteira
  participant P9 as nova:Transacao
  participant P10 as :TransacaoRepository
  participant P11 as :ApplicationEventPublisher
  participant P12 as :NotificacaoHandler
  participant P13 as :EmailsDaTransacao
  participant P14 as :EnvioDeEmail
  participant P15 as :JavaMailSender
  P0->>P1: 1: enviarEgos(aluno, valor, motivo)
  activate P1
  P1->>P2: 1.1: enviar(id, TransacaoRequest)
  activate P2
  P2->>P3: 1.1.1: enviar(idProfessor, requisicao)
  activate P3
  P3->>P4: 1.1.1.1: findBloqueadoById(idProfessor)
  activate P4
  P4-->>P3: professor
  deactivate P4
  P3->>P5: 1.1.1.2: findBloqueadoById(idAluno)
  activate P5
  P5-->>P3: aluno
  deactivate P5
  P3->>P6: 1.1.1.3: getSaldo()
  activate P6
  P6-->>P3: saldo
  deactivate P6
  P3->>P6: 1.1.1.4 [mesma instituição e saldo >= valor]: setSaldo(saldo - valor)
  activate P6
  deactivate P6
  P3->>P7: 1.1.1.5: findBloqueadaByAlunoIdAndProfessorId(aluno, professor)
  activate P7
  P7-->>P3: carteira
  deactivate P7
  P3->>P8: 1.1.1.6: creditar(valor)
  activate P8
  deactivate P8
  P3-->>P9: 1.1.1.7: «create» Transacao(data, valor, motivo, professor, aluno)
  P3->>P10: 1.1.1.8: save(transacao)
  activate P10
  P10-->>P3: transacao
  deactivate P10
  P3->>P11: 1.1.1.9: publishEvent(TransacaoConfirmada)
  activate P11
  P11->>P12: 1.1.1.9.1 [após o commit]: aoConfirmar(evento)
  activate P12
  P12->>P12: 1.1.1.9.1.1: avisar(ALUNO, aluno, MOEDAS_RECEBIDAS)
  activate P12
  deactivate P12
  P12->>P12: 1.1.1.9.1.2: avisar(PROFESSOR, professor, ENVIO_CONFIRMADO)
  activate P12
  deactivate P12
  deactivate P12
  P11-)P13: 1.1.1.9.2 [após o commit]: aoConfirmar(evento)
  activate P13
  P13->>P5: 1.1.1.9.2.1: findById(idAluno)
  activate P5
  P5-->>P13: aluno
  deactivate P5
  P13->>P4: 1.1.1.9.2.2: findById(idProfessor)
  activate P4
  P4-->>P13: professor
  deactivate P4
  P13->>P14: 1.1.1.9.2.3: enviar(aluno.email, assunto, "email/moedas-recebidas", dados)
  activate P14
  P14->>P14: 1.1.1.9.2.3.1: gerar(template, dados)
  activate P14
  deactivate P14
  P14->>P15: 1.1.1.9.2.3.2: send(mensagem)
  activate P15
  deactivate P15
  deactivate P14
  P13->>P14: 1.1.1.9.2.4: enviar(professor.email, assunto, "email/envio-confirmado", dados)
  activate P14
  P14->>P14: 1.1.1.9.2.4.1: gerar(template, dados)
  activate P14
  deactivate P14
  P14->>P15: 1.1.1.9.2.4.2: send(mensagem)
  activate P15
  deactivate P15
  deactivate P14
  deactivate P13
  deactivate P11
  P3-->>P2: TransacaoResponse
  deactivate P3
  P2-->>P1: 201: TransacaoResponse
  deactivate P2
  P1-->>P0: envio confirmado
  deactivate P1
```
