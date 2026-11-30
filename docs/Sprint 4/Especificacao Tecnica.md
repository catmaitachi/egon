# Especificação técnica — Lab05S02

Release 3 do Egon. Detalha as três funcionalidades escolhidas no Lab05S01: responsabilidades das classes, colaborações entre objetos, decisões de projeto e integração com os módulos que já existem. **Por que** cada padrão foi escolhido está em [Padroes de Projeto.md](Padroes%20de%20Projeto.md) e não se repete aqui. A estrutura está no [Diagrama de Classes](Diagrama%20de%20Classes.md), e a infraestrutura no [Diagrama de Implantação](Diagrama%20de%20Implantacao.md).

Convenções: os erros seguem o `ErroResponse` atual (`{ codigo, mensagem, campos }`). Eventos e e-mails saem depois do commit, com `@TransactionalEventListener(phase = AFTER_COMMIT)`, como o `NotificacaoHandler` já faz.

## 2.1 Configurações — Singleton

### Responsabilidades

| Classe | Responsabilidade | Camada MVC |
|---|---|---|
| `ConfiguracaoController` | `GET /configuracoes` e `PUT /configuracoes`, convertendo de `ConfiguracoesRequest` e para `ConfiguracoesResponse` (o padrão `XRequest`/`XResponse` do pacote `dto`) | Controller |
| `ConfiguracaoSistema` (singleton) | Única fonte dos valores vigentes. Consulta sem acesso ao banco, valida e aplica as atualizações | Model (serviço de domínio) |
| `Configuracoes` (record) | Os valores de uma versão, imutáveis. As regras padrão também são um record (`RegrasPadrao`), e o `ProfessorService` cria uma `RegrasMoeda` nova a partir dele | Model |
| `DataComemorativa` (record) | Dia, mês e nome de uma data comemorativa | Model |
| `ParametrosSistema` (entidade, uma linha, `id = 1`) | Persistir os valores entre reinícios | Model (persistência) |
| `CotaSemestralService`, `ResgateService`, `VantagemService`, `ProfessorService`, `MontadorDeOferta` | Ler os valores no momento do uso, sem guardar cópia | Model (serviços clientes) |
| Tela "Configurações" no painel do admin | Formulário com os seis campos | View |

### Colaborações

```mermaid
%%{init: {'theme': 'base', 'themeVariables': {'primaryColor': '#161415', 'primaryTextColor': '#fbf9fa', 'primaryBorderColor': '#6a4cff', 'secondaryColor': '#3f25c9', 'tertiaryColor': '#161415', 'lineColor': '#6a4cff', 'textColor': '#6a4cff', 'edgeLabelBackground': '#161415', 'clusterBkg': 'transparent', 'clusterBorder': '#6a4cff', 'titleColor': '#6a4cff', 'noteBkgColor': '#3f25c9', 'noteTextColor': '#fbf9fa', 'noteBorderColor': '#6a4cff', 'actorBkg': '#161415', 'actorBorder': '#6a4cff', 'actorTextColor': '#fbf9fa', 'actorLineColor': '#6a4cff', 'signalColor': '#6a4cff', 'signalTextColor': '#6a4cff', 'labelBoxBkgColor': '#161415', 'labelBoxBorderColor': '#6a4cff', 'labelTextColor': '#fbf9fa', 'loopTextColor': '#6a4cff', 'activationBkgColor': '#3f25c9', 'activationBorderColor': '#6a4cff', 'sequenceNumberColor': '#fbf9fa'}, 'themeCSS': 'text.actor-man,text.actor-man tspan{fill:#6a4cff!important}.messageLine0,.messageLine1{stroke-width:1.75px}', 'sequence': {'mirrorActors': false, 'actorMargin': 24, 'width': 130, 'boxMargin': 8, 'messageMargin': 34, 'noteMargin': 10, 'wrap': true, 'diagramMarginX': 16, 'diagramMarginY': 12, 'messageFontSize': 14, 'actorFontSize': 14}}}%%
sequenceDiagram
  actor Admin
  participant Tela as Painel do admin
  participant Ctrl as ConfiguracaoController
  participant Cfg as ConfiguracaoSistema
  participant Repo as ParametrosSistemaRepository
  participant Cota as CotaSemestralService
  Admin->>Tela: salvar valores
  Tela->>+Ctrl: PUT /configuracoes
  alt perfil ≠ ADMIN
    Ctrl-->>Tela: 403 ACESSO_NEGADO
  else perfil = ADMIN
    Ctrl->>+Cfg: atualizar(novos)
    Cfg->>Cfg: validar tipos e faixas
    alt inválidos
      Cfg-->>Ctrl: 400 DADOS_INVALIDOS
    else válidos
      Cfg->>Repo: save(ParametrosSistema)
      Note over Cfg,Repo: após o commit
      Cfg->>Cfg: atual = novos (volatile)
      Cfg-->>-Ctrl: Configuracoes
    end
    Ctrl-->>-Tela: 200 Configuracoes
  end
  Note over Cota,Cfg: na próxima operação
  Cota->>Cfg: cotaSemestral()
  Cfg-->>Cota: valor novo
```

