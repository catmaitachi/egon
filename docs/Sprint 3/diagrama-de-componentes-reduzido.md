# Diagrama de Componentes (reduzido)

Sprint 3 · transcrito de `diagrama-de-componentes-reduzido.png`.

```mermaid
%%{init: {'theme': 'base', 'themeVariables': {'primaryColor': '#161415', 'primaryTextColor': '#fbf9fa', 'primaryBorderColor': '#6a4cff', 'secondaryColor': '#3f25c9', 'tertiaryColor': '#161415', 'lineColor': '#6a4cff', 'textColor': '#6a4cff', 'edgeLabelBackground': '#161415', 'clusterBkg': 'transparent', 'clusterBorder': '#6a4cff', 'titleColor': '#6a4cff', 'noteBkgColor': '#3f25c9', 'noteTextColor': '#fbf9fa', 'noteBorderColor': '#6a4cff'}, 'themeCSS': '.flowchart-link{stroke-width:1.75px}.cluster rect{rx:6px;ry:6px}.edgeLabel p{padding:2px 6px}', 'flowchart': {'curve': 'linear', 'nodeSpacing': 60, 'rankSpacing': 70, 'padding': 14, 'diagramPadding': 16}}}%%
flowchart LR
  subgraph n_r2["View «React + Vite»"]
    n_r5["Aplicação Web"]
  end
  subgraph n_r3["Controller «Spring Web MVC»"]
    n_r7["Controle de Acesso"]
    n_r9["Controle de Cadastros"]
    n_r11["Controle de Moedas"]
    n_r13["Controle de Vantagens"]
    n_r15["Controle de Notificações"]
  end
  subgraph n_r4["Model «Spring Boot»"]
    n_r32["Gestão de Usuários"]
    n_r34["Gestão de Moedas"]
    n_r36["Gestão de Vantagens e Trocas"]
    n_r38["Notificação"]
    n_r40["«Spring Data JPA»<br/>Persistência"]
    n_r42(("Autenticação"))
    n_r45(("Usuários"))
    n_r48(("Transações"))
    n_r51(("Vantagens e Trocas"))
    n_r54(("Avisos ao vivo"))
    n_r57(("Dados de Usuários"))
    n_r60(("Dados de Transações"))
    n_r63(("Dados de Vantagens"))
    n_r66(("Notificação"))
    n_r70(("E-mails dos usuários"))
  end
  n_r17(("API Autenticação"))
  n_r20(("API Cadastros"))
  n_r23(("API Moedas"))
  n_r26(("API Vantagens"))
  n_r29(("WebSocket (avisos)"))
  n_r75(("SMTP"))
  n_r77["«externo (opcional)»<br/>Servidor de E-mail"]
  n_r80(("JDBC"))
  n_r82[("«H2 / SGBD relacional»<br/>Banco de Dados")]
  n_r84["Regras de negócio (enunciado):<br/>• Gestão de Moedas: envio com justificativa<br/>obrigatória, cota semestral de 1.000 moedas<br/>acumulável (HU05/HU06), repasse entre alunos<br/>(HU13) e o resumo do admin (HU14)<br/>• Gestão de Vantagens e Trocas: resgate, débito<br/>das carteiras e cupom com código (HU09/HU10);<br/>as fotos ficam em disco (HU08)<br/>• Notificação: e-mails ao aluno e ao professor a<br/>cada envio (HU07) e do cupom ao aluno e à<br/>empresa (HU10), e avisos ao vivo no app<br/>(WebSocket); o SMTP é opcional<br/>• Setas tracejadas: Moedas e Trocas consultam<br/>saldos e contas em Gestão de Usuários"]:::nota
  n_r5 --> n_r17
  n_r17 --> n_r7
  n_r5 --> n_r20
  n_r20 --> n_r9
  n_r5 --> n_r23
  n_r23 --> n_r11
  n_r5 --> n_r26
  n_r26 --> n_r13
  n_r5 --> n_r29
  n_r29 --> n_r15
  n_r7 --> n_r42
  n_r42 --> n_r32
  n_r9 --> n_r45
  n_r45 --> n_r32
  n_r11 --> n_r48
  n_r48 --> n_r34
  n_r13 --> n_r51
  n_r51 --> n_r36
  n_r15 --> n_r54
  n_r54 --> n_r38
  n_r32 --> n_r57
  n_r57 --> n_r40
  n_r34 --> n_r60
  n_r60 --> n_r40
  n_r36 --> n_r63
  n_r63 --> n_r40
  n_r34 --> n_r66
  n_r36 --> n_r66
  n_r66 --> n_r38
  n_r40 --> n_r70
  n_r70 --> n_r38
  n_r34 -.-> n_r32
  n_r36 -.-> n_r32
  n_r38 --> n_r75
  n_r75 --> n_r77
  n_r40 --> n_r80
  n_r80 --> n_r82
  classDef nota fill:#3f25c9,stroke:#6a4cff,color:#fbf9fa
```
