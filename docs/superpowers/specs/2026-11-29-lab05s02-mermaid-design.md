# Lab05S02 e migração dos diagramas para Mermaid

Status: aprovado em 29/11/2026 (regras propostas, calls e cronograma confirmados pelo usuário).

## Intenção

Entregar o **Lab05S02** (enunciado `LABDESENV_5.pdf`, seção 4.2) e, junto, trocar o padrão de todos os diagramas do repositório de draw.io/PNG para **Mermaid com a paleta do site**. Mermaid é texto: fica versionado, com diff legível, e o GitHub renderiza direto no `.md`.

A avaliação final pesa o "alinhamento entre modelo (de classes e de arquitetura) e código" e exige o repositório "com todas as versões produzidas dos modelos UML". Por isso a conversão tem que ser fiel a cada versão entregue, e não uma atualização.

## Contexto

- O Lab05S01 já está no repositório (commit `cf634e7`, da Laura). Ele traz `ESCOLHAS.md`, `Padroes de Projeto.md` (2.1 Singleton, 2.3 State, 2.5 Decorator, com problema, responsabilidades, justificativa e integração) e `docs/Sprint 4/` com 3 diagramas de estados e 3 de atividades em draw.io.
- O mesmo commit **apagou 26 PNGs** das Sprints 1 a 3, e o `docs/README.md` ainda aponta para eles. Todos estão em `cfd05ee` e levam o XML do draw.io embutido. `docs/Sprint 3/Diagramas de Sequencia/.png` é uma cópia de `01 - Realizar login.png` e não volta.
- O prazo do Lab05 no Canvas é **quarta-feira, 02/12/2026, às 12:20**.

## Objetivos

1. Restaurar os 25 PNGs apagados (todos, menos o `.png` duplicado).
2. Ter **um `.md` com Mermaid para cada diagrama** do repositório, 34 no total:

| Sprint | Diagramas | Origem do conteúdo |
|---|---|---|
| 1 | Casos de Uso, Diagrama de Classes | XML embutido no PNG |
| 2 | Diagrama de Componentes, Componentes reduzido, MER, Relacional | XML embutido no PNG |
| 3 | Casos de Uso, Classes, Componentes, Componentes reduzido, MER, Relacional, 14 de Sequência | XML embutido no PNG (sequência: `Diagramas de Sequencia.drawio`, uma página por diagrama) |
| 4 | 3 de Estados, 3 de Atividades | `Diagramas de Estados.drawio` e `Diagramas de Atividades.drawio` |
| 4 (novos) | **Diagrama de Implantação**, **Diagrama de Classes atualizado** | código da `main` + `Padroes de Projeto.md` |

3. Escrever a **especificação técnica** das 3 funcionalidades em `docs/Sprint 4/Especificacao Tecnica.md`.
4. Atualizar o `docs/README.md`: os links apontam para os `.md`, com a seção da Sprint 4 (Lab05) e a nota sobre o padrão Mermaid.

## Não objetivos

- Implementar as funcionalidades (isso é o Lab05S03).
- Corrigir ou atualizar o conteúdo de diagramas antigos. Divergência da versão histórica em relação ao código atual é esperada e fica como está.
- Gerar PNG ou SVG a partir do Mermaid.
- Apagar os PNGs e os `.drawio`: eles continuam sendo o registro do que foi entregue.

## Anti-objetivos (o que tornaria isso um fracasso)

- Um diagrama histórico "melhorado" durante a conversão (classe, campo ou seta que não existia naquela versão).
- Mermaid que não renderiza no GitHub, ou que fica ilegível no tema claro ou no escuro.
- Diagrama de classes da Sprint 4 que não bate com o código e com o `Padroes de Projeto.md`.
- Especificação que repete o `Padroes de Projeto.md` em vez de complementá-lo.

## Decisões

### Arquivos
- Um `.md` por diagrama, ao lado do PNG e com o mesmo nome base (por exemplo `docs/Sprint 3/Diagrama de Classes.md`). Cada `.md` tem um título, uma linha dizendo de qual versão ele é (sprint/lab) e o bloco ` ```mermaid `.
- Para os de sequência e os da Sprint 4, que vêm de um `.drawio` com várias páginas, o `.md` leva o nome do PNG correspondente (`04 - Distribuir moedas.md`, `02 - Resgate.md`…).
- `ESCOLHAS.md` e `Padroes de Projeto.md` ficam na raiz, onde a Laura os colocou, e o README aponta para eles. Os links internos de `Padroes de Projeto.md` passam a apontar para os `.md`.

### Paleta (de `frontend/src/index.css`)

Todo bloco começa com o `init` do seu tipo, copiado literalmente daqui. Fixado pelo piloto (Task 1b), renderizado com `mermaid-cli` 11.17 em fundo branco e `#0d1117`.

