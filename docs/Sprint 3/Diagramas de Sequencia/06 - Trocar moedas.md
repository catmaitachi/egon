# 06 - Trocar moedas

Sprint 3 · página "Trocar moedas" de `Diagramas de Sequencia.drawio`.

```mermaid
---
title: sd Trocar moedas
---
%%{init: {'theme': 'base', 'themeVariables': {'primaryColor': '#161415', 'primaryTextColor': '#fbf9fa', 'primaryBorderColor': '#6a4cff', 'secondaryColor': '#3f25c9', 'tertiaryColor': '#161415', 'lineColor': '#6a4cff', 'textColor': '#6a4cff', 'edgeLabelBackground': '#161415', 'clusterBkg': 'transparent', 'clusterBorder': '#6a4cff', 'titleColor': '#6a4cff', 'noteBkgColor': '#3f25c9', 'noteTextColor': '#fbf9fa', 'noteBorderColor': '#6a4cff', 'actorBkg': '#161415', 'actorBorder': '#6a4cff', 'actorTextColor': '#fbf9fa', 'actorLineColor': '#6a4cff', 'signalColor': '#6a4cff', 'signalTextColor': '#6a4cff', 'labelBoxBkgColor': '#161415', 'labelBoxBorderColor': '#6a4cff', 'labelTextColor': '#fbf9fa', 'loopTextColor': '#6a4cff', 'activationBkgColor': '#3f25c9', 'activationBorderColor': '#6a4cff', 'sequenceNumberColor': '#fbf9fa'}, 'themeCSS': 'text.actor-man,text.actor-man tspan{fill:#6a4cff!important}.messageLine0,.messageLine1{stroke-width:1.75px}', 'sequence': {'mirrorActors': false, 'actorMargin': 24, 'width': 130, 'boxMargin': 8, 'messageMargin': 34, 'noteMargin': 10, 'wrap': true, 'diagramMarginX': 16, 'diagramMarginY': 12, 'messageFontSize': 14, 'actorFontSize': 14}}}%%
sequenceDiagram
  actor P0 as Aluno
  participant P1 as :PainelAluno
  participant P2 as :VantagemController
  participant P3 as :VantagemService
  participant P4 as :VantagemRepository
  participant P5 as :ResgateController
  participant P6 as :ResgateService
  participant P7 as :CarteiraRepository
  participant P8 as carteira:Carteira
  participant P9 as :TrocaRepository
  participant P10 as :TrocaDebitoRepository
  participant P11 as CodigoCupom
  participant P12 as :CupomRepository
  participant P13 as :ApplicationEventPublisher
  participant P14 as :EmailsDoCupom
  participant P15 as :AlunoRepository
  participant P16 as :EmpresaRepository
  participant P17 as :EnvioDeEmail
  participant P18 as :JavaMailSender
  P0->>P1: 1: abrirCatalogo()
  activate P1
  P1->>P2: 1.1: catalogo()
  activate P2
  P2->>P3: 1.1.1: catalogo()
  activate P3
  P3->>P4: 1.1.1.1: findAllByOrderByCustoAscNomeAsc()
  activate P4
  P4-->>P3: vantagens
  deactivate P4
  P3-->>P2: List<VantagemCatalogoResponse>
  deactivate P3
  P2-->>P1: 200: vantagens
  deactivate P2
  P1-->>P0: catálogo (as que cabem no saldo em destaque)
  deactivate P1
  P0->>P1: 2: resgatar(vantagem)
  activate P1
  P1->>P5: 2.1: resgatar(id, ResgateRequest)
  activate P5
  P5->>P6: 2.1.1: resgatar(idAluno, idVantagem)
  activate P6
  P6->>P4: 2.1.1.1: findById(idVantagem)
  activate P4
  P4-->>P6: vantagem
  deactivate P4
  P6->>P7: 2.1.1.2 *[para cada professor]: findBloqueadaByAlunoIdAndProfessorId(aluno, professor)
  activate P7
  P7-->>P6: carteiras
  deactivate P7
  P6->>P9: 2.1.1.3 [soma das carteiras >= custo]: save(Troca(data, custo, aluno, vantagem))
  activate P9
  P9-->>P6: troca
  deactivate P9
  P6->>P8: 2.1.1.4 *[maior saldo primeiro, até cobrir o custo]: debitar(parte)
  activate P8
  deactivate P8
  P6->>P10: 2.1.1.5 *[para cada carteira debitada]: save(TrocaDebito(troca, professor, parte))
  activate P10
  deactivate P10
  P6->>P11: 2.1.1.6: novo()
  activate P11
  P11-->>P6: codigo
  deactivate P11
  P6->>P12: 2.1.1.7: save(Cupom(codigo, troca))
  activate P12
  P12-->>P6: cupom
  deactivate P12
  P6->>P13: 2.1.1.8: publishEvent(CupomNotificado)
  activate P13
  P13-)P14: 2.1.1.8.1 [após o commit]: aoNotificar(evento)
  activate P14
  P14->>P15: 2.1.1.8.1.1: findWithReferenciasById(idAluno)
  activate P15
  P15-->>P14: aluno
  deactivate P15
  P14->>P16: 2.1.1.8.1.2: findById(idEmpresa)
  activate P16
  P16-->>P14: empresa
  deactivate P16
  P14->>P4: 2.1.1.8.1.3: findById(idVantagem)
  activate P4
  P4-->>P14: vantagem
  deactivate P4
  P14->>P17: 2.1.1.8.1.4: enviar(aluno.email, assunto, "email/cupom-aluno", dados)
  activate P17
  P17->>P17: 2.1.1.8.1.4.1: gerar(template, dados)
  activate P17
  deactivate P17
  P17->>P18: 2.1.1.8.1.4.2: send(mensagem)
  activate P18
  deactivate P18
  deactivate P17
  P14->>P17: 2.1.1.8.1.5: enviar(empresa.email, assunto, "email/cupom-empresa", dados)
  activate P17
  P17->>P17: 2.1.1.8.1.5.1: gerar(template, dados)
  activate P17
  deactivate P17
  P17->>P18: 2.1.1.8.1.5.2: send(mensagem)
  activate P18
  deactivate P18
  deactivate P17
  deactivate P14
  deactivate P13
  P6-->>P5: CupomResponse
  deactivate P6
  P5-->>P1: 201: CupomResponse
  deactivate P5
  P1-->>P0: cupom com código e QR (e por e-mail)
  deactivate P1
```
