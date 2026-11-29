# 13 - Manter cadastros

Sprint 3 · página "Manter cadastros" de `Diagramas de Sequencia.drawio`.

```mermaid
---
title: sd Manter cadastros
---
%%{init: {'theme': 'base', 'themeVariables': {'primaryColor': '#161415', 'primaryTextColor': '#fbf9fa', 'primaryBorderColor': '#6a4cff', 'secondaryColor': '#3f25c9', 'tertiaryColor': '#161415', 'lineColor': '#6a4cff', 'textColor': '#6a4cff', 'edgeLabelBackground': '#161415', 'clusterBkg': 'transparent', 'clusterBorder': '#6a4cff', 'titleColor': '#6a4cff', 'noteBkgColor': '#3f25c9', 'noteTextColor': '#fbf9fa', 'noteBorderColor': '#6a4cff', 'actorBkg': '#161415', 'actorBorder': '#6a4cff', 'actorTextColor': '#fbf9fa', 'actorLineColor': '#6a4cff', 'signalColor': '#6a4cff', 'signalTextColor': '#6a4cff', 'labelBoxBkgColor': '#161415', 'labelBoxBorderColor': '#6a4cff', 'labelTextColor': '#fbf9fa', 'loopTextColor': '#6a4cff', 'activationBkgColor': '#3f25c9', 'activationBorderColor': '#6a4cff', 'sequenceNumberColor': '#fbf9fa'}, 'themeCSS': 'text.actor-man,text.actor-man tspan{fill:#6a4cff!important}.messageLine0,.messageLine1{stroke-width:1.75px}', 'sequence': {'mirrorActors': false, 'actorMargin': 24, 'width': 130, 'boxMargin': 8, 'messageMargin': 34, 'noteMargin': 10, 'wrap': true, 'diagramMarginX': 16, 'diagramMarginY': 12, 'messageFontSize': 14, 'actorFontSize': 14}}}%%
sequenceDiagram
  actor P0 as Admin
  participant P1 as :Professores
  participant P2 as :ProfessorController
  participant P3 as :ProfessorService
  participant P4 as :ProfessorRepository
  participant P5 as :UsuarioRepository
  participant P6 as :InstituicaoRepository
  participant P7 as :PasswordEncoder
  participant P8 as novo:Professor
  participant P9 as :CotaSemestralService
  participant P10 as :CotaSemestralRepository
  P0->>P1: 1: cadastrar(CPF, nome, e-mail, departamento, instituição, login, senha)
  activate P1
  P1->>P2: 1.1: cadastrar(ProfessorCadastroRequest)
  activate P2
  P2->>P3: 1.1.1: cadastrar(requisicao)
  activate P3
  P3->>P4: 1.1.1.1: existsByCpf(cpf)
  activate P4
  P4-->>P3: false
  deactivate P4
  P3->>P4: 1.1.1.2: existsByEmail(email)
  activate P4
  P4-->>P3: false
  deactivate P4
  P3->>P5: 1.1.1.3: existsByLogin(login)
  activate P5
  P5-->>P3: false
  deactivate P5
  P3-->>P8: 1.1.1.4: «create» Professor()
  P3->>P6: 1.1.1.5: findById(idInstituicao)
  activate P6
  P6-->>P3: instituicao
  deactivate P6
  P3->>P7: 1.1.1.6: encode(senha)
  activate P7
  P7-->>P3: hash
  deactivate P7
  P3->>P4: 1.1.1.7: save(professor)
  activate P4
  P4-->>P3: professor
  deactivate P4
  P3->>P9: 1.1.1.8: creditar(professor)
  activate P9
  P9->>P10: 1.1.1.8.1: existsByProfessorIdAndSemestre(id, semestre)
  activate P10
  P10-->>P9: false
  deactivate P10
  P9->>P8: 1.1.1.8.2: setSaldo(saldo + 1000)
  activate P8
  deactivate P8
  P9->>P10: 1.1.1.8.3: save(CotaSemestral(professor, semestre, 1000, agora))
  activate P10
  deactivate P10
  deactivate P9
  P3-->>P2: ProfessorResponse
  deactivate P3
  P2-->>P1: 201: ProfessorResponse
  deactivate P2
  P1-->>P0: professor cadastrado, com a cota do semestre
  deactivate P1
```