**classDiagram**

```
%%{init: {'theme': 'base', 'themeVariables': {'primaryColor': '#161415', 'primaryTextColor': '#fbf9fa', 'primaryBorderColor': '#6a4cff', 'secondaryColor': '#3f25c9', 'tertiaryColor': '#161415', 'lineColor': '#6a4cff', 'textColor': '#6a4cff', 'edgeLabelBackground': '#161415', 'clusterBkg': 'transparent', 'clusterBorder': '#6a4cff', 'titleColor': '#6a4cff', 'noteBkgColor': '#3f25c9', 'noteTextColor': '#fbf9fa', 'noteBorderColor': '#6a4cff', 'classText': '#fbf9fa'}, 'themeCSS': '.relation{stroke-width:1.75px}.edgeTerminals text,.edgeTerminals span{fill:#6a4cff!important;color:#6a4cff!important;font-size:13px!important;font-weight:600;line-height:1.1!important}.edgeTerminals foreignObject{overflow:visible}.edgeLabel p{padding:2px 6px}', 'class': {'nodeSpacing': 70, 'rankSpacing': 80, 'padding': 14, 'diagramPadding': 16}, 'flowchart': {'curve': 'linear'}}}%%
```

**stateDiagram-v2**

```
%%{init: {'theme': 'base', 'themeVariables': {'primaryColor': '#161415', 'primaryTextColor': '#fbf9fa', 'primaryBorderColor': '#6a4cff', 'secondaryColor': '#3f25c9', 'tertiaryColor': '#161415', 'lineColor': '#6a4cff', 'textColor': '#6a4cff', 'edgeLabelBackground': '#161415', 'clusterBkg': 'transparent', 'clusterBorder': '#6a4cff', 'titleColor': '#6a4cff', 'noteBkgColor': '#3f25c9', 'noteTextColor': '#fbf9fa', 'noteBorderColor': '#6a4cff', 'stateLabelColor': '#fbf9fa', 'transitionLabelColor': '#6a4cff', 'stateBkg': '#161415', 'compositeBackground': 'transparent', 'compositeTitleBackground': '#161415', 'altBackground': '#161415', 'specialStateColor': '#6a4cff', 'innerEndBackground': '#6a4cff'}, 'themeCSS': '.transition{stroke-width:1.75px}.edgeLabel p{padding:2px 6px}', 'state': {'nodeSpacing': 60, 'rankSpacing': 70, 'padding': 14}, 'flowchart': {'curve': 'linear'}}}%%
```

**sequenceDiagram**

```
%%{init: {'theme': 'base', 'themeVariables': {'primaryColor': '#161415', 'primaryTextColor': '#fbf9fa', 'primaryBorderColor': '#6a4cff', 'secondaryColor': '#3f25c9', 'tertiaryColor': '#161415', 'lineColor': '#6a4cff', 'textColor': '#6a4cff', 'edgeLabelBackground': '#161415', 'clusterBkg': 'transparent', 'clusterBorder': '#6a4cff', 'titleColor': '#6a4cff', 'noteBkgColor': '#3f25c9', 'noteTextColor': '#fbf9fa', 'noteBorderColor': '#6a4cff', 'actorBkg': '#161415', 'actorBorder': '#6a4cff', 'actorTextColor': '#fbf9fa', 'actorLineColor': '#6a4cff', 'signalColor': '#6a4cff', 'signalTextColor': '#6a4cff', 'labelBoxBkgColor': '#161415', 'labelBoxBorderColor': '#6a4cff', 'labelTextColor': '#fbf9fa', 'loopTextColor': '#6a4cff', 'activationBkgColor': '#3f25c9', 'activationBorderColor': '#6a4cff', 'sequenceNumberColor': '#fbf9fa'}, 'themeCSS': 'text.actor-man,text.actor-man tspan{fill:#6a4cff!important}.messageLine0,.messageLine1{stroke-width:1.75px}', 'sequence': {'mirrorActors': false, 'actorMargin': 24, 'width': 130, 'boxMargin': 8, 'messageMargin': 34, 'noteMargin': 10, 'wrap': true, 'diagramMarginX': 16, 'diagramMarginY': 12, 'messageFontSize': 14, 'actorFontSize': 14}}}%%
```