### Decisões de projeto

- **Singleton do contêiner**: `@Component` (escopo singleton do Spring), injetado nos clientes. Não usamos `getInstance()`, pela razão que está no `Padroes de Projeto.md`.
- **Troca atômica**: `private volatile Configuracoes atual`. A atualização grava no banco e, só depois do commit (`TransactionSynchronization.afterCommit`), troca a referência. No rollback, a referência fica como estava.
- **Campos e valores iniciais** (criados pelo `DadosIniciais` na primeira subida):

  | Campo | Tipo | Inicial | Faixa aceita |
  |---|---|---|---|
  | `cotaSemestral` | int | 1000 | 1 a 100000 |
  | `validadeCupomDias` | int | 30 | 1 a 365 |
  | `percentualMaximoBeneficios` | int | 50 | 0 a 100 |
  | `estornarAoExpirar` | boolean | true | — |
  | `datasComemorativas` | lista de (dia, mês, nome) | vazia | data válida no calendário (29/02 aceito); nome com 1 a 60 caracteres; sem dia/mês repetido |
  | `regrasPadrao` | `RegrasMoeda` | os padrões atuais da classe | as mesmas validações de hoje |

- **Os valores valem para novas operações.** Um cupom guarda a própria validade na emissão, e a cota guarda o valor creditado em `CotaSemestral.valor`. Mudar a configuração não altera o que já foi emitido.
- **`regrasPadrao`** é a regra aplicada ao professor quando ele é cadastrado. Depois disso, cada professor mantém e edita as suas `RegrasMoeda`, como hoje. Por isso o `TransferenciaService` não consulta o singleton.

### Integração

- **Endpoints novos**:
  - `GET /configuracoes`: qualquer perfil autenticado, para que as telas mostrem a validade e os limites.
  - `PUT /configuracoes`: `@PreAuthorize("hasRole('ADMIN')")`, a mesma regra do `AdminController`.
  - Corpo e resposta: `{ cotaSemestral, validadeCupomDias, percentualMaximoBeneficios, estornarAoExpirar, datasComemorativas: [{ dia, mes, nome }], regrasPadrao: { permiteRepasse, exigeAprovacao, valorMaximo, limiteMensal, mesmoCurso } }`.
- **Entidade/tabela nova**: `ParametrosSistema` (`parametros_sistema`, uma linha), com `datasComemorativas` como `@ElementCollection` e `regrasPadrao` como `@Embedded`.
- **Mudanças**:
  - `CotaSemestralService` troca a constante `VALOR` por `configuracao.cotaSemestral()`;
  - `ProfessorService.cadastrar` copia `regrasPadrao`;
  - `DadosIniciais` cria a linha de `ParametrosSistema`.
- **View**: a tela "Configurações" entra no painel do admin.

### Critérios de aceite

