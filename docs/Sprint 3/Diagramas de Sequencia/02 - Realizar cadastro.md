# 02 - Realizar cadastro

Sprint 3 · página "Realizar cadastro" de `Diagramas de Sequencia.drawio`.

```mermaid
---
title: sd Realizar cadastro
---
%%{init: {'theme': 'base', 'themeVariables': {'primaryColor': '#161415', 'primaryTextColor': '#fbf9fa', 'primaryBorderColor': '#6a4cff', 'secondaryColor': '#3f25c9', 'tertiaryColor': '#161415', 'lineColor': '#6a4cff', 'textColor': '#6a4cff', 'edgeLabelBackground': '#161415', 'clusterBkg': 'transparent', 'clusterBorder': '#6a4cff', 'titleColor': '#6a4cff', 'noteBkgColor': '#3f25c9', 'noteTextColor': '#fbf9fa', 'noteBorderColor': '#6a4cff', 'actorBkg': '#161415', 'actorBorder': '#6a4cff', 'actorTextColor': '#fbf9fa', 'actorLineColor': '#6a4cff', 'signalColor': '#6a4cff', 'signalTextColor': '#6a4cff', 'labelBoxBkgColor': '#161415', 'labelBoxBorderColor': '#6a4cff', 'labelTextColor': '#fbf9fa', 'loopTextColor': '#6a4cff', 'activationBkgColor': '#3f25c9', 'activationBorderColor': '#6a4cff', 'sequenceNumberColor': '#fbf9fa'}, 'themeCSS': 'text.actor-man,text.actor-man tspan{fill:#6a4cff!important}.messageLine0,.messageLine1{stroke-width:1.75px}', 'sequence': {'mirrorActors': false, 'actorMargin': 24, 'width': 130, 'boxMargin': 8, 'messageMargin': 34, 'noteMargin': 10, 'wrap': true, 'diagramMarginX': 16, 'diagramMarginY': 12, 'messageFontSize': 14, 'actorFontSize': 14}}}%%
sequenceDiagram
  actor P0 as Aluno
  participant P1 as :CadastroAluno
  participant P2 as :AlunoController
  participant P3 as :AlunoService
  participant P4 as :AlunoRepository
  participant P5 as :UsuarioRepository
  participant P6 as :InstituicaoRepository
  participant P7 as :CursoRepository
  participant P8 as :PasswordEncoder
  participant P9 as novo:Aluno
  P0->>P1: 1: cadastrar(nome, e-mail, CPF, RG, endereço, instituição, curso, login, senha)
  activate P1
  P1->>P2: 1.1: cadastrar(AlunoCadastroRequest)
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
  P3-->>P9: 1.1.1.4: «create» Aluno()
  P3->>P6: 1.1.1.5: findById(idInstituicao)
  activate P6
  P6-->>P3: instituicao
  deactivate P6
  P3->>P7: 1.1.1.6: findById(idCurso)
  activate P7
  P7-->>P3: curso
  deactivate P7
  P3->>P8: 1.1.1.7: encode(senha)
  activate P8
  P8-->>P3: hash
  deactivate P8
  P3->>P4: 1.1.1.8: save(aluno)
  activate P4
  P4-->>P3: aluno
  deactivate P4
  P3-->>P2: AlunoResponse (saldo 0)
  deactivate P3
  P2-->>P1: 201: AlunoResponse
  deactivate P2
  P1-->>P0: conta criada
  deactivate P1
```
