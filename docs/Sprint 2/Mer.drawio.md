# Modelo Entidade-Relacionamento

Sprint 2 · transcrito de `Mer.drawio.png`. Notação de Chen; o original não tem cardinalidades.

```mermaid
%%{init: {'theme': 'base', 'themeVariables': {'primaryColor': '#161415', 'primaryTextColor': '#fbf9fa', 'primaryBorderColor': '#6a4cff', 'secondaryColor': '#3f25c9', 'tertiaryColor': '#161415', 'lineColor': '#6a4cff', 'textColor': '#6a4cff', 'edgeLabelBackground': '#161415', 'clusterBkg': 'transparent', 'clusterBorder': '#6a4cff', 'titleColor': '#6a4cff', 'noteBkgColor': '#3f25c9', 'noteTextColor': '#fbf9fa', 'noteBorderColor': '#6a4cff'}, 'themeCSS': '.flowchart-link{stroke-width:1.75px}.cluster rect{rx:6px;ry:6px}.edgeLabel p{padding:2px 6px}', 'flowchart': {'curve': 'linear', 'nodeSpacing': 60, 'rankSpacing': 70, 'padding': 14, 'diagramPadding': 16}}}%%
flowchart LR
  PROF["Professor"]
  COTA["Cota Semestral"]
  CURSO["Curso"]
  TRANS["Transação"]
  INST["Instituição"]
  ALUNO["Aluno"]
  VANT["Vantagens"]
  EMP["Empresa"]
  NOTI["Notificação"]
  CUPOM["Cupom"]
  TROCA[["Troca"]]
  PROF_a0(["nome"])
  PROF --- PROF_a0
  PROF_a1(["<u>cpf</u>"])
  PROF --- PROF_a1
  PROF_a2(["departamento"])
  PROF --- PROF_a2
  PROF_a3(["saldo"])
  PROF --- PROF_a3
  PROF_a4(["senha"])
  PROF --- PROF_a4
  PROF_a5(["login"])
  PROF --- PROF_a5
  COTA_a0(["semestre"])
  COTA --- COTA_a0
  COTA_a1(["valor"])
  COTA --- COTA_a1
  COTA_a2(["data"])
  COTA --- COTA_a2
  CURSO_a0(["nome"])
  CURSO --- CURSO_a0
  CURSO_a1(["quantAlunos"])
  CURSO --- CURSO_a1
  TRANS_a0(["valor"])
  TRANS --- TRANS_a0
  TRANS_a1(["motivo"])
  TRANS --- TRANS_a1
  TRANS_a2(["data"])
  TRANS --- TRANS_a2
  TRANS_a3(["<u>idTransacao</u>"])
  TRANS --- TRANS_a3
  INST_a0(["nome"])
  INST --- INST_a0
  INST_a1(["<u>cnpj</u>"])
  INST --- INST_a1
  INST_a2(["quantProf"])
  INST --- INST_a2
  INST_a3(["tipo"])
  INST --- INST_a3
  ALUNO_a0(["<u>cpf</u>"])
  ALUNO --- ALUNO_a0
  ALUNO_a1(["nome"])
  ALUNO --- ALUNO_a1
  ALUNO_a2(["email"])
  ALUNO --- ALUNO_a2
  ALUNO_a3(["rg"])
  ALUNO --- ALUNO_a3
  ALUNO_a4(["saldo"])
  ALUNO --- ALUNO_a4
  ALUNO_a5(["login"])
  ALUNO --- ALUNO_a5
  ALUNO_a6(["endereco"])
  ALUNO --- ALUNO_a6
  ALUNO_a7(["senha"])
  ALUNO --- ALUNO_a7
  VANT_a0(["foto"])
  VANT --- VANT_a0
  VANT_a1(["descricao"])
  VANT --- VANT_a1
  VANT_a2(["tipo"])
  VANT --- VANT_a2
  VANT_a3(["nome"])
  VANT --- VANT_a3
  VANT_a4(["custo"])
  VANT --- VANT_a4
  EMP_a0(["nome"])
  EMP --- EMP_a0
  EMP_a1(["<u>cnpj</u>"])
  EMP --- EMP_a1
  EMP_a2(["senha"])
  EMP --- EMP_a2
  EMP_a3(["email"])
  EMP --- EMP_a3
  EMP_a4(["login"])
  EMP --- EMP_a4
  NOTI_a0(["descricao"])
  NOTI --- NOTI_a0
  NOTI_a1(["codigo"])
  NOTI --- NOTI_a1
  CUPOM_a0(["<u>codigo</u>"])
  CUPOM --- CUPOM_a0
  TROCA_a0(["data"])
  TROCA --- TROCA_a0
  TROCA_a1(["valor"])
  TROCA --- TROCA_a1
  TROCA_a2(["<u>idTroca</u>"])
  TROCA --- TROCA_a2
  R0{"Recebe"}
  PROF --- R0 --- COTA
  R1{"Dá aula de"}
  PROF --- R1 --- CURSO
  R2{"Realiza"}
  PROF --- R2 --- TRANS
  R3{"Trabalha em"}
  PROF --- R3 --- INST
  R4{"Estuda em"}
  CURSO --- R4 --- ALUNO
  R5{"Realiza"}
  TRANS --- R5 --- ALUNO
  R6{"Estuda em"}
  INST --- R6 --- ALUNO
  R7{"Resgata"}
  VANT --- R7 --- ALUNO
  R8{"Oferece"}
  VANT --- R8 --- EMP
  R9{"Recebe"}
  ALUNO --- R9 --- NOTI
  R10{"Recebe"}
  EMP --- R10 --- NOTI
  R11{"Envia"}
  NOTI --- R11 --- CUPOM
  ALUNO --- TROCA --- CUPOM
  classDef atr fill:#0b0a0b,stroke:#6a4cff,color:#fbf9fa
  class PROF_a0,PROF_a1,PROF_a2,PROF_a3,PROF_a4,PROF_a5,COTA_a0,COTA_a1,COTA_a2,CURSO_a0,CURSO_a1,TRANS_a0,TRANS_a1,TRANS_a2,TRANS_a3,INST_a0,INST_a1,INST_a2,INST_a3,ALUNO_a0,ALUNO_a1,ALUNO_a2,ALUNO_a3,ALUNO_a4,ALUNO_a5,ALUNO_a6,ALUNO_a7,VANT_a0,VANT_a1,VANT_a2,VANT_a3,VANT_a4,EMP_a0,EMP_a1,EMP_a2,EMP_a3,EMP_a4,NOTI_a0,NOTI_a1,CUPOM_a0,TROCA_a0,TROCA_a1,TROCA_a2 atr
  style CURSO_a1 stroke-dasharray: 4 3
```
