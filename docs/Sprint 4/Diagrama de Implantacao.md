# Diagrama de Implantação

Sprint 4 (Lab05S02) · a partir de `pom.xml`, `application.properties` e `vite.config.ts`.

```mermaid
---
title: Egon — implantação
---
%%{init: {'theme': 'base', 'themeVariables': {'primaryColor': '#161415', 'primaryTextColor': '#fbf9fa', 'primaryBorderColor': '#6a4cff', 'secondaryColor': '#3f25c9', 'tertiaryColor': '#161415', 'lineColor': '#6a4cff', 'textColor': '#6a4cff', 'edgeLabelBackground': '#161415', 'clusterBkg': 'transparent', 'clusterBorder': '#6a4cff', 'titleColor': '#6a4cff', 'noteBkgColor': '#3f25c9', 'noteTextColor': '#fbf9fa', 'noteBorderColor': '#6a4cff'}, 'themeCSS': '.flowchart-link{stroke-width:1.75px}.cluster rect{rx:6px;ry:6px}.edgeLabel p{padding:2px 6px}', 'flowchart': {'curve': 'linear', 'nodeSpacing': 60, 'rankSpacing': 70, 'padding': 14, 'diagramPadding': 16}}}%%
flowchart LR
  subgraph PC["«device» Computador do usuário"]
    subgraph NAV["«executionEnvironment» Navegador"]
      SPA["«artifact»<br/>SPA React<br/>(em execução)"]
    end
  end

  subgraph SRV["«device» Servidor"]
    subgraph WEB["«executionEnvironment» Node.js / Vite (dev ou preview)"]
      DIST["«artifact»<br/>build da SPA<br/>(frontend/dist)"]
      PROXY["proxy /api<br/>(ws: true)"]
    end
    subgraph JVM["«executionEnvironment» JVM 21 / Spring Boot 4.1"]
      JAR["«artifact»<br/>api-0.0.1-SNAPSHOT.jar<br/>REST · WebSocket /ws/notificacoes<br/>@Scheduled (cota semestral, expiração)<br/>e-mail assíncrono (@Async)"]
      MOTOR["«component»<br/>motor H2 embutido<br/>(no mesmo processo)"]
    end
    subgraph DISCO["«executionEnvironment» Sistema de arquivos"]
      H2[("«artifact»<br/>arquivo do banco<br/>./data/egon4.mv.db")]
      FOTOS["«artifact»<br/>pasta de fotos<br/>data/fotos"]
    end
  end

  SMTP["«device» «external»<br/>Servidor SMTP<br/>(opcional: spring.mail.host)"]

  DIST -. "carregada pelo navegador" .-> SPA
  SPA -- "HTTP/JSON (REST) em /api" --> PROXY
  SPA -- "WebSocket /api/ws/notificacoes" --> PROXY
  PROXY -- "HTTP e WebSocket para localhost:8080<br/>(retira o prefixo /api)" --> JAR
  JAR -- "JDBC em processo" --> MOTOR
  MOTOR -- "lê e grava" --> H2
  JAR -- "sistema de arquivos" --> FOTOS
  JAR -- "SMTP" --> SMTP

  NOTA["«note»<br/>O backend não habilita CORS: o navegador só fala com o<br/>servidor do Vite (npm run dev ou npm run preview), que<br/>serve a SPA e repassa /api, inclusive o WebSocket (ws: true),<br/>para localhost:8080, retirando o prefixo /api."]:::nota
  NOTA -.- PROXY
  classDef nota fill:#3f25c9,stroke:#6a4cff,color:#fbf9fa
```