- **Dado** um admin logado, **quando** fizer `PUT /configuracoes` com `cotaSemestral = 1200`, **então** a resposta é 200 e o próximo `GET /configuracoes` devolve 1200.
- **Dado** um professor logado, **quando** fizer `PUT /configuracoes`, **então** a resposta é 403 `ACESSO_NEGADO` e os valores não mudam.
- **Dado** um admin, **quando** enviar `percentualMaximoBeneficios = 150`, **então** a resposta é 400 `DADOS_INVALIDOS` com o campo apontado e os valores não mudam.
- **Dado** `cotaSemestral = 1200` salvo, **quando** a cota do semestre for creditada, **então** cada professor recebe 1200 e `CotaSemestral.valor = 1200`.
- **Dado** uma falha ao gravar `ParametrosSistema`, **quando** o admin salvar, **então** `ConfiguracaoSistema` continua devolvendo os valores anteriores.
- **Dado** a aplicação reiniciada, **quando** ela subir, **então** os valores são os últimos salvos.

## 2.3 Ciclo de vida do resgate — State

### Responsabilidades

| Classe | Responsabilidade | Camada MVC |
|---|---|---|
| `ResgateController` | Endpoints do aluno e da empresa; o de cancelamento é novo | Controller |
| `ResgateService` | Achar e travar o resgate, chamar a operação no contexto e salvar. Não decide nenhuma transição | Model (serviço) |
| `Resgate` (contexto; substitui `Cupom`) | Guardar código, status, validade e data de uso, e delegar cada operação a `status.estado()` | Model (entidade) |
| `EstadoResgate` (interface) | Declarar `gerarCupom`, `confirmar`, `cancelar` e `expirar`; por padrão, recusa (409 `TRANSICAO_INVALIDA`) | Model |
| `Solicitado`, `AguardandoUtilizacao`, `Confirmado`, `Cancelado`, `Expirado` | Cada um sobrescreve só as transições que permite, define o próximo estado e executa a ação dela | Model |
| `StatusResgate` (enum) | O valor que o JPA grava; `estado()` devolve o objeto de estado | Model |
| Tarefa `expirarVencidos` (`@Scheduled`) | Expirar os resgates aguardando com validade vencida | Model (serviço) |
| Telas do aluno e da empresa | Mostrar os cinco estados e a validade; botão "Cancelar" para o aluno | View |

### Colaborações

```mermaid
%%{init: {'theme': 'base', 'themeVariables': {'primaryColor': '#161415', 'primaryTextColor': '#fbf9fa', 'primaryBorderColor': '#6a4cff', 'secondaryColor': '#3f25c9', 'tertiaryColor': '#161415', 'lineColor': '#6a4cff', 'textColor': '#6a4cff', 'edgeLabelBackground': '#161415', 'clusterBkg': 'transparent', 'clusterBorder': '#6a4cff', 'titleColor': '#6a4cff', 'noteBkgColor': '#3f25c9', 'noteTextColor': '#fbf9fa', 'noteBorderColor': '#6a4cff', 'actorBkg': '#161415', 'actorBorder': '#6a4cff', 'actorTextColor': '#fbf9fa', 'actorLineColor': '#6a4cff', 'signalColor': '#6a4cff', 'signalTextColor': '#6a4cff', 'labelBoxBkgColor': '#161415', 'labelBoxBorderColor': '#6a4cff', 'labelTextColor': '#fbf9fa', 'loopTextColor': '#6a4cff', 'activationBkgColor': '#3f25c9', 'activationBorderColor': '#6a4cff', 'sequenceNumberColor': '#fbf9fa'}, 'themeCSS': 'text.actor-man,text.actor-man tspan{fill:#6a4cff!important}.messageLine0,.messageLine1{stroke-width:1.75px}', 'sequence': {'mirrorActors': false, 'actorMargin': 24, 'width': 130, 'boxMargin': 8, 'messageMargin': 34, 'noteMargin': 10, 'wrap': true, 'diagramMarginX': 16, 'diagramMarginY': 12, 'messageFontSize': 14, 'actorFontSize': 14}}}%%
sequenceDiagram
  actor Aluno
  actor Empresa
  participant Svc as ResgateService
  participant R as Resgate
  participant E as EstadoResgate
  participant Cfg as ConfiguracaoSistema
  participant O as OfertaVantagem
  Aluno->>+Svc: resgatar(vantagem)
  Svc->>O: custo(hoje)
  Svc->>R: new Resgate(SOLICITADO)
  Svc->>R: gerarCupom()
  R->>E: Solicitado.gerarCupom(r)
  E->>Cfg: validadeCupom()
  E->>R: código, validade, → AGUARDANDO_UTILIZACAO
  Svc-->>-Aluno: 201 cupom
  Note over Svc,R: após o commit:<br/>CupomNotificado(EMITIDO)<br/>+ e-mails
  alt empresa confirma (agora ≤ validade)
    Empresa->>+Svc: confirmar(código)
    Svc->>R: confirmar(ctx)
    R->>E: AguardandoUtilizacao.confirmar(r, ctx)
    E->>R: dataUso, → CONFIRMADO
    E->>O: aoConfirmarUso(ctx)
    Svc-->>-Empresa: 200
  else aluno cancela
    Aluno->>Svc: cancelar(código)
    Svc->>R: cancelar()
    R->>E: AguardandoUtilizacao.cancelar(r)
    E->>R: estorna pelos TrocaDebito, → CANCELADO
  else validade vencida (tarefa diária ou confirmação tardia)
    Svc->>R: expirar()
    R->>E: AguardandoUtilizacao.expirar(r)
    E->>Cfg: estornarAoExpirar()
    E->>R: estorna se configurado, → EXPIRADO
  end
```

