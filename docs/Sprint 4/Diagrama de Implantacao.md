# Diagrama de Implantação

Versão: Sprint 4 (Lab05S02). Feito a partir do código da `main`: `backend/pom.xml` (Java 21, Spring Boot 4.1, artefato `api-0.0.1-SNAPSHOT`), `application.properties` (H2 em arquivo, pasta de fotos, SMTP opcional), `WebSocketConfig` e `frontend/vite.config.ts` (proxy).

```mermaid
---
title: Egon — implantação
---
%%{init: {'theme':'base','themeVariables':{'primaryColor':'#161415','primaryTextColor':'#fbf9fa','primaryBorderColor':'#6a4cff','secondaryColor':'#3f25c9','tertiaryColor':'#161415','lineColor':'#6a4cff','textColor':'#6a4cff','edgeLabelBackground':'#161415','clusterBkg':'transparent','clusterBorder':'#6a4cff','titleColor':'#6a4cff'}}}%%
flowchart LR
  subgraph PC["«device» Computador do usuário"]
    subgraph NAV["«executionEnvironment» Navegador"]
      SPA["«artifact»<br/>SPA React<br/>(build do Vite)"]
    end
  end

  subgraph SRV["«device» Servidor"]
    subgraph JVM["«executionEnvironment» JVM 21 / Spring Boot 4.1"]
      JAR["«artifact»<br/>api-0.0.1-SNAPSHOT.jar<br/>REST · WebSocket /ws/notificacoes<br/>@Scheduled (cota semestral, expiração)<br/>e-mail assíncrono (@Async)"]
    end
    subgraph DISCO["«executionEnvironment» Sistema de arquivos"]
      H2[("«database»<br/>H2 em arquivo<br/>./data/egon3")]
      FOTOS["«artifact»<br/>pasta de fotos<br/>data/fotos"]
    end
  end

  SMTP["«device» Servidor SMTP<br/>(externo, opcional:<br/>spring.mail.host)"]

  SPA -- "HTTP/JSON (REST)" --> JAR
  SPA -- "WebSocket (avisos ao vivo)" --> JAR
  JAR -- "JDBC" --> H2
  JAR -- "sistema de arquivos" --> FOTOS
  JAR -- "SMTP" --> SMTP

  NOTA["«note»<br/>Em desenvolvimento o Vite serve a SPA e o proxy<br/>repassa /api (inclusive o WebSocket, ws: true)<br/>para localhost:8080, retirando o prefixo /api."]:::nota
  NOTA -.- SPA
  classDef nota fill:#3f25c9,stroke:#6a4cff,color:#fbf9fa
```