**erDiagram**

```
%%{init: {'theme': 'base', 'themeVariables': {'primaryColor': '#161415', 'primaryTextColor': '#fbf9fa', 'primaryBorderColor': '#6a4cff', 'secondaryColor': '#3f25c9', 'tertiaryColor': '#161415', 'lineColor': '#6a4cff', 'textColor': '#6a4cff', 'edgeLabelBackground': '#161415', 'clusterBkg': 'transparent', 'clusterBorder': '#6a4cff', 'titleColor': '#6a4cff', 'noteBkgColor': '#3f25c9', 'noteTextColor': '#fbf9fa', 'noteBorderColor': '#6a4cff', 'rowOdd': '#161415', 'rowEven': '#0b0a0b', 'relationLabelBackground': '#161415', 'relationLabelColor': '#fbf9fa'}, 'themeCSS': '.labelBkg{background-color:#161415!important}.relationshipLine{stroke-width:1.75px}', 'er': {'nodeSpacing': 70, 'rankSpacing': 80, 'entityPadding': 14, 'diagramPadding': 16}, 'flowchart': {'curve': 'linear'}}}%%
```

**flowchart**

```
%%{init: {'theme': 'base', 'themeVariables': {'primaryColor': '#161415', 'primaryTextColor': '#fbf9fa', 'primaryBorderColor': '#6a4cff', 'secondaryColor': '#3f25c9', 'tertiaryColor': '#161415', 'lineColor': '#6a4cff', 'textColor': '#6a4cff', 'edgeLabelBackground': '#161415', 'clusterBkg': 'transparent', 'clusterBorder': '#6a4cff', 'titleColor': '#6a4cff', 'noteBkgColor': '#3f25c9', 'noteTextColor': '#fbf9fa', 'noteBorderColor': '#6a4cff'}, 'themeCSS': '.flowchart-link{stroke-width:1.75px}.cluster rect{rx:6px;ry:6px}.edgeLabel p{padding:2px 6px}', 'flowchart': {'curve': 'linear', 'nodeSpacing': 60, 'rankSpacing': 70, 'padding': 14, 'diagramPadding': 16}}}%%
```