### Decisões de projeto

- **Expiração devolve os Egos**: `Expirado` faz o mesmo estorno do cancelamento (pelos `TrocaDebito` às carteiras de origem) quando `estornarAoExpirar = true`, que é o padrão. Com `false`, os Egos ficam consumidos.
- **Duas portas para expirar**:
  - a tarefa diária `@Scheduled(cron = "0 10 0 * * *", zone = "America/Sao_Paulo")`;
  - a confirmação feita depois da validade, que expira o resgate na hora e responde 409 `CUPOM_EXPIRADO`.

  Assim nenhum cupom vencido é aceito entre uma execução e outra da tarefa.
- **Erros de transição**:
  - confirmar um Confirmado continua respondendo 409 `CUPOM_USADO` (o front atual já trata);
  - confirmar um Expirado responde 409 `CUPOM_EXPIRADO`;
  - qualquer outra operação proibida responde 409 `TRANSICAO_INVALIDA`.
- **Ligação com o 2.5**: ao confirmar, o `ResgateService` monta a oferta da vantagem pelo `MontadorDeOferta` e a passa no `ContextoUso(agora, configuracoes, carteiras, oferta)`. `AguardandoUtilizacao.confirmar` chama `ctx.oferta().aoConfirmarUso(ctx, resgate)`. As carteiras entram pela interface `CarteirasDoResgate`, então o estado não depende de repositórios nem do serviço de vantagens.
- **Concorrência**: as operações travam o resgate (`findBloqueadoByCodigo`, como hoje). O estorno trava professor → carteira na ordem de id, a mesma ordem das outras operações.
- **Estorno e a conta de Egos**: o resgate cancelado ou expirado com estorno sai da soma `resgatados`, porque os Egos voltaram para `comAlunos`.
- **Persistência**: a coluna `status` guarda o `StatusResgate` como texto, e a entidade `Resgate` fica na tabela `resgate`, com as colunas `validade` e `status`. Não há migração dos cupons antigos: como o `ddl-auto=update` só criaria uma tabela nova e vazia, o banco de dev passa para `data/egon4`, a mesma convenção da troca para `egon3`.

### Integração

