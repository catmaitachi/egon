# Egon

Sistema de moeda estudantil. Professores dão Egos aos alunos pelo mérito, e os alunos trocam o saldo por vantagens de empresas parceiras.

- `backend/`: API em Java 21 e Spring Boot 4.1, com banco H2 em arquivo.
- `frontend/`: telas em React, TypeScript e Vite.
- `docs/`: histórias de usuário, diagramas e especificações, uma pasta por sprint.

## Como rodar

Você precisa do JDK 21 e do Node 22.22 ou mais recente.

```bash
cd backend && ./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

```bash
cd frontend && npm install && npm run dev
```

Abra `http://localhost:5173`. O front fala com a API (`localhost:8080`) pelo proxy `/api` do Vite. Com o perfil `dev`, digitar ↑ ↑ ↓ ↓ ← → ← → B A na tela de login mostra todas as contas para entrar com um clique.

| Perfil | Login | Senha |
| :--- | :--- | :--- |
| Admin | `admin` | `admin12345` |
| Professor | `helena.duarte` (e outros três) | `professor123` |
| Aluno e empresa | cadastre em `/cadastro` e `/empresa/cadastro` | a do cadastro |

Testes: `cd backend && ./mvnw test` e `cd frontend && npm run build && npm run lint`.

## Documentação

Os diagramas são Mermaid, e o GitHub mostra cada um direto no `.md`. Ao lado de cada diagrama fica o PNG da versão entregue.

**Sprint 4: Lab05, padrões GoF**
- Lab05S01: [escolhas](docs/Sprint%204/ESCOLHAS.md), [padrões de projeto](docs/Sprint%204/Padroes%20de%20Projeto.md), diagramas de [estados](docs/Sprint%204/Diagramas%20de%20Estados) e de [atividades](docs/Sprint%204/Diagramas%20de%20Atividades)
- Lab05S02: [implantação](docs/Sprint%204/Diagrama%20de%20Implantacao.md), [classes](docs/Sprint%204/Diagrama%20de%20Classes.md) e [especificação técnica](docs/Sprint%204/Especificacao%20Tecnica.md)

**Sprint 3: Lab04, modelo vigente**
- [Histórias de usuário](docs/Sprint%203/Historias%20de%20Usuario.md), [casos de uso](docs/Sprint%203/Casos%20de%20Uso.md), [classes](docs/Sprint%203/Diagrama%20de%20Classes.md), [componentes](docs/Sprint%203/Diagrama%20de%20Componentes.md), [MER](docs/Sprint%203/Mer.drawio.md), [relacional](docs/Sprint%203/DiagramaRelacional.md), [sequências](docs/Sprint%203/Diagramas%20de%20Sequencia/README.md) e [modelo de dados](docs/Sprint%203/Modelo%20de%20Dados.md) (endpoints e decisões)

**Sprint 2: Lab03S02**
- [Componentes](docs/Sprint%202/Diagrama%20de%20Componentes.md), [MER](docs/Sprint%202/Mer.drawio.md), [relacional](docs/Sprint%202/DiagramaRelacional.md) e [modelo de dados](docs/Sprint%202/Modelo%20de%20Dados.md)

**Sprint 1: Lab03S01**
- [Histórias de usuário](docs/Sprint%201/Historias%20de%20Usuario.md), [casos de uso](docs/Sprint%201/Casos%20de%20Uso.md) e [classes](docs/Sprint%201/Diagrama%20de%20Classes.md)

O sistema visual está em [DESIGN.md](DESIGN.md), e as specs e os planos de cada entrega estão em [docs/superpowers](docs/superpowers).
