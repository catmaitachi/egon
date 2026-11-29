# Documentação

Artefatos de engenharia de software do **Egon**, o Sistema de Moeda Estudantil. Para rodar a aplicação, veja o [README da raiz](../README.md).

**As versões vigentes estão na [Sprint 3](#sprint-3) e na [Sprint 4](#sprint-4-lab05)**: a Sprint 3 traz os diagramas, as histórias de usuário e o modelo de dados que acompanham o código da `main`, e a Sprint 4 traz o que muda com a Release 3 (padrões GoF). As pastas da Sprint 1 e da Sprint 2 guardam as versões anteriores dos modelos, como foram entregues. As divergências que existiam e a decisão tomada em cada uma estão no [Modelo de Dados da Sprint 3](Sprint%203/Modelo%20de%20Dados.md). **Diagramas em Mermaid:** cada diagrama é um `.md` com um bloco Mermaid na paleta do site (fundo `#161415`, texto `#fbf9fa`, destaque `#6a4cff`), que o GitHub renderiza direto e que se edita como texto. Os PNGs (com o draw.io embutido) e os `.drawio` continuam ao lado, como registro da versão entregue em cada sprint. O `init` de cada tipo de diagrama está no [design da migração](superpowers/specs/2026-11-29-lab05s02-mermaid-design.md).

## Sprint 1 (Lab03S01)

1. **[Histórias de Usuário](Sprint%201/Historias%20de%20Usuario.md)**
   - Especificação no padrão *Eu como... quero... para...*, com cenários para cada fluxo e perfil.
   - Matriz de rastreabilidade entre histórias, casos de uso e classes.

2. **[Diagrama de Casos de Uso](Sprint%201/Casos%20de%20Uso.md)**
   - Interações dos atores (Aluno, Professor, Empresa) com o sistema.

3. **[Diagrama de Classes](Sprint%201/Diagrama%20de%20Classes.md)**
   - Entidades de domínio: `Usuario` (abstrata), `Aluno`, `Professor`, `Empresa`, `Instituicao`, `Curso`, `CotaSemestral`, `Transacao`, `Vantagem` (com o enum `TipoVantagem`), `Troca`, `Cupom` e `Notificacao`.

## Sprint 2 (Lab03S02)

1. **[Diagrama de Componentes](Sprint%202/Diagrama%20de%20Componentes.md)**
   - Front-end (telas de login, cadastro, gestão e painéis), back-end em camadas (controllers, services, repositories), banco relacional e a pasta de fotos em disco local. O aviso no app por WebSocket e as telas novas ainda não foram desenhados: as mudanças pendentes estão no Modelo de Dados.
   - Há também uma [versão reduzida](Sprint%202/diagrama-de-componentes-reduzido.md), mais abstrata (View, Controller e Model em blocos de gestão), para leitura rápida.

2. **[Modelo Entidade-Relacionamento](Sprint%202/Mer.drawio.md)**
   - Modelo conceitual.

3. **[Diagrama Relacional](Sprint%202/DiagramaRelacional.md)**
   - Tabelas, chaves e tipos.

4. **[Modelo de Dados](Sprint%202/Modelo%20de%20Dados.md)**
   - Reconciliação dos diagramas com as histórias de usuário: as divergências encontradas e a decisão de cada uma, o esquema relacional, o que já está implementado, o que mudou em cada imagem e o que ainda falta redesenhar.

5. **Implementação: CRUD de aluno e de empresa parceira**
   - API REST em `backend/` (Spring Boot, JPA, H2) e telas em `frontend/` (React, Vite): cadastro público de aluno e de empresa (HU02, HU03) e telas de listagem, edição e exclusão.

6. **Implementação: moedas, extratos e aviso ao vivo**
   - Professores pré-cadastrados (HU04), cota semestral (HU05), envio de Egos com motivo obrigatório (HU06), aviso no app ao vivo por WebSocket para o aluno e o professor (HU07) e extratos do aluno e do professor (HU11, HU12).
   - Sem login (HU01): a tela Entrar escolhe o perfil sem senha. Endpoints, formato dos avisos e decisões em [Modelo de Dados](Sprint%202/Modelo%20de%20Dados.md).

## Rodada 2

- Login para aluno, professor, empresa e admin (HU01), admin com os cadastros (HU04, HU14), vantagens com foto (HU08), moeda por professor com repasse entre alunos (HU13), ids UUID e dashboards em bento. As decisões estão nas linhas 19 a 30 do [Modelo de Dados](Sprint%202/Modelo%20de%20Dados.md).

## Sprint 3

Versões vigentes, refeitas a partir do código (decisão na linha 39 do Modelo de Dados).

1. **[Histórias de Usuário](Sprint%203/Historias%20de%20Usuario.md)**: HU01 a HU14, com a HU07 e a HU10 por e-mail e no app e a matriz de rastreabilidade ligada aos 14 casos de uso.
2. **[Diagrama de Casos de Uso](Sprint%203/Casos%20de%20Uso.md)**: Aluno, Professor, Empresa e Admin, com os casos de repasse, conferência de cupom e administração.
3. **[Diagrama de Classes](Sprint%203/Diagrama%20de%20Classes.md)**: `Usuario` (abstrata), `Aluno`, `Professor`, `Empresa`, `Admin`, `Instituicao`, `Curso`, `CotaSemestral`, `Transacao`, `Carteira`, `Transferencia`, `RegrasMoeda`, `Vantagem`, `Troca`, `TrocaDebito`, `Cupom` e os enums de tipo e status.
4. **[Diagrama de Componentes](Sprint%203/Diagrama%20de%20Componentes.md)** e a [versão reduzida](Sprint%203/diagrama-de-componentes-reduzido.md): telas, controllers e WebSocket, services, repositórios, banco, servidor de e-mail e pasta de fotos.
5. **[MER](Sprint%203/Mer.drawio.md)** e **[Diagrama Relacional](Sprint%203/DiagramaRelacional.md)**: as 14 tabelas que o código cria, com chaves, tipos e restrições.
6. **[Modelo de Dados](Sprint%203/Modelo%20de%20Dados.md)**: divergências e decisões, esquema relacional, o que está implementado e a lista dos diagramas.
7. **[Diagramas de Sequência](Sprint%203/Diagramas%20de%20Sequencia/README.md)**: um por caso de uso, no padrão dos slides da disciplina.
8. **Implementação: e-mails de moedas (HU07)**: a cada envio, um e-mail ao aluno (moedas recebidas) e outro ao professor (envio confirmado), cada um com o seu template, além do aviso no app.
9. **Implementação: e-mails do cupom (HU10)**: a cada resgate, um e-mail ao aluno com o cupom e outro à empresa para conferir a troca, com o mesmo código e cada um com o seu template, além do aviso no app.

## Sprint 4 (Lab05)

Release 3: três funcionalidades com padrões GoF.

**Lab05S01**
1. **[Escolhas](../ESCOLHAS.md)** e **[Padrões de Projeto](../Padroes%20de%20Projeto.md)**: 2.1 Configurações (Singleton), 2.3 Ciclo de vida do resgate (State) e 2.5 Benefícios adicionais (Decorator). Para cada uma: o problema, as responsabilidades, a justificativa e a integração.
2. **Diagramas de Estados**: [ConfiguracaoSistema](Sprint%204/Diagramas%20de%20Estados/01%20-%20Configuracoes%20do%20sistema.md), [Resgate](Sprint%204/Diagramas%20de%20Estados/02%20-%20Resgate.md) e [OfertaVantagem](Sprint%204/Diagramas%20de%20Estados/03%20-%20Oferta%20de%20vantagem.md).
3. **Diagramas de Atividades**: [Atualizar configurações](Sprint%204/Diagramas%20de%20Atividades/01%20-%20Atualizar%20configuracoes.md), [Ciclo do resgate](Sprint%204/Diagramas%20de%20Atividades/02%20-%20Ciclo%20do%20resgate.md) e [Composição de benefícios](Sprint%204/Diagramas%20de%20Atividades/03%20-%20Composicao%20de%20beneficios.md).

**Lab05S02**
1. **[Diagrama de Implantação](Sprint%204/Diagrama%20de%20Implantacao.md)**: navegador com a SPA, JVM com o `api-0.0.1-SNAPSHOT.jar` (REST, WebSocket, tarefas agendadas), H2 e pasta de fotos em disco, e SMTP externo.
2. **[Diagrama de Classes](Sprint%204/Diagrama%20de%20Classes.md)**: o da Sprint 3 com as classes dos três padrões em destaque e os services e o controller que os usam (integração MVC).
3. **[Especificação Técnica](Sprint%204/Especificacao%20Tecnica.md)**: responsabilidades, colaborações (diagramas de sequência), decisões de projeto, integração, critérios de aceite e cronograma de cada funcionalidade.
