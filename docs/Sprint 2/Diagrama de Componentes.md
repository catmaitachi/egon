# Diagrama de Componentes

Sprint 2 · transcrito de `Diagrama de Componentes.png`.

```mermaid
%%{init: {'theme': 'base', 'themeVariables': {'primaryColor': '#161415', 'primaryTextColor': '#fbf9fa', 'primaryBorderColor': '#6a4cff', 'secondaryColor': '#3f25c9', 'tertiaryColor': '#161415', 'lineColor': '#6a4cff', 'textColor': '#6a4cff', 'edgeLabelBackground': '#161415', 'clusterBkg': 'transparent', 'clusterBorder': '#6a4cff', 'titleColor': '#6a4cff', 'noteBkgColor': '#3f25c9', 'noteTextColor': '#fbf9fa', 'noteBorderColor': '#6a4cff'}, 'themeCSS': '.flowchart-link{stroke-width:1.75px}.cluster rect{rx:6px;ry:6px}.edgeLabel p{padding:2px 6px}', 'flowchart': {'curve': 'linear', 'nodeSpacing': 60, 'rankSpacing': 70, 'padding': 14, 'diagramPadding': 16}}}%%
flowchart LR
  subgraph n_c1["Front-end (Cliente Web)"]
    n_c6["Tela de Login"]
    n_c8["Telas de Cadastro"]
    n_c10["Telas de Gestão"]
    n_c12["Painel do Professor"]
    n_c14["Painel do Aluno"]
    n_c16["Painel da Empresa"]
  end
  subgraph n_c2["Back-end (Servidor de Aplicação)"]
    subgraph n_c3["Controller (API REST)"]
      n_c33["AlunoController"]
      n_c43["InstituicaoController"]
      n_c53["CursoController"]
      n_c63["ProfessorController"]
      n_c77["EmpresaController"]
      n_c87["TransacaoController"]
      n_c97["VantagemController"]
      n_c107["TrocaController"]
      n_c122["NotificacaoController"]
    end
    subgraph n_c4["Service (Regras de Negócio)"]
      n_c28["AlunoService"]
      n_c38["InstituicaoService"]
      n_c48["CursoService"]
      n_c58["ProfessorService"]
      n_c68["CotaSemestralScheduler"]
      n_c72["EmpresaService"]
      n_c82["TransacaoService"]
      n_c92["VantagemService"]
      n_c102["TrocaService"]
      n_c112["CupomService"]
      n_c117["NotificacaoService"]
    end
    subgraph n_c5["Repository (Acesso a Dados)"]
      n_c30["AlunoRepository"]
      n_c40["InstituicaoRepository"]
      n_c50["CursoRepository"]
      n_c60["ProfessorRepository"]
      n_c70["CotaSemestralRepository"]
      n_c74["EmpresaRepository"]
      n_c84["TransacaoRepository"]
      n_c94["VantagemRepository"]
      n_c104["TrocaRepository"]
      n_c114["CupomRepository"]
      n_c119["NotificacaoRepository"]
    end
    n_c18["AuthService"]
    n_c20["UsuarioRepository"]
    n_c22(("/auth"))
    n_c23["AuthController"]
    n_c32(("/alunos"))
    n_c42(("/instituicoes"))
    n_c52(("/cursos"))
    n_c62(("/professores"))
    n_c76(("/empresas"))
    n_c86(("/transacoes"))
    n_c96(("/vantagens"))
    n_c106(("/trocas"))
    n_c121(("/notificacoes"))
  end
  n_c155(("Arquivos (fotos)"))
  n_c156["«sistema de arquivos»<br/>Pasta de fotos (disco local)"]
  n_c160(("SMTP"))
  n_c161["«externo, opcional»<br/>Servidor de E-mail"]
  n_c165(("JDBC"))
  n_c166[("«database»<br/>Banco de Dados Relacional")]
  n_c181["Regras de negócio destacadas:<br/>- AuthService: login único de aluno, professor e empresa, com token assinado (HU01)<br/>- CotaSemestralScheduler: credita 1.000 moedas por semestre, acumulando o saldo (HU05)<br/>- NotificacaoService: e-mails de moedas recebidas (HU07) e de cupons de troca (HU10)<br/>- SMTP: opcional; sem servidor configurado, o e-mail fica só como notificação no painel<br/>- UsuarioRepository: confere se o login é único consultando os repositórios de aluno, professor e empresa<br/>- VantagemService: grava as fotos no disco; o banco guarda só o nome do arquivo (HU08)<br/>- /instituicoes e /cursos: listas do cadastro de aluno, só leitura (HU02)"]:::nota
  n_c22 --> n_c23
  n_c23 -.-> n_c18
  n_c32 --> n_c33
  n_c33 -.-> n_c28
  n_c28 -.-> n_c30
  n_c42 --> n_c43
  n_c43 -.-> n_c38
  n_c38 -.-> n_c40
  n_c52 --> n_c53
  n_c53 -.-> n_c48
  n_c48 -.-> n_c50
  n_c62 --> n_c63
  n_c63 -.-> n_c58
  n_c58 -.-> n_c60
  n_c76 --> n_c77
  n_c77 -.-> n_c72
  n_c72 -.-> n_c74
  n_c86 --> n_c87
  n_c87 -.-> n_c82
  n_c82 -.-> n_c84
  n_c96 --> n_c97
  n_c97 -.-> n_c92
  n_c92 -.-> n_c94
  n_c106 --> n_c107
  n_c107 -.-> n_c102
  n_c102 -.-> n_c104
  n_c112 -.-> n_c114
  n_c121 --> n_c122
  n_c122 -.-> n_c117
  n_c117 -.-> n_c119
  n_c6 --> n_c22
  n_c8 --> n_c32
  n_c8 --> n_c42
  n_c8 --> n_c52
  n_c8 --> n_c76
  n_c10 --> n_c32
  n_c10 --> n_c76
  n_c12 --> n_c62
  n_c12 --> n_c86
  n_c14 --> n_c32
  n_c14 --> n_c96
  n_c14 --> n_c106
  n_c14 --> n_c121
  n_c16 --> n_c96
  n_c16 --> n_c106
  n_c16 --> n_c121
  n_c28 -.-> n_c40
  n_c28 -.-> n_c50
  n_c58 -.-> n_c70
  n_c68 -.-> n_c58
  n_c82 -.-> n_c28
  n_c82 -.-> n_c58
  n_c82 -.-> n_c117
  n_c102 -.-> n_c28
  n_c102 -.-> n_c117
  n_c102 -.-> n_c92
  n_c102 -.-> n_c112
  n_c155 --> n_c156
  n_c92 --> n_c155
  n_c160 --> n_c161
  n_c117 --> n_c160
  n_c30 --> n_c165
  n_c40 --> n_c165
  n_c50 --> n_c165
  n_c60 --> n_c165
  n_c70 --> n_c165
  n_c74 --> n_c165
  n_c84 --> n_c165
  n_c94 --> n_c165
  n_c104 --> n_c165
  n_c114 --> n_c165
  n_c119 --> n_c165
  n_c165 --> n_c166
  n_c28 -.-> n_c20
  n_c18 -.-> n_c30
  n_c18 -.-> n_c60
  n_c72 -.-> n_c20
  n_c18 -.-> n_c74
  n_c28 -.-> n_c84
  n_c58 -.-> n_c30
  n_c58 -.-> n_c84
  n_c28 -.-> n_c104
  n_c20 -.-> n_c74
  n_c20 -.-> n_c60
  n_c92 -.-> n_c74
  n_c72 -.-> n_c104
  n_c92 -.-> n_c104
  n_c72 -.-> n_c92
  n_c20 -.-> n_c30
  n_c10 --> n_c42
  n_c10 --> n_c52
  classDef nota fill:#3f25c9,stroke:#6a4cff,color:#fbf9fa
```
