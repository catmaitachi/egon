# Diagrama de Atividades — Composição de benefícios (2.5)

Sprint 4 (Lab05S01) · página "2.5 - Benefícios adicionais" de `Diagramas de Atividades.drawio`. Renomeado: "Gravar BeneficioAdicional" → "Gravar BeneficioCadastrado".

```mermaid
---
title: act Composição de benefícios
---
%%{init: {'theme': 'base', 'themeVariables': {'primaryColor': '#161415', 'primaryTextColor': '#fbf9fa', 'primaryBorderColor': '#6a4cff', 'secondaryColor': '#3f25c9', 'tertiaryColor': '#161415', 'lineColor': '#6a4cff', 'textColor': '#6a4cff', 'edgeLabelBackground': '#161415', 'clusterBkg': 'transparent', 'clusterBorder': '#6a4cff', 'titleColor': '#6a4cff', 'noteBkgColor': '#3f25c9', 'noteTextColor': '#fbf9fa', 'noteBorderColor': '#6a4cff'}, 'themeCSS': '.flowchart-link{stroke-width:1.75px}.cluster rect{rx:6px;ry:6px}.edgeLabel p{padding:2px 6px}', 'flowchart': {'curve': 'linear', 'nodeSpacing': 60, 'rankSpacing': 70, 'padding': 14, 'diagramPadding': 16}}}%%
flowchart TD
  subgraph L1["Empresa parceira"]
    i((" ")):::ini
    abrir["Abrir a vantagem<br/>no painel"]
    m1{" "}
    esc["Escolher o benefício<br/>e os parâmetros"]
    nf["Ver #quot;vantagem não<br/>encontrada#quot;"]
    fnf(((" "))):::fim
    aj["Ver o limite<br/>e ajustar"]
    d3{" "}
  end
  subgraph L2["Sistema (VantagemService, MontadorDeOferta)"]
    dono["Verificar se a vantagem<br/>é da empresa"]
    d1{" "}
    lim["Consultar os limites em<br/>ConfiguracaoSistema (2.1)"]
    d2{" "}
    grav["Gravar BeneficioCadastrado"]
    mont["Montar a cadeia: VantagemBase<br/>envolvida pelos decorators,<br/>na ordem cadastrada"]
    pub["Publicar no catálogo com custo<br/>efetivo e lista de benefícios"]
    d4{" "}
    red["Cobrar o custo<br/>reduzido (bônus)"]
    norm["Cobrar o custo<br/>cadastrado"]
    m2{" "}
    emit["Emitir o cupom e aguardar a<br/>confirmação da empresa (2.3)"]
    cad["Executar aoConfirmarUso<br/>em cada decorator da cadeia"]
    d5{" "}
    m3{" "}
    fim(((" "))):::fim
  end
  subgraph L3["Aluno"]
    ver["Ver o catálogo<br/>com os benefícios"]
    res["Resgatar a vantagem"]
    cash["Receber Egos de volta<br/>(CashbackMoedas)"]
  end

  i --> abrir --> m1 --> esc --> dono --> d1
  d1 -->|"[não]"| nf --> fnf
  d1 -->|"[sim]"| lim --> d2
  d2 -->|"[excede o limite]"| aj --> m1
  d2 -->|"[dentro do limite]"| grav --> d3
  d3 -->|"[adicionar outro]"| m1
  d3 -->|"[não]"| mont --> pub --> ver --> res --> d4
  d4 -->|"[data comemorativa<br/>e tem bônus]"| red --> m2
  d4 -->|"[senão]"| norm --> m2
  m2 --> emit
  emit -->|"[empresa confirmou o uso]"| cad --> d5
  d5 -->|"[tem CashbackMoedas]<br/>/ credita os Egos"| cash --> m3
  d5 -->|"[senão]"| m3
  m3 --> fim
  classDef ini fill:#6a4cff,stroke:#6a4cff,color:#6a4cff
  classDef fim fill:#161415,stroke:#6a4cff,stroke-width:3px,color:#fbf9fa
  classDef barra fill:#6a4cff,stroke:#6a4cff,color:#6a4cff
  classDef no fill:#161415,stroke:#6a4cff
```