- **Endpoints**:
  - continuam iguais: `POST /alunos/{id}/resgates`, `GET /alunos/{id}/cupons`, `GET /empresas/{id}/cupons`, `GET /empresas/{id}/cupons/{codigo}` e `POST /empresas/{id}/cupons/{codigo}/confirmar`;
  - novo: `POST /cupons/{codigo}/cancelar`, permitido ao aluno dono ou ao `ADMIN`. Para outro usuário responde 404 `CUPOM_NAO_ENCONTRADO`, como já acontece com o cupom de outra empresa.
- **DTO**: `CupomResponse.status` passa a ser `StatusResgate` e ganha `validade: Instant`.
- **Entidade**: `Cupom` → `Resgate`; `StatusCupom` → `StatusResgate`; `Cupom.usar()` sai.
- **Eventos**: `CupomNotificado` ganha `CANCELADO` e `EXPIRADO`, publicados pela ação da transição. O `EmailsDoCupom` ganha os dois templates correspondentes.
- **Erros novos** no `ApiException`: `TRANSICAO_INVALIDA` (409) e `CUPOM_EXPIRADO` (409).
- **View**: as listas de cupons do aluno e da empresa mostram os cinco estados e a validade.

### Critérios de aceite

- **Dado** um aluno com saldo ≥ custo, **quando** resgatar, **então** o resgate fica em `AGUARDANDO_UTILIZACAO` com `validade = agora + validadeCupomDias`.
- **Dado** um resgate `CONFIRMADO`, **quando** o aluno pedir para cancelar, **então** a resposta é 409 `TRANSICAO_INVALIDA` e os saldos não mudam.
- **Dado** um resgate aguardando com a validade vencida e `estornarAoExpirar = true`, **quando** a tarefa diária rodar, **então** ele fica `EXPIRADO` e cada carteira de origem recebe de volta o valor do seu `TrocaDebito`.
- **Dado** o mesmo caso com `estornarAoExpirar = false`, **quando** expirar, **então** os saldos não mudam.
- **Dado** um resgate aguardando, **quando** o aluno cancelar, **então** ele fica `CANCELADO`, os Egos voltam às carteiras de origem e sai o `CupomNotificado(CANCELADO)`.
- **Dado** um resgate com a validade vencida que a tarefa ainda não processou, **quando** a empresa confirmar, **então** a resposta é 409 `CUPOM_EXPIRADO` e o resgate fica `EXPIRADO`.
- **Dado** um resgate `CONFIRMADO`, **quando** a empresa confirmar de novo, **então** a resposta é 409 `CUPOM_USADO`.

## 2.5 Benefícios adicionais — Decorator

### Responsabilidades

| Classe | Responsabilidade | Camada MVC |
|---|---|---|
| `VantagemController` | O cadastro passa a aceitar a lista de benefícios; o catálogo devolve o custo efetivo | Controller |
| `VantagemService` | Montar as ofertas do catálogo pelo `MontadorDeOferta` e gravar os `BeneficioCadastrado` | Model (serviço) |
| `OfertaVantagem` (interface) | O que o sistema sabe de uma vantagem: `custo(data)`, `descricao()`, `beneficios()`, `aoConfirmarUso(ctx)` | Model |
| `VantagemBase` | Envolver a entidade `Vantagem` e devolver os dados dela | Model |
| `BeneficioAdicional` (decorator abstrato) | Guardar a oferta envolvida e repassar tudo a ela | Model |
| `DescontoCategoria`, `EntregaGratuita`, `CashbackMoedas`, `BonusDataComemorativa` | Cada um acrescenta um comportamento | Model |
| `MontadorDeOferta` | Ler os `BeneficioCadastrado` na ordem e montar a cadeia, respeitando o limite somado | Model (serviço) |
| `BeneficioCadastrado` (entidade) | O benefício configurado pela empresa: tipo, valor, categoria, ordem | Model (persistência) |
| Formulário de vantagem e catálogo | Seção "Benefícios adicionais"; custo efetivo e selos de benefício | View |

### Colaborações