- Caixas em `coal` (#161415) com texto `snow` (#fbf9fa) e borda `accent` (#6a4cff); carregam o próprio contraste e funcionam nos dois temas do GitHub.
- Texto que fica solto no fundo (mensagens de sequência, rótulos de transição, multiplicidades, títulos de grupo, nome do ator) em `accent`; rótulo de aresta que tem caixa usa fundo `coal`. Contraste do accent: ~5,2:1 no claro e ~3,6:1 no escuro; o mínimo aceito para texto solto é 3:1 (nenhuma cor da paleta passa 4,5:1 nos dois ao mesmo tempo).
- `danger` (#ff6b6b) só em fluxo de erro/recusa que o original já destaca: `classDef erro stroke:#ff6b6b,color:#ff6b6b`.
- Revisão visual (29/11, após o Lab05S02): traçado reto (`curve: linear`) e 1,75 px, mais espaço entre nós e camadas (`nodeSpacing`/`rankSpacing`), rótulos de seta com folga; nas sequências, sem atores espelhados no rodapé, margens menores e quebra automática de texto (`wrap`). Gerado por `reinit.py`.
- Sem `fontFamily`: Tomorrow/Chakra Petch não carregam no GitHub, e declarar a pilha fez o render cair em fonte serifada e cortar nomes no `erDiagram`. Fica a fonte padrão do Mermaid.
- `themeCSS` cobre o que as variáveis não alcançam (multiplicidades no `classDiagram`, nome do ator no `sequenceDiagram`, fundo do rótulo no `erDiagram`). Se o GitHub ignorar `themeCSS`, só esses textos perdem contraste no tema claro; o resto do diagrama não muda.

### Mapeamento de tipos (onde o Mermaid não tem o tipo UML)
| Diagrama | Mermaid | Como fica |
|---|---|---|
| Classes | `classDiagram` | nativo, com `<<interface>>`, `<<abstract>>`, `<<enumeration>>` e multiplicidades |
| Estados | `stateDiagram-v2` | nativo, com estado composto, `<<choice>>` e `[*]`. As ações `entry/do` vão numa `note` do estado |
| Sequência | `sequenceDiagram` | nativo, com `alt`/`opt`/`loop` e ativação |
| MER e Relacional | `erDiagram` | nativo. O relacional traz tipos e `PK`/`FK`/`UK` nos atributos |
| Casos de uso | `flowchart LR` | ator como nó `["«actor» Aluno"]`, caso de uso como `([…])`, fronteira do sistema como `subgraph`, e `«include»`/`«extend»` como rótulo da seta tracejada |
| Componentes | `flowchart` | componentes como nós `«component»`, camadas como `subgraph` e interfaces como rótulo da seta |
| Atividades | `flowchart TD` | cada raia vira um `subgraph`; decisão como `{…}`; fork/join como nó barra `[" "]` estilizado; início `(( ))` e fim `((( )))` |
| Implantação | `flowchart LR` | nós `«device»`/`«executionEnvironment»` como `subgraph` aninhados; artefatos como nós `«artifact»`; protocolo no rótulo da conexão |

### Diagrama de Implantação (novo, a partir do código)
- **«device» Computador do usuário** › **«executionEnvironment» Navegador** › «artifact» SPA React (build do Vite).
- **«device» Servidor** › **«executionEnvironment» JVM 21 / Spring Boot 4.1** › «artifact» `api-0.0.1-SNAPSHOT.jar` (REST, WebSocket `/ws/notificacoes`, tarefas `@Scheduled`, e-mail assíncrono).
- **Banco H2 em arquivo** (`./data/egon3`) e **pasta de fotos** (`data/fotos`), no disco do servidor.
- **«external» Servidor SMTP**.
- Conexões: Navegador ↔ API por HTTP/JSON (REST) e WebSocket; API ↔ H2 por JDBC; API → SMTP; API ↔ disco por sistema de arquivos. Em desenvolvimento, o proxy do Vite repassa `/api`. Isso vai numa nota.
- A versão da JVM e os detalhes de proxy saem do `pom.xml` e do `vite.config.ts`, e não desta lista.

### Diagrama de Classes da Sprint 4 (novo)
- Parte do diagrama de classes da Sprint 3, depois de convertido, e acrescenta o que o `Padroes de Projeto.md` define:
  - **Singleton:** `ConfiguracaoSistema`, `Configuracoes` (record), `ParametrosSistema` e `ConfiguracaoController`.
  - **State:** `Resgate`, `EstadoResgate` e os 5 estados concretos; `StatusResgate` substitui `StatusCupom`.
  - **Decorator:** `OfertaVantagem`, `VantagemBase`, `BeneficioAdicional`, os 4 decorators concretos, `MontadorDeOferta` e a entidade dos benefícios cadastrados.
- Mostra a integração MVC: os controllers e services clientes que passam a usar cada padrão (`CotaSemestralService`, `ResgateService`, `VantagemService`). Fora isso, controllers e services não entram.
- **Calls do Claude (conferir):**
  - `Cupom` **passa a ser** `Resgate`. É a "evolução do `Cupom`" do `Padroes de Projeto.md`: o código do cupom vira um atributo de `Resgate`, e a relação 1-1 com `Troca` se mantém. No diagrama, `Resgate` aparece como novo, com a nota "substitui `Cupom`". A migração da tabela fica para o S03.
  - Campos de `record Configuracoes`:
    - `cotaSemestral` (int, 1000);
    - `validadeCupomDias` (int);
    - `percentualMaximoBeneficios` (int);
    - `estornarAoExpirar` (boolean);
    - `datasComemorativas` (lista de dia/mês + nome);
    - `regrasPadrao` (`RegrasMoeda`).

    Os "parâmetros das regras de utilização das moedas" do enunciado são o `regrasPadrao`: a regra aplicada ao professor quando ele é cadastrado. Depois disso cada professor mantém a sua, como hoje. Com isso, o cliente do Singleton é o service que cadastra professor, **e não o `TransferenciaService`**, e a lista de clientes do `Padroes de Projeto.md` é corrigida nesse ponto.
  - A entidade dos benefícios cadastrados é `BeneficioCadastrado` (tabela `beneficio_cadastrado`), para não colidir com o decorator `BeneficioAdicional`. Colunas tipadas: `vantagem`, `tipo` (enum `TipoBeneficio`: `DESCONTO_CATEGORIA`, `ENTREGA_GRATUITA`, `CASHBACK`, `BONUS_DATA`), `valor` (Integer, nulo quando não se aplica), `categoria` (texto, nulo quando não se aplica) e `ordem`.
- **O que é novo ou mudou fica destacado** com um `classDef` (preenchimento `accent-deep`) e uma `note` de legenda. O que saiu (`StatusCupom`, `Cupom.usar()`) aparece numa `note` "removido nesta release".

### Especificação técnica (`docs/Sprint 4/Especificacao Tecnica.md`)
O enunciado pede: responsabilidades das classes, colaborações entre objetos, decisões de projeto e integração. A justificativa dos padrões já está em `Padroes de Projeto.md`; a spec aponta para lá e não repete.

Para cada funcionalidade (2.1, 2.3, 2.5):
1. **Responsabilidades**: uma tabela classe → responsabilidade → camada MVC.
2. **Colaborações**: um `sequenceDiagram` do fluxo principal (atualizar configuração; resgatar → confirmar → cashback; montar oferta no catálogo).
3. **Decisões de projeto**, incluindo as que estão abertas no `Padroes de Projeto.md` (as três abaixo foram propostas pelo Claude e confirmadas pelo usuário):
   - **Expiração**: o resgate expirado **devolve** os Egos às carteiras de origem (a mesma ação do cancelamento), e um parâmetro de `ConfiguracaoSistema` liga ou desliga esse estorno. O padrão é ligado.
   - **Datas comemorativas**: são uma lista mantida em `ConfiguracaoSistema` (dia/mês e nome), e não um calendário externo.
   - **Limite de benefícios**: o percentual máximo **somado** de desconto por oferta fica em `ConfiguracaoSistema`. O `MontadorDeOferta` recusa uma composição que passe disso (422).
4. **Integração**: endpoints novos e alterados, mudanças de entidade e tabela, eventos e e-mails, e telas.
5. **Critérios de aceite testáveis** no formato *dado / quando / então*, que viram os testes do S03 (por exemplo: "dado um resgate Confirmado, quando cancelar, então 409 `TRANSICAO_INVALIDA` e saldo inalterado").

Fecha com o **cronograma**: S02 até 01/12 e S03 até 02/12, 12:20 (prazo do Canvas), por funcionalidade.

## Abordagens consideradas

1. **Transcrever do XML do draw.io** (escolhida): é fiel à versão entregue e o conteúdo é exato. Custa trabalho manual por diagrama.
2. **Redesenhar a partir do código atual**: é mais rápido, mas apagaria a evolução histórica que é avaliada. Descartada.
3. **Conversor automático draw.io → Mermaid**: não existe nenhum confiável para UML. Descartada.

O usuário escolheu a 1 e a ordem abaixo.

## Ordem

1. **Sprint 4** (prazo): os 2 diagramas novos, a especificação técnica e os 6 diagramas da Laura em Mermaid.
2. **Sprints 1 a 3**: restaurar os PNGs e converter os 26 diagramas.
3. README.

## Verificação

- Todo bloco Mermaid precisa **compilar sem erro** com o `mermaid@11` (a versão que o GitHub usa) e ser conferido visualmente no tema claro e no escuro.
- Conversões: os elementos do `.md` precisam bater com os `value` das células do XML do draw.io (classes, atributos, atores, mensagens, estados). Uma checagem por amostragem não basta: cada diagrama é conferido contra o seu XML.
- Classes da Sprint 4: cada classe que existe hoje bate com `backend/src/main/java`, e cada classe nova bate com o `Padroes de Projeto.md`.
- Os links do `docs/README.md` resolvem.

## Deixado a quem constrói

- A forma de checar a compilação (`@mermaid-js/mermaid-cli` via `npx` ou uma página local com o Mermaid do CDN), desde que nada entre como dependência do projeto.
- O layout de cada diagrama (direção, agrupamentos), desde que siga o mapeamento acima.
- Quebrar diagramas muito grandes (por exemplo, o de classes da Sprint 3) em subgrafos ou `namespace`, se o Mermaid ficar ilegível.
