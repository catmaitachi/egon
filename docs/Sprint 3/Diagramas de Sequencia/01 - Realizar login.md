# 01 - Realizar login

Sprint 3 · página "Realizar login" de `Diagramas de Sequencia.drawio`.

```mermaid
---
title: sd Realizar login
---
%%{init: {'theme': 'base', 'themeVariables': {'primaryColor': '#161415', 'primaryTextColor': '#fbf9fa', 'primaryBorderColor': '#6a4cff', 'secondaryColor': '#3f25c9', 'tertiaryColor': '#161415', 'lineColor': '#6a4cff', 'textColor': '#6a4cff', 'edgeLabelBackground': '#161415', 'clusterBkg': 'transparent', 'clusterBorder': '#6a4cff', 'titleColor': '#6a4cff', 'noteBkgColor': '#3f25c9', 'noteTextColor': '#fbf9fa', 'noteBorderColor': '#6a4cff', 'actorBkg': '#161415', 'actorBorder': '#6a4cff', 'actorTextColor': '#fbf9fa', 'actorLineColor': '#6a4cff', 'signalColor': '#6a4cff', 'signalTextColor': '#6a4cff', 'labelBoxBkgColor': '#161415', 'labelBoxBorderColor': '#6a4cff', 'labelTextColor': '#fbf9fa', 'loopTextColor': '#6a4cff', 'activationBkgColor': '#3f25c9', 'activationBorderColor': '#6a4cff', 'sequenceNumberColor': '#fbf9fa'}, 'themeCSS': 'text.actor-man,text.actor-man tspan{fill:#6a4cff!important}.messageLine0,.messageLine1{stroke-width:1.75px}', 'sequence': {'mirrorActors': false, 'actorMargin': 24, 'width': 130, 'boxMargin': 8, 'messageMargin': 34, 'noteMargin': 10, 'wrap': true, 'diagramMarginX': 16, 'diagramMarginY': 12, 'messageFontSize': 14, 'actorFontSize': 14}}}%%
sequenceDiagram
  actor P0 as Usuário
  participant P1 as :Entrar
  participant P2 as :AuthController
  participant P3 as :AuthenticationManager
  participant P4 as :ContasService
  participant P5 as :AlunoRepository
  participant P6 as :ProfessorRepository
  participant P7 as :EmpresaRepository
  participant P8 as :AdminRepository
  participant P9 as :PasswordEncoder
  participant P10 as :Sessoes
  P0->>P1: 1: entrar(login, senha)
  activate P1
  P1->>P2: 1.1: entrar(LoginRequest)
  activate P2
  P2->>P3: 1.1.1: authenticate(login, senha)
  activate P3
  P3->>P4: 1.1.1.1: loadUserByUsername(login)
  activate P4
  P4->>P5: 1.1.1.1.1: findByLogin(login)
  activate P5
  P5-->>P4: Optional<Aluno>
  deactivate P5
  P4->>P6: 1.1.1.1.2: findByLogin(login)
  activate P6
  P6-->>P4: Optional<Professor>
  deactivate P6
  P4->>P7: 1.1.1.1.3: findByLogin(login)
  activate P7
  P7-->>P4: Optional<Empresa>
  deactivate P7
  P4->>P8: 1.1.1.1.4: findByLogin(login)
  activate P8
  P8-->>P4: Optional<Admin>
  deactivate P8
  P4-->>P3: conta: ContaLogada
  deactivate P4
  P3->>P9: 1.1.1.2: matches(senha, conta.senha)
  activate P9
  P9-->>P3: true
  deactivate P9
  P3-->>P2: conta autenticada
  deactivate P3
  P2->>P10: 1.1.2: abrir(conta, http, resposta)
  activate P10
  P10-->>P2: SessaoResponse
  deactivate P10
  P2-->>P1: 200: SessaoResponse + cookie de sessão
  deactivate P2
  P1->>P1: 1.2: abrirPainel(perfil)
  activate P1
  deactivate P1
  P1-->>P0: painel do perfil
  deactivate P1
```
