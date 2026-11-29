# Egon

Sistema de moeda estudantil. Professores reconhecem o mérito dos alunos com Egos, a moeda do sistema, e os alunos trocam o saldo por vantagens de empresas parceiras.

| Pasta | O que tem |
| :--- | :--- |
| `backend/` | API REST em Java 21 com Spring Boot 4.1, JPA e H2 (banco em arquivo, em `backend/data/`) |
| `frontend/` | Landing page e telas do sistema em React, TypeScript e Vite |
| `docs/` | Histórias de usuário, diagramas e especificações, uma pasta por sprint ([índice abaixo](#documentação)) |

## Como rodar

Pré-requisitos: JDK 21 e Node 22.22 ou mais recente. O Lombok não compila no Java 27. Se o `java` padrão for mais novo, aponte o `JAVA_HOME` para o JDK 21 antes de rodar o `mvnw`; se ele não tiver permissão de execução, use `sh mvnw`.

API em `http://localhost:8080`, com o modo dev (login sem senha pelo código Konami, só para testar):

```bash
cd backend && ./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

Sem `-Dspring-boot.run.profiles=dev`, a API sobe sem o modo dev, que é como deve rodar fora da máquina de quem desenvolve. No Windows sem Git Bash, use `mvnw.cmd` dentro de `backend`. O banco fica em `backend/data/egon3` e é criado na primeira subida com três instituições, oito cursos, quatro professores e o admin.

Front-end em `http://localhost:5173`. A API, inclusive o WebSocket dos avisos, fica atrás do prefixo `/api`:

```bash
cd frontend && npm install && npm run dev
```

O backend não habilita CORS. O navegador sempre passa pelo proxy do Vite (`npm run dev` ou `npm run preview`), como mostra o [diagrama de implantação](docs/Sprint%204/Diagrama%20de%20Implantacao.md).

### Contas de teste

| Perfil | Login | Senha |
| :--- | :--- | :--- |
| Admin | `admin` | `admin12345` (em produção, `EGON_ADMIN_SENHA`) |
| Professor | `helena.duarte` e `ricardo.moraes` (Universidade Horizonte), `beatriz.campos` (Vale Verde), `marcelo.tavares` (Aurora) | `professor123` |
| Aluno e empresa | os que você cadastrar em `/cadastro` e `/empresa/cadastro` | a do cadastro |

Com a API em dev, digite ↑ ↑ ↓ ↓ ← → ← → B A na tela de login, fora dos campos. Aparece a lista de todas as contas, e dá para entrar em qualquer uma com um clique.

### Telas

| Caminho | Tela |
| :--- | :--- |
| `/` | Landing page |
| `/entrar` | Login dos quatro perfis (HU01) |
| `/cadastro`, `/empresa/cadastro` | Cadastro público de aluno (HU02) e de empresa (HU03) |
| `/painel` | Painel do perfil logado. Aluno: saldo, extrato, repasse, catálogo e cupons. Professor: envio, pedidos de repasse, cota, regras e extrato. Empresa: conferir cupom, resgates e vantagens. Admin: onde estão os Egos. `/painel?cupom=…` é o link do QR code |
| `/admin/instituicoes`, `/admin/cursos`, `/admin/professores`, `/admin/alunos`, `/admin/empresas`, `/admin/admins` | Gestão do admin |

As 14 histórias de usuário estão implementadas ([HU01 a HU14](docs/Sprint%203/Historias%20de%20Usuario.md)).

### Testes

```bash
cd backend && ./mvnw test
```

```bash
cd frontend && npm run build && npm run lint
```

## Documentação

Cada sprint tem a sua pasta em `docs/`. A **Sprint 3** traz o modelo que acompanha o código da `main`. A **Sprint 4** traz o que muda com a Release 3 (padrões GoF). As Sprints 1 e 2 guardam as versões anteriores, como foram entregues.

Os diagramas são arquivos `.md` com Mermaid, na paleta do site, e o GitHub os renderiza direto. Ao lado de cada um ficam o PNG (com o draw.io embutido) e o `.drawio` da versão entregue.

### Sprint 4: Lab05, Release 3

Três funcionalidades com padrões GoF: **2.1** configurações centralizadas (Singleton), **2.3** ciclo de vida do resgate (State) e **2.5** benefícios adicionais combináveis (Decorator).

| Entrega | Artefatos |
| :--- | :--- |
| Lab05S01 | [Escolhas](docs/Sprint%204/ESCOLHAS.md) · [Padrões de Projeto](docs/Sprint%204/Padroes%20de%20Projeto.md) (problema, responsabilidades, justificativa e integração) · Diagramas de Estados: [Configurações](docs/Sprint%204/Diagramas%20de%20Estados/01%20-%20Configuracoes%20do%20sistema.md), [Resgate](docs/Sprint%204/Diagramas%20de%20Estados/02%20-%20Resgate.md), [Oferta de vantagem](docs/Sprint%204/Diagramas%20de%20Estados/03%20-%20Oferta%20de%20vantagem.md) · Diagramas de Atividades: [Atualizar configurações](docs/Sprint%204/Diagramas%20de%20Atividades/01%20-%20Atualizar%20configuracoes.md), [Ciclo do resgate](docs/Sprint%204/Diagramas%20de%20Atividades/02%20-%20Ciclo%20do%20resgate.md), [Composição de benefícios](docs/Sprint%204/Diagramas%20de%20Atividades/03%20-%20Composicao%20de%20beneficios.md) |
| Lab05S02 | [Diagrama de Implantação](docs/Sprint%204/Diagrama%20de%20Implantacao.md) · [Diagrama de Classes](docs/Sprint%204/Diagrama%20de%20Classes.md) (os padrões e a integração MVC) · [Especificação Técnica](docs/Sprint%204/Especificacao%20Tecnica.md) (responsabilidades, colaborações, decisões, integração, critérios de aceite e cronograma) |
| Lab05S03 | Implementação das três funcionalidades, validada pelos critérios de aceite da especificação |

### Sprint 3: Lab04, modelo vigente

| Artefato | Conteúdo |
| :--- | :--- |
| [Histórias de Usuário](docs/Sprint%203/Historias%20de%20Usuario.md) | HU01 a HU14 e a matriz de rastreabilidade com os 14 casos de uso |
| [Casos de Uso](docs/Sprint%203/Casos%20de%20Uso.md) | Aluno, Professor, Empresa e Admin |
| [Diagrama de Classes](docs/Sprint%203/Diagrama%20de%20Classes.md) | Entidades de domínio, enums de tipo e de status |
| [Componentes](docs/Sprint%203/Diagrama%20de%20Componentes.md) ([reduzido](docs/Sprint%203/diagrama-de-componentes-reduzido.md)) | Telas, controllers e WebSocket, services, repositórios, banco, e-mail e fotos |
| [MER](docs/Sprint%203/Mer.drawio.md) e [Relacional](docs/Sprint%203/DiagramaRelacional.md) | As 14 tabelas que o código cria |
| [Modelo de Dados](docs/Sprint%203/Modelo%20de%20Dados.md) | Divergências entre diagramas e código e a decisão de cada uma; endpoints e formato dos avisos ao vivo |
| [Diagramas de Sequência](docs/Sprint%203/Diagramas%20de%20Sequencia/README.md) | Um por caso de uso |

Implementado nesta sprint: os e-mails de moedas (HU07) e os do cupom (HU10), cada um com o seu template, além do aviso no app.

### Sprint 2: Lab03S02

[Componentes](docs/Sprint%202/Diagrama%20de%20Componentes.md) ([reduzido](docs/Sprint%202/diagrama-de-componentes-reduzido.md)) · [MER](docs/Sprint%202/Mer.drawio.md) · [Relacional](docs/Sprint%202/DiagramaRelacional.md) · [Modelo de Dados](docs/Sprint%202/Modelo%20de%20Dados.md) (a reconciliação dos diagramas com as histórias). Implementados: CRUD de aluno e de empresa (HU02, HU03); professores, cota, envio de Egos, aviso ao vivo e extratos (HU04 a HU07, HU11, HU12). Depois, na rodada 2, entraram o login, a gestão do admin, as vantagens com foto e o repasse entre alunos (HU01, HU08, HU13, HU14).

### Sprint 1: Lab03S01

[Histórias de Usuário](docs/Sprint%201/Historias%20de%20Usuario.md) · [Casos de Uso](docs/Sprint%201/Casos%20de%20Uso.md) · [Diagrama de Classes](docs/Sprint%201/Diagrama%20de%20Classes.md)

### Design e processo

- [DESIGN.md](DESIGN.md) e [PRODUCT.md](PRODUCT.md): sistema visual e público do produto, que a ferramenta de design lê na raiz.
- [docs/superpowers](docs/superpowers): specs e planos de cada entrega, com as decisões tomadas.