```mermaid
%%{init: {'theme': 'base', 'themeVariables': {'primaryColor': '#161415', 'primaryTextColor': '#fbf9fa', 'primaryBorderColor': '#6a4cff', 'secondaryColor': '#3f25c9', 'tertiaryColor': '#161415', 'lineColor': '#6a4cff', 'textColor': '#6a4cff', 'edgeLabelBackground': '#161415', 'clusterBkg': 'transparent', 'clusterBorder': '#6a4cff', 'titleColor': '#6a4cff', 'noteBkgColor': '#3f25c9', 'noteTextColor': '#fbf9fa', 'noteBorderColor': '#6a4cff', 'actorBkg': '#161415', 'actorBorder': '#6a4cff', 'actorTextColor': '#fbf9fa', 'actorLineColor': '#6a4cff', 'signalColor': '#6a4cff', 'signalTextColor': '#6a4cff', 'labelBoxBkgColor': '#161415', 'labelBoxBorderColor': '#6a4cff', 'labelTextColor': '#fbf9fa', 'loopTextColor': '#6a4cff', 'activationBkgColor': '#3f25c9', 'activationBorderColor': '#6a4cff', 'sequenceNumberColor': '#fbf9fa'}, 'themeCSS': 'text.actor-man,text.actor-man tspan{fill:#6a4cff!important}.messageLine0,.messageLine1{stroke-width:1.75px}', 'sequence': {'mirrorActors': false, 'actorMargin': 24, 'width': 130, 'boxMargin': 8, 'messageMargin': 34, 'noteMargin': 10, 'wrap': true, 'diagramMarginX': 16, 'diagramMarginY': 12, 'messageFontSize': 14, 'actorFontSize': 14}}}%%
sequenceDiagram
  actor Aluno
  participant VS as VantagemService
  participant M as MontadorDeOferta
  participant Cfg as ConfiguracaoSistema
  participant B as BonusDataComemorativa
  participant C as CashbackMoedas
  participant V as VantagemBase
  Aluno->>+VS: GET /vantagens (catálogo)
  loop cada vantagem
    VS->>+M: montar(vantagem)
    M->>M: lê BeneficioCadastrado por ordem
    M->>Cfg: percentualMaximoBeneficios()
    M-->>-VS: B(C(V(vantagem)))
    VS->>B: custo(hoje)
    B->>Cfg: datasComemorativas()
    B->>C: custo(hoje)
    C->>V: custo(hoje)
    V-->>C: custo cadastrado
    C-->>B: custo
    B-->>VS: custo reduzido se hoje é comemorativo
  end
  VS-->>-Aluno: custoEfetivo + beneficios
  Note over M,V: na confirmação (2.3), aoConfirmarUso percorre a cadeia<br/>e o CashbackMoedas credita os Egos ao aluno
```

### Decisões de projeto

- **Limite somado**: a soma dos percentuais de `DescontoCategoria` e `BonusDataComemorativa` de uma vantagem não pode passar de `percentualMaximoBeneficios`. Ao gravar, o `VantagemService` recusa com 422 `LIMITE_BENEFICIOS`, apontando o campo `beneficios`. O `MontadorDeOferta` confere de novo ao montar e, se o limite tiver baixado depois do cadastro, aplica só os benefícios na ordem até atingir o limite.
- **Datas comemorativas**: vêm da lista em `ConfiguracaoSistema`, comparando dia e mês no fuso `America/Sao_Paulo` (`egon.fuso`). O `BonusDataComemorativa` reduz `custo × percentual / 100`, arredondado para baixo, e o custo mínimo é 1 Ego.
- **Cashback**: `CashbackMoedas.aoConfirmarUso` devolve ao aluno `egos` do que ele pagou. Os Egos voltam para a carteira do aluno ligada ao professor que mais contribuiu no `TrocaDebito` do resgate (no empate, o de menor id), o resgate guarda o valor devolvido e o extrato mostra o movimento `CASHBACK`. A soma `resgatados` desconta o cashback, então nenhum Ego é criado fora da cota, nunca falta saldo e a conta `emitidos = comProfessores + comAlunos + reservados + resgatados` continua fechando. Ao gravar, o cashback precisa ser menor que o custo da vantagem; se não for, 422 `LIMITE_BENEFICIOS` no campo `beneficios`. Se o custo efetivo do dia for menor ou igual ao cashback, a devolução é limitada a `custo cobrado − 1`.
- **Ordem da cadeia**: a coluna `ordem` define o encadeamento. A `VantagemBase` fica sempre no centro.
- **O decorator não fica na entidade JPA**: ele fica sobre `OfertaVantagem`, e a entidade continua sendo só dados (`Padroes de Projeto.md`).

