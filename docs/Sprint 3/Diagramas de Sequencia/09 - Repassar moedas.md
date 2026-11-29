# 09 - Repassar moedas

Versão: Sprint 3 (Lab04). Transcrito de `Diagramas de Sequencia.drawio`, página "Repassar moedas".

```mermaid
---
title: sd Repassar moedas
---
%%{init: {'theme':'base','themeVariables':{'primaryColor':'#161415','primaryTextColor':'#fbf9fa','primaryBorderColor':'#6a4cff','secondaryColor':'#3f25c9','tertiaryColor':'#161415','lineColor':'#6a4cff','textColor':'#6a4cff','actorBkg':'#161415','actorBorder':'#6a4cff','actorTextColor':'#fbf9fa','actorLineColor':'#6a4cff','signalColor':'#6a4cff','signalTextColor':'#6a4cff','labelBoxBkgColor':'#161415','labelBoxBorderColor':'#6a4cff','labelTextColor':'#fbf9fa','loopTextColor':'#6a4cff','activationBkgColor':'#3f25c9','activationBorderColor':'#6a4cff','noteBkgColor':'#3f25c9','noteTextColor':'#fbf9fa','noteBorderColor':'#6a4cff','sequenceNumberColor':'#fbf9fa'},'themeCSS':'text.actor-man,text.actor-man tspan{fill:#6a4cff!important}'}}%%
sequenceDiagram
  actor P0 as Aluno
  participant P1 as :RepassarEgos
  participant P2 as :TransferenciaController
  participant P3 as :TransferenciaService
  participant P4 as :ProfessorRepository
  participant P5 as :AlunoRepository
  participant P6 as :CarteiraRepository
  participant P7 as origem:Carteira
  participant P8 as :TransferenciaRepository
  participant P9 as :ApplicationEventPublisher
  P0->>P1: 1: repassar(colega, professor, valor, motivo)
  activate P1
  P1->>P2: 1.1: pedir(id, TransferenciaRequest)
  activate P2
  P2->>P3: 1.1.1: pedir(idRemetente, requisicao)
  activate P3
  P3->>P4: 1.1.1.1: findBloqueadoById(professorId)
  activate P4
  P4-->>P3: professor
  deactivate P4
  P3->>P5: 1.1.1.2: findById(idRemetente)
  activate P5
  P5-->>P3: remetente
  deactivate P5
  P3->>P5: 1.1.1.3: findById(destinatarioId)
  activate P5
  P5-->>P3: destinatario
  deactivate P5
  P3->>P3: 1.1.1.4: conferirRegras(regras, remetente, destinatario, professor, valor, agora)
  activate P3
  deactivate P3
  P3->>P6: 1.1.1.5: findBloqueadaByAlunoIdAndProfessorId(remetente, professor)
  activate P6
  P6-->>P3: origem
  deactivate P6
  P3->>P7: 1.1.1.6 [saldo >= valor]: debitar(valor)
  activate P7
  deactivate P7
  P3->>P8: 1.1.1.7: save(Transferencia(agora, valor, motivo, remetente, destinatario, professor, status))
  activate P8
  P8-->>P3: transferencia
  deactivate P8
  P3->>P3: 1.1.1.8 [sem aprovação]: creditar(destinatario, professor, valor)
  activate P3
  deactivate P3
  P3->>P3: 1.1.1.9: avisar(evento, transferencia, avisos)
  activate P3
  P3->>P9: 1.1.1.9.1: publishEvent(TransferenciaNotificada)
  activate P9
  deactivate P9
  deactivate P3
  P3-->>P2: TransferenciaResponse
  deactivate P3
  P2-->>P1: 201: TransferenciaResponse
  deactivate P2
  P1-->>P0: pedido enviado (ou repasse concluído)
  deactivate P1
```
