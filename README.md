<p align="center">
  <img src="docs/readme/banner.png" alt="Egon: seu esforço em aula vira Ego." width="100%">
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Java-21-6a4cff?style=flat-square&logo=openjdk&logoColor=white&labelColor=161415" alt="Java 21">
  <img src="https://img.shields.io/badge/Spring_Boot-4.1-6a4cff?style=flat-square&logo=springboot&logoColor=white&labelColor=161415" alt="Spring Boot 4.1">
  <img src="https://img.shields.io/badge/React-TypeScript-6a4cff?style=flat-square&logo=react&logoColor=white&labelColor=161415" alt="React e TypeScript">
  <img src="https://img.shields.io/badge/Vite-front-6a4cff?style=flat-square&logo=vite&logoColor=white&labelColor=161415" alt="Vite">
  <img src="https://img.shields.io/badge/H2-banco_em_arquivo-6a4cff?style=flat-square&logo=databricks&logoColor=white&labelColor=161415" alt="H2">
  <img src="https://img.shields.io/badge/diagramas-Mermaid-6a4cff?style=flat-square&logo=mermaid&logoColor=white&labelColor=161415" alt="Mermaid">
</p>

Sistema de moeda estudantil. Professores dão Egos aos alunos pelo mérito, e os alunos trocam o saldo por vantagens de empresas parceiras.

<p align="center">
  <img src="docs/readme/demo.gif" alt="A professora envia 150 Egos para a aluna, que vê o saldo chegar ao vivo e troca por um desconto, recebendo o cupom com QR." width="100%">
  <br><sub>A professora envia Egos, a aluna vê o saldo chegar ao vivo e troca por um desconto. Dados fictícios.</sub>
</p>

## <img src="docs/readme/icones/stack.svg" height="26" align="top"> O que tem aqui

| | Pasta | O quê |
| :---: | :--- | :--- |
| <img src="docs/readme/icones/moeda.svg" width="22"> | `backend/` | API em Java 21 e Spring Boot 4.1, com banco H2 em arquivo |
| <img src="docs/readme/icones/empresa.svg" width="22"> | `frontend/` | Telas em React, TypeScript e Vite |
| <img src="docs/readme/icones/docs.svg" width="22"> | `docs/` | Histórias de usuário, diagramas e especificações, uma pasta por sprint |

## <img src="docs/readme/icones/rodar.svg" height="26" align="top"> Como rodar

Você precisa do JDK 21 e do Node 22.22 ou mais recente.

```bash
cd backend && ./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

```bash
cd frontend && npm install && npm run dev
```

Abra `http://localhost:5173`. O front fala com a API (`localhost:8080`) pelo proxy `/api` do Vite. Com o perfil `dev`, digitar ↑ ↑ ↓ ↓ ← → ← → B A na tela de login mostra todas as contas para entrar com um clique.

## <img src="docs/readme/icones/contas.svg" height="26" align="top"> Contas

| | Perfil | Login | Senha |
| :---: | :--- | :--- | :--- |
| <img src="docs/readme/icones/admin.svg" width="22"> | Admin | `admin` | `admin12345` |
| <img src="docs/readme/icones/professor.svg" width="22"> | Professor | `helena.duarte` (e outros três) | `professor123` |
| <img src="docs/readme/icones/aluno.svg" width="22"> | Aluno | cadastre em `/cadastro` | a do cadastro |
| <img src="docs/readme/icones/empresa.svg" width="22"> | Empresa | cadastre em `/empresa/cadastro` | a do cadastro |

## <img src="docs/readme/icones/testes.svg" height="26" align="top"> Testes

```bash
cd backend && ./mvnw test
```

```bash
cd frontend && npm run build && npm run lint
```

## <img src="docs/readme/icones/docs.svg" height="26" align="top"> Documentação

Os diagramas são Mermaid, e o GitHub mostra cada um direto no `.md`. Ao lado de cada diagrama fica o PNG da versão entregue.

| | Sprint | Documentos |
| :---: | :--- | :--- |
| <img src="docs/readme/icones/sprint.svg" width="22"> | **Sprint 4** · Lab05, padrões GoF | **S01:** [escolhas](docs/Sprint%204/ESCOLHAS.md), [padrões de projeto](docs/Sprint%204/Padroes%20de%20Projeto.md), diagramas de [estados](docs/Sprint%204/Diagramas%20de%20Estados) e de [atividades](docs/Sprint%204/Diagramas%20de%20Atividades)<br>**S02:** [implantação](docs/Sprint%204/Diagrama%20de%20Implantacao.md), [classes](docs/Sprint%204/Diagrama%20de%20Classes.md) e [especificação técnica](docs/Sprint%204/Especificacao%20Tecnica.md) |
| <img src="docs/readme/icones/sprint.svg" width="22"> | **Sprint 3** · Lab04, modelo vigente | [Histórias de usuário](docs/Sprint%203/Historias%20de%20Usuario.md), [casos de uso](docs/Sprint%203/Casos%20de%20Uso.md), [classes](docs/Sprint%203/Diagrama%20de%20Classes.md), [componentes](docs/Sprint%203/Diagrama%20de%20Componentes.md), [MER](docs/Sprint%203/Mer.drawio.md), [relacional](docs/Sprint%203/DiagramaRelacional.md), [sequências](docs/Sprint%203/Diagramas%20de%20Sequencia/README.md) e [modelo de dados](docs/Sprint%203/Modelo%20de%20Dados.md) (endpoints e decisões) |
| <img src="docs/readme/icones/sprint.svg" width="22"> | **Sprint 2** · Lab03S02 | [Componentes](docs/Sprint%202/Diagrama%20de%20Componentes.md), [MER](docs/Sprint%202/Mer.drawio.md), [relacional](docs/Sprint%202/DiagramaRelacional.md) e [modelo de dados](docs/Sprint%202/Modelo%20de%20Dados.md) |
| <img src="docs/readme/icones/sprint.svg" width="22"> | **Sprint 1** · Lab03S01 | [Histórias de usuário](docs/Sprint%201/Historias%20de%20Usuario.md), [casos de uso](docs/Sprint%201/Casos%20de%20Uso.md) e [classes](docs/Sprint%201/Diagrama%20de%20Classes.md) |

O sistema visual está em [DESIGN.md](DESIGN.md), e as specs e os planos de cada entrega estão em [docs/superpowers](docs/superpowers).

<sub>Ícones: [Phosphor](https://phosphoricons.com) (MIT), os mesmos do site.</sub>
