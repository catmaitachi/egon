# Diagrama de Componentes

Sprint 3 · transcrito de `Diagrama de Componentes.png`.

```mermaid
%%{init: {'theme': 'base', 'themeVariables': {'primaryColor': '#161415', 'primaryTextColor': '#fbf9fa', 'primaryBorderColor': '#6a4cff', 'secondaryColor': '#3f25c9', 'tertiaryColor': '#161415', 'lineColor': '#6a4cff', 'textColor': '#6a4cff', 'edgeLabelBackground': '#161415', 'clusterBkg': 'transparent', 'clusterBorder': '#6a4cff', 'titleColor': '#6a4cff', 'noteBkgColor': '#3f25c9', 'noteTextColor': '#fbf9fa', 'noteBorderColor': '#6a4cff'}, 'themeCSS': '.flowchart-link{stroke-width:1.75px}.cluster rect{rx:6px;ry:6px}.edgeLabel p{padding:2px 6px}', 'flowchart': {'curve': 'linear', 'nodeSpacing': 60, 'rankSpacing': 70, 'padding': 14, 'diagramPadding': 16}}}%%
flowchart LR
  subgraph n_pf["Front-end (React, Vite)"]
    n_k165["Tela de Login"]
    n_k169["Telas de Cadastro"]
    n_k175["Telas de Gestão (admin)"]
    n_k183["Painel do Professor"]
    n_k188["Painel do Aluno"]
    n_k195["Painel da Empresa"]
    n_k201["Painel do Admin"]
  end
  subgraph n_pb["Back-end (Spring Boot)"]
    subgraph n_pc["Controller (API REST e WebSocket)"]
      n_k37["AuthController"]
      n_k41["ModoDevController"]
      n_k45["AlunoController"]
      n_k49["InstituicaoController"]
      n_k53["CursoController"]
      n_k57["ProfessorController"]
      n_k61["TransferenciaController"]
      n_k65["EmpresaController"]
      n_k69["AdminController"]
      n_k73["VantagemController"]
      n_k77["ResgateController"]
      n_k81["ResumoController"]
      n_k85["«WebSocket»<br/>NotificacaoHandler"]
    end
    subgraph n_ps["Service (regras de negócio)"]
      n_k1["ContasService<br/>usa: Aluno, Professor, Empresa, Admin"]
      n_k3["Sessoes<br/>usa: sessão HTTP e CSRF"]
      n_k5["AlunoService<br/>usa: Aluno, Instituicao, Curso, Transacao, Carteira, Transferencia, Cupom, Usuario"]
      n_k7["InstituicaoService<br/>usa: Instituicao, Aluno, Professor"]
      n_k9["CursoService<br/>usa: Curso, Aluno"]
      n_k11["ProfessorService<br/>usa: Professor, Transacao, CotaSemestral, Instituicao, Usuario, Aluno"]
      n_k13["CotaSemestralService<br/>usa: Professor, CotaSemestral"]
      n_k15["TransacaoService<br/>usa: Professor, Aluno, Transacao, Carteira"]
      n_k17["TransferenciaService<br/>usa: Transferencia, Professor, Aluno, Carteira"]
      n_k19["EmpresaService<br/>usa: Empresa, Usuario"]
      n_k21["AdminService<br/>usa: Admin, Usuario"]
      n_k23["VantagemService<br/>usa: Vantagem, Empresa, Carteira, Troca"]
      n_k25["FotoArmazem<br/>usa: pasta de fotos"]
      n_k27["ResgateService<br/>usa: Vantagem, Aluno, Professor, Carteira, Troca, TrocaDebito, Cupom"]
      n_k29["ResumoService<br/>usa: CotaSemestral, Professor, Carteira, Transferencia, Transacao, Instituicao, Aluno, Curso, Empresa, Vantagem, Troca"]
      n_k31["EmailsDaTransacao<br/>usa: Aluno, Professor"]
      n_k33["EmailsDoCupom<br/>usa: Aluno, Empresa, Vantagem"]
      n_k35["EnvioDeEmail<br/>usa: templates de e-mail"]
    end
    subgraph n_pr["Repository (Spring Data JPA)"]
      n_k116["UsuarioRepository"]
      n_k118["AlunoRepository"]
      n_k120["InstituicaoRepository"]
      n_k122["CursoRepository"]
      n_k124["ProfessorRepository"]
      n_k126["CotaSemestralRepository"]
      n_k128["TransacaoRepository"]
      n_k130["CarteiraRepository"]
      n_k132["TransferenciaRepository"]
      n_k134["EmpresaRepository"]
      n_k136["AdminRepository"]
      n_k138["VantagemRepository"]
      n_k140["TrocaRepository"]
      n_k142["TrocaDebitoRepository"]
      n_k144["CupomRepository"]
    end
    n_i39(("/auth"))
    n_i43(("/dev (só em dev)"))
    n_i47(("/alunos"))
    n_i51(("/instituicoes"))
    n_i55(("/cursos"))
    n_i59(("/professores"))
    n_i63(("/transferencias"))
    n_i67(("/empresas"))
    n_i71(("/admins"))
    n_i75(("/vantagens"))
    n_i79(("resgates e cupons"))
    n_i83(("/admin/resumo"))
    n_i87(("/ws/notificacoes"))
  end
  n_i146(("JDBC"))
  n_k162[("«database»<br/>H2 (banco relacional)")]
  n_i204(("SMTP"))
  n_k206["«externo, opcional»<br/>Servidor de E-mail"]
  n_i209(("Arquivos (fotos)"))
  n_k211["«sistema de arquivos»<br/>Pasta de fotos (data/fotos)"]
  n_nota["Leitura<br/>• Setas tracejadas: dependência (quem usa → quem é usado). «evento»: publicado na transação e tratado depois do commit.<br/>• #quot;usa:#quot; lista os repositórios de cada service (sem o sufixo Repository), para não cruzar o diagrama com 70 linhas.<br/>• Transversais, fora do desenho: SegurancaConfig e ContaAtivaFilter (login e sessão, HU01), PerfilInterceptor (handshake do WebSocket), ApiExceptionHandler (erros).<br/>• ModoDevController só existe com o perfil dev. Os e-mails (moedas, HU07; cupom, HU10) só saem com spring.mail.host configurado."]:::nota
  n_i39 --> n_k37
  n_i43 --> n_k41
  n_i47 --> n_k45
  n_i51 --> n_k49
  n_i55 --> n_k53
  n_i59 --> n_k57
  n_i63 --> n_k61
  n_i67 --> n_k65
  n_i71 --> n_k69
  n_i75 --> n_k73
  n_i79 --> n_k77
  n_i83 --> n_k81
  n_i87 --> n_k85
  n_k37 -.-> n_k1
  n_k37 -.-> n_k3
  n_k41 -.-> n_k1
  n_k41 -.-> n_k3
  n_k45 -.-> n_k5
  n_k49 -.-> n_k7
  n_k53 -.-> n_k9
  n_k57 -.-> n_k11
  n_k57 -.-> n_k15
  n_k57 -.-> n_k17
  n_k61 -.-> n_k17
  n_k65 -.-> n_k19
  n_k69 -.-> n_k21
  n_k73 -.-> n_k23
  n_k73 -.-> n_k25
  n_k77 -.-> n_k27
  n_k81 -.-> n_k29
  n_k11 -.-> n_k13
  n_k23 -.-> n_k25
  n_k33 -.-> n_k35
  n_k19 -.-> n_k23
  n_k15 -.->|"«evento» TransacaoConfirmada"| n_k85
  n_k17 -.-> n_k85
  n_k27 -.-> n_k85
  n_k15 -.->|"«evento» TransacaoConfirmada (após o commit, @Async)"| n_k31
  n_k27 -.->|"«evento» CupomNotificado (após o commit, @Async)"| n_k33
  n_k31 -.-> n_k35
  n_k116 --> n_i146
  n_k118 --> n_i146
  n_k120 --> n_i146
  n_k122 --> n_i146
  n_k124 --> n_i146
  n_k126 --> n_i146
  n_k128 --> n_i146
  n_k130 --> n_i146
  n_k132 --> n_i146
  n_k134 --> n_i146
  n_k136 --> n_i146
  n_k138 --> n_i146
  n_k140 --> n_i146
  n_k142 --> n_i146
  n_k144 --> n_i146
  n_i146 --> n_k162
  n_k165 --> n_i39
  n_k165 --> n_i43
  n_k169 --> n_i47
  n_k169 --> n_i51
  n_k169 --> n_i55
  n_k169 --> n_i67
  n_k175 --> n_i51
  n_k175 --> n_i55
  n_k175 --> n_i59
  n_k175 --> n_i47
  n_k175 --> n_i67
  n_k175 --> n_i71
  n_k183 --> n_i59
  n_k183 --> n_i63
  n_k183 --> n_i87
  n_k188 --> n_i47
  n_k188 --> n_i75
  n_k188 --> n_i79
  n_k188 --> n_i63
  n_k188 --> n_i87
  n_k195 --> n_i67
  n_k195 --> n_i75
  n_k195 --> n_i79
  n_k195 --> n_i87
  n_k201 --> n_i83
  n_k35 --> n_i204
  n_i204 --> n_k206
  n_k25 --> n_i209
  n_i209 --> n_k211
  classDef nota fill:#3f25c9,stroke:#6a4cff,color:#fbf9fa
```