### Integração

- **DTO**:
  - `VantagemRequest` ganha `beneficios: [{ tipo, valor, categoria }]` (a ordem é a da lista);
  - `VantagemCatalogoResponse` ganha `custoEfetivo: int` e `beneficios: [String]`.
- **Resgate**: `ResgateService.resgatar` cobra `oferta.custo(hoje)`, e o valor cobrado continua gravado em `Troca.valor`.
- **Entidade/tabela nova**: `BeneficioCadastrado` (`beneficio_cadastrado`: `vantagem`, `tipo`, `valor`, `categoria`, `ordem`) e o enum `TipoBeneficio`.
- **Ligação com o 2.3**: a ação da transição para Confirmado chama `oferta.aoConfirmarUso(ctx)`.
- **Erro novo**: `LIMITE_BENEFICIOS` (422).
- **View**:
  - o formulário da empresa ganha a seção "Benefícios adicionais", com adicionar, remover e reordenar;
  - o catálogo mostra o custo efetivo (riscando o cadastrado quando há bônus) e um selo por benefício.

### Critérios de aceite

- **Dado** `percentualMaximoBeneficios = 50` e uma vantagem com `DescontoCategoria` de 30%, **quando** a empresa acrescentar `BonusDataComemorativa` de 30%, **então** a resposta é 422 `LIMITE_BENEFICIOS` e nada é gravado.
- **Dado** uma vantagem de custo 100 com `BonusDataComemorativa` de 20% e hoje cadastrado como data comemorativa, **quando** o catálogo for consultado, **então** `custoEfetivo = 80`, e o `custo` em data comum é 100.
- **Dado** uma vantagem com `CashbackMoedas` de 10 Egos, **quando** a empresa confirmar o uso do cupom, **então** o saldo do aluno aumenta 10, o extrato mostra o movimento `CASHBACK` e a conta de Egos do resumo do admin continua fechando.
- **Dado** uma vantagem de custo 100, **quando** a empresa cadastrar `CashbackMoedas` de 100 Egos, **então** a resposta é 422 `LIMITE_BENEFICIOS` e nada é gravado.
- **Dado** uma vantagem sem benefícios, **quando** o catálogo for consultado, **então** `custoEfetivo = custo` e `beneficios = []`, como hoje.
- **Dado** `EntregaGratuita` e `CashbackMoedas` na mesma vantagem, **quando** o catálogo for consultado, **então** `beneficios` lista os dois, na ordem cadastrada.

## Cronograma

| Entrega | Conteúdo | Data |
|---|---|---|
| Lab05S01 | Escolha das funcionalidades e dos padrões, diagramas de estados e de atividades | 25/11/2026 (entregue) |
| Lab05S02 | Diagrama de Implantação, Diagrama de Classes atualizado, esta especificação e diagramas em Mermaid | 01/12/2026 |
| Lab05S03 — 2.1 | `ConfiguracaoSistema`, `ParametrosSistema`, `GET/PUT /configuracoes`, tela de configurações e clientes migrados | 02/12/2026, manhã |
| Lab05S03 — 2.3 | `Resgate` com os 5 estados, cancelamento, expiração (tarefa e confirmação tardia) e e-mails novos | 02/12/2026, manhã |
| Lab05S03 — 2.5 | Decorators, `MontadorDeOferta`, `BeneficioCadastrado`, formulário e catálogo | 02/12/2026, manhã |
| Entrega final | Validação pelos critérios de aceite acima e apresentação | 02/12/2026, 12:20 (prazo do Canvas) |
