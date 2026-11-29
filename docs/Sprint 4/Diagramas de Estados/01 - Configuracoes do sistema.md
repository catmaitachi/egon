# Diagrama de Estados — ConfiguracaoSistema (2.1)

Versão: Sprint 4 (Lab05S01). Transcrito de `Diagramas de Estados.drawio`, página "2.1 - ConfiguracaoSistema".

```mermaid
---
title: stm ConfiguracaoSistema
---
%%{init: {'theme':'base','themeVariables':{'primaryColor':'#161415','primaryTextColor':'#fbf9fa','primaryBorderColor':'#6a4cff','secondaryColor':'#3f25c9','tertiaryColor':'#161415','lineColor':'#6a4cff','textColor':'#6a4cff','stateLabelColor':'#fbf9fa','transitionLabelColor':'#6a4cff','stateBkg':'#161415','compositeBackground':'transparent','compositeTitleBackground':'#161415','altBackground':'#161415','edgeLabelBackground':'#161415','noteBkgColor':'#3f25c9','noteTextColor':'#fbf9fa','noteBorderColor':'#6a4cff','specialStateColor':'#6a4cff','innerEndBackground':'#6a4cff'}}}%%
stateDiagram-v2
  direction LR
  state "Carregando" as Carregando
  Carregando : entry / lê ParametrosSistema
  Carregando : (cria a linha com os padrões
  Carregando : se ainda não existir)
  state c1 <<choice>>
  state "Vigente" as Vigente
  Vigente : do / atende consultas em memória
  Vigente : consultar(chave) / devolve o valor
  Vigente : atualizar [perfil ≠ ADMIN] / recusa (403)
  state "Validando" as Validando
  Validando : entry / confere tipos e faixas
  state "Gravando" as Gravando
  Gravando : entry / grava ParametrosSistema
  Gravando : (leitores ainda veem os valores antigos)

  [*] --> Carregando : subida da aplicação<br/>/ contêiner cria o bean
  Carregando --> c1
  c1 --> Vigente : [leitura ok]
  c1 --> [*] : [falha no banco]<br/>/ aplicação não sobe
  Vigente --> [*] : encerramento da aplicação
  Vigente --> Validando : atualizar(valores)<br/>[perfil = ADMIN]
  Validando --> Gravando : [válidos]
  Validando --> Vigente : [inválidos] / recusa (400)
  Gravando --> Vigente : rollback<br/>/ mantém os valores anteriores
  Gravando --> Vigente : commit / troca a referência<br/>em memória (volatile)
```
