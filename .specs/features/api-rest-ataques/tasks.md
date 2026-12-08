# API REST, Aplicação Web e Integração Tasks

## Execution Protocol (MANDATORY -- do not skip)

Implement these tasks with the `tlc-spec-driven` skill: **activate it by name and follow its Execute flow and Critical Rules.** Do not search for skill files by filesystem path. The skill is the source of truth for the full flow (per-task cycle, sub-agent delegation, the walk, check_proofs, the Verifier and the screens sub-agent).

**If the skill cannot be activated, STOP and tell the user - do not proceed without it.**

---

**Design**: `.specs/features/api-rest-ataques/design.md`
**Status**: Approved
**Approved**: 2026-12-07 - user: "1 Sim. Inicar em linha"
**Build**: `mvn -B -q test-compile`

---

## Test Coverage Matrix

> Generated from codebase, spec and Projeto 1 conventions - confirm before Execute. Guidelines found: none (apenas `CyberinsightExplorerApplicationTests.java` inicial) - strong defaults applied; runner JUnit 5 via `mvn`.

| Code Layer | Required Test Type | Coverage Expectation | Location Pattern | Run Command |
| ---------- | ------------------ | -------------------- | ---------------- | ----------- |
| Regras de domínio e serviço (`HashAtaque`, `ValidadorAtaque`, `I18nConfig`, `GlobalExceptionHandler`, `AtaqueService`) | unit | Todos os ramos; 1:1 com critérios CRUD/FILT/PAG/EST/ERR/I18N/INT; todos os edge cases | `src/test/java/com/ulix11/cyberinsight_explorer/**/*Test.java` | `mvn -B -q test -Dtest=<Classe>` |
| Entidade, repositório e `Specification` (`AtaqueCibernetico`, `AtaqueCiberneticoRepository`, `AtaqueSpecification`) | integration | Schema compatível com Projeto 1 (27 atributos + `deletedAt`), contagem física, exclusão lógica, filtros combinados e estatísticas JPQL com H2 | `src/test/java/com/ulix11/cyberinsight_explorer/**/*Test.java` | `mvn -B -q test -Dtest=<Classe>` |
| Controllers, Segurança, Relatórios Assíncronos, OpenAPI e Web (`AtaqueController`, `RelatorioService`, `RelatorioController`, `SecurityConfig`, `OpenApiConfig`, `index.html`) | integration | Todas as rotas: happy path + edge cases + `400`/`401`/`403`/`404`/`409`/`500` via MockMvc/H2 | `src/test/java/com/ulix11/cyberinsight_explorer/**/*Test.java` | `mvn -B -q test -Dtest=<Classe>` |
| Configuração (`pom.xml`, `application.properties`, `README.md`) | none | - (build gate only) | - | build gate only |

## Gate Check Commands

> Generated from codebase - confirm before Execute. Ambiente com Java 25 e Maven `3.10.0`. Em execução sandbox offline com `~/.m2/repository` somente leitura, utilizar `-o -Daether.syncContext.named.factory=noop` após cache prévio das dependências.

| Gate Level | When to Use | Command |
| ---------- | ----------- | ------- |
| Quick | After tasks with unit tests only | `mvn -B -q test -Dtest=<Classe>` |
| Full | After tasks with integration tests | `mvn -B -q test` |
| Build | After config/docs-only tasks and at the end | `mvn -B -q clean package` |

---

## Execution Plan

### Phase 1: Base e Persistência

```
T1 → T2 → T3 → T4
```

### Phase 2: Regras de Domínio, i18n e Erros

```
T4 → T5 → T6 → T7 → T8
```

### Phase 3: Consulta, Serviços, API REST e Segurança

```
T8 → T9 → T10 → T11 → T12
```

### Phase 4: Relatórios Assíncronos, Web, OpenAPI e Documentação

```
T12 → T13 → T14 → T15 → T16 → T17
```

---

## Task Breakdown

### T1: Configurar dependências no pom.xml

**What**: adicionar `com.h2database:h2` (test), `spring-boot-docker-compose` (optional) e `org.springdoc:springdoc-openapi-starter-webmvc-ui` `3.x` compatível com Spring Boot `4.2.0`
**Where**: `pom.xml`
**Depends on**: None
**Reuses**: `pom.xml` existente e dependências do Projeto 1
**Requirement**: DOC-01, DOC-02

**Done when**:

- [x] Dependências resolvidas e projeto compila em Java 25 / Spring Boot `4.2.0`
- [x] Gate check passes: `mvn -B -q test-compile`

**Tests**: none
**Gate**: build

**Commit**: `build: adiciona H2, docker-compose e springdoc-openapi ao pom.xml`

---

### T2: Configurar datasources PostgreSQL e H2

**What**: configurar `application.properties` para PostgreSQL `cyberinsight` (`localhost:5432`, `cyberinsight`/`cyberinsight`, overrides `DB_URL`, `DB_USER`, `DB_PASSWORD`, `ddl-auto=update`) e `src/test/resources/application.properties` com H2 em memória (`create-drop`), corrigindo `CyberinsightExplorerApplicationTests#contextLoads`
**Where**: `src/main/resources/application.properties`
**Depends on**: T1
**Reuses**: propriedades de datasource do Projeto 1
**Requirement**: API-02, INT-01

**Done when**:

- [x] `application.properties` de runtime aponta para o PostgreSQL do Projeto 1 e `src/test/resources/application.properties` configura H2 em memória
- [x] `CyberinsightExplorerApplicationTests#contextLoads` passa em H2
- [x] Gate check passes: `mvn -B -q clean package`

**Tests**: none
**Gate**: build

**Commit**: `feat: configura datasource PostgreSQL compartilhado e H2 para testes`

---

### T3: Modelar entidade AtaqueCibernetico compatível com Projeto 1

**What**: criar `AtaqueCibernetico` mapeando `ataque_cibernetico` (`uk_ataque_hash`, 27 atributos do Projeto 1 com `TEXT` em `payloadData` e `deviceInformation`) mais `deletedAt` (`LocalDateTime` anulável)
**Where**: `src/main/java/com/ulix11/cyberinsight_explorer/model/AtaqueCibernetico.java`
**Depends on**: T2
**Reuses**: metamodelo de `AtaqueCibernetico` do Projeto 1
**Requirement**: API-02, CRUD-02, INT-01

**Done when**:

- [x] `AtaqueCiberneticoTest` (H2) valida 28 atributos persistentes (27 do Projeto 1 + `deletedAt` anulável), `TEXT` em `payloadData`/`deviceInformation` e persistência sem truncamento
- [x] Gate check passes: `mvn -B -q test -Dtest=AtaqueCiberneticoTest`
- [x] Test count: 2 tests pass (no silent deletions)

**Tests**: integration
**Gate**: full

**Commit**: `feat: modela entidade AtaqueCibernetico compatível com Projeto 1`

---

### T4: Criar AtaqueCiberneticoRepository e projeção de estatísticas

**What**: criar `AtaqueCiberneticoRepository` (`JpaRepository` + `JpaSpecificationExecutor`) com `countTotalFisico()`, `findByIdAndDeletedAtIsNull(Long)`, `existsByHash(String)`, `existsByHashAndIdNot(String, Long)` e consulta JPQL `buscarEstatisticasPorTipoAtaque()` sobre registros ativos (`EstatisticaAtaqueDto`)
**Where**: `src/main/java/com/ulix11/cyberinsight_explorer/repository/AtaqueCiberneticoRepository.java`
**Depends on**: T3
**Reuses**: T3
**Requirement**: CRUD-01, CRUD-02, EST-01, INT-01

**Done when**:

- [x] `AtaqueCiberneticoRepositoryTest` (H2) valida contagem física incluindo excluídos, ocultação de `deletedAt != null`, `existsByHash` e agrupamento SQL por `attackType` apenas de ativos
- [x] Gate check passes: `mvn -B -q test -Dtest=AtaqueCiberneticoRepositoryTest`
- [x] Test count: 4 tests pass (no silent deletions)

**Tests**: integration
**Gate**: full

**Commit**: `feat: cria AtaqueCiberneticoRepository com contagem física e estatísticas`

---

### T5: Implementar HashAtaque equivalente ao Projeto 1

**What**: implementar cálculo determinístico SHA-256 hexadecimal das 25 colunas separadas por `\u001f`, idêntico ao `HashRegistro` do Projeto 1
**Where**: `src/main/java/com/ulix11/cyberinsight_explorer/service/HashAtaque.java`
**Depends on**: T4
**Reuses**: algoritmo `HashRegistro` do Projeto 1
**Requirement**: CRUD-01, INT-01

**Done when**:

- [x] `HashAtaqueTest` confirma determinismo, distinção `("ab","c")` vs `("a","bc")` e igualdade exata com o hash gerado pelo Projeto 1 no 1º registro de referência
- [x] Gate check passes: `mvn -B -q test -Dtest=HashAtaqueTest`
- [x] Test count: 3 tests pass (no silent deletions)

**Tests**: unit
**Gate**: quick

**Commit**: `feat: implementa HashAtaque compatível com HashRegistro do Projeto 1`

---

### T6: Implementar ValidadorAtaque para os 7 campos tipados

**What**: validar os 7 campos tipados obrigatórios (`timestamp` `yyyy-MM-dd HH:mm:ss`, IPv4 em `sourceIp`/`destinationIp`, portas `0..65535`, `packetLength >= 0`, `anomalyScores >= 0` finito) aceitando vazio nos 18 textos
**Where**: `src/main/java/com/ulix11/cyberinsight_explorer/service/ValidadorAtaque.java`
**Depends on**: T5
**Reuses**: regras `ValidadorFormato` do Projeto 1
**Requirement**: CRUD-01, ERR-01, INT-01

**Done when**:

- [x] `ValidadorAtaqueTest` valida registro válido (inclusive textos vazios) e rejeita timestamp inválido, IP inválido, portas `<0` ou `>65535`, `packetLength < 0`, `anomalyScores` negativo/`NaN`/`Infinity` e campos tipados ausentes
- [x] Gate check passes: `mvn -B -q test -Dtest=ValidadorAtaqueTest`
- [x] Test count: 8 tests pass (no silent deletions)

**Tests**: unit
**Gate**: quick

**Commit**: `feat: implementa ValidadorAtaque equivalente ao Projeto 1`

---

### T7: Configurar internacionalização i18n (pt-BR e en)

**What**: configurar `I18nConfig` (`ResourceBundleMessageSource` + resolver híbrido `Accept-Language` e `?lang=`) junto aos bundles `messages_pt_BR.properties` e `messages_en.properties`
**Where**: `src/main/java/com/ulix11/cyberinsight_explorer/config/I18nConfig.java`
**Depends on**: T6
**Reuses**: padrão Spring `MessageSource`
**Requirement**: I18N-01, ERR-01

**Done when**:

- [x] `I18nConfigTest` confirma resolução de mensagens em `pt-BR` (padrão) e `en` para a mesma chave de erro (inclusive mensagem da 1ª etapa não realizada)
- [x] Gate check passes: `mvn -B -q test -Dtest=I18nConfigTest`
- [x] Test count: 3 tests pass (no silent deletions)

**Tests**: unit
**Gate**: quick

**Commit**: `feat: configura i18n com MessageSource em pt-BR e en`

---

### T8: Implementar tratamento global de erros HTTP localizados

**What**: criar `GlobalExceptionHandler` (`@RestControllerAdvice`, exceções de domínio `PrimeiraEtapaNaoRealizadaException`, `RecursoNaoEncontradoException`, `HashDuplicadoException`, `FiltroInvalidoException`, `ValidacaoAtaqueException` e `ErroApiDto`) mapeando `400`, `404`, `409`, `500` e `503` com mensagens localizadas
**Where**: `src/main/java/com/ulix11/cyberinsight_explorer/exception/GlobalExceptionHandler.java`
**Depends on**: T7
**Reuses**: T7 (`MessageSource`)
**Requirement**: ERR-01, INT-01

**Done when**:

- [x] `GlobalExceptionHandlerTest` valida payload `ErroApiDto` e status `400`, `404`, `409`, `500` (inclusive 1ª etapa não realizada sem vazar stack trace) e `503` (falha de banco) em `pt-BR` e `en`
- [x] Gate check passes: `mvn -B -q test -Dtest=GlobalExceptionHandlerTest`
- [x] Test count: 5 tests pass (no silent deletions)

**Tests**: unit
**Gate**: quick

**Commit**: `feat: implementa GlobalExceptionHandler com códigos HTTP e i18n`

---

### T9: Implementar AtaqueSpecification para filtros combinados

**What**: construir `AtaqueSpecification` combinando `deletedAt IS NULL` com os 10 filtros opcionais (`attackType`, `severityLevel`, `protocol`, `actionTaken`, `sourceIp`, `destinationIp`, `dataInicio`, `dataFim`, `scoreMin`, `scoreMax`)
**Where**: `src/main/java/com/ulix11/cyberinsight_explorer/repository/AtaqueSpecification.java`
**Depends on**: T8
**Reuses**: T3, T4
**Requirement**: FILT-01, CRUD-02

**Done when**:

- [x] `AtaqueSpecificationTest` (H2) comprova combinação simultânea de múltiplos filtros, retorno de todos os ativos quando sem filtros e exclusão de registros com `deletedAt != null`
- [x] Gate check passes: `mvn -B -q test -Dtest=AtaqueSpecificationTest`
- [x] Test count: 4 tests pass (no silent deletions)

**Tests**: integration
**Gate**: full

**Commit**: `feat: implementa AtaqueSpecification para filtros combinados`

---

### T10: Implementar AtaqueService com regra da 1ª etapa, CRUD e estatísticas

**What**: implementar `AtaqueService` com verificação física da 1ª etapa (`countTotalFisico() == 0` ou tabela ausente -> `PrimeiraEtapaNaoRealizadaException` HTTP `500`), paginação limitada (`1 <= size <= 100`, `page >= 0`), validação de intervalos (`dataInicio <= dataFim`, `scoreMin <= scoreMax`), criação/atualização com `ValidadorAtaque`/`HashAtaque`, exclusão lógica e estatísticas
**Where**: `src/main/java/com/ulix11/cyberinsight_explorer/service/AtaqueService.java`
**Depends on**: T9
**Reuses**: T4, T5, T6, T8, T9
**Requirement**: API-02, CRUD-01, CRUD-02, FILT-01, PAG-01, EST-01, INT-01

**Done when**:

- [x] `AtaqueServiceTest` cobre: erro `PrimeiraEtapaNaoRealizadaException` quando físico = 0; lista vazia quando físico > 0 e todos excluídos; `POST` com hash e `409` duplicado; `PUT` atualizando hash; `DELETE` preenchendo `deletedAt`; rejeição de `size`/`page`/intervalos inválidos; estatísticas
- [x] Gate check passes: `mvn -B -q test -Dtest=AtaqueServiceTest`
- [x] Test count: 8 tests pass (no silent deletions)

**Tests**: unit
**Gate**: quick

**Commit**: `feat: implementa AtaqueService com CRUD, exclusão lógica e regra da 1ª etapa`

---

### T11: Implementar AtaqueController e DTOs REST

**What**: expor `GET /api/ataques`, `GET /api/ataques/{id}`, `POST /api/ataques` (`201` + `Location`), `PUT /api/ataques/{id}`, `DELETE /api/ataques/{id}` (`204`) e `GET /api/ataques/estatisticas` usando `AtaqueRequestDto`, `AtaqueResponseDto`, `AtaqueFiltroDto` e `EstatisticaAtaqueDto`
**Where**: `src/main/java/com/ulix11/cyberinsight_explorer/controller/AtaqueController.java`
**Depends on**: T10
**Reuses**: T10
**Requirement**: API-01, API-02, CRUD-01, CRUD-02, FILT-01, PAG-01, EST-01, ERR-01

**Done when**:

- [x] `AtaqueControllerTest` (MockMvc + H2) valida todos os endpoints, HTTP `500` quando tabela sem registros da 1ª etapa, HTTP `200`/`201`/`204`/`400`/`404`/`409`, paginação (`content`, `totalElements`, `totalPages`, `number`, `size`), filtros combinados e estatísticas
- [x] Gate check passes: `mvn -B -q test -Dtest=AtaqueControllerTest`
- [x] Test count: 10 tests pass (no silent deletions)

**Tests**: integration
**Gate**: full

**Commit**: `feat: expõe AtaqueController REST com CRUD, filtros, paginação e estatísticas`

---

### T12: Configurar Spring Security Basic Auth (USER e ADMIN)

**What**: implementar `SecurityConfig` com dois usuários em memória (`user`/`ROLE_USER` e `admin`/`ROLE_ADMIN`), exigindo autenticação em `/api/**`, restringindo `POST`/`PUT`/`DELETE` em `/api/ataques/**` a `ADMIN`, liberando `/`, `/index.html`, `/swagger-ui/**`, `/swagger-ui.html`, `/v3/api-docs/**` e devolvendo JSON localizado para `401` e `403`
**Where**: `src/main/java/com/ulix11/cyberinsight_explorer/security/SecurityConfig.java`
**Depends on**: T11
**Reuses**: T7 (`MessageSource`), `ErroApiDto`
**Requirement**: SEC-01, ERR-01, I18N-01

**Done when**:

- [x] `SecurityConfigTest` (MockMvc) comprova: sem credenciais em `/api/ataques` -> `401` JSON; `USER` em `GET /api/ataques` e `/api/relatorios` -> autorizado; `USER` em `POST`/`PUT`/`DELETE /api/ataques` -> `403` JSON; `ADMIN` em escrita -> autorizado; `/index.html` e `/v3/api-docs` acessíveis sem login
- [x] Gate check passes: `mvn -B -q test -Dtest=SecurityConfigTest`
- [x] Test count: 6 tests pass (no silent deletions)

**Tests**: integration
**Gate**: full

**Commit**: `feat: configura Spring Security Basic Auth com papéis USER e ADMIN`

---

### T13: Implementar RelatorioService assíncrono com CompletableFuture

**What**: implementar `RelatorioService` com `ExecutorService` dedicado e `ConcurrentHashMap<String, RelatorioJobDto>`, verificando a 1ª etapa (`countTotalFisico() == 0` -> `PrimeiraEtapaNaoRealizadaException` HTTP `500`) antes de agendar `CompletableFuture`, gerando resumo + registros ativos filtrados e exportação CSV UTF-8
**Where**: `src/main/java/com/ulix11/cyberinsight_explorer/service/RelatorioService.java`
**Depends on**: T12
**Reuses**: T4, T8, T9, T10
**Requirement**: REL-01, CRUD-02, INT-01

**Done when**:

- [x] `RelatorioServiceTest` (H2) comprova estado inicial `PENDENTE`, transição até `CONCLUIDO` sem incluir excluídos logicamente, falha gravada como `ERRO`, `PrimeiraEtapaNaoRealizadaException` se tabela sem registros e geração de CSV
- [x] Gate check passes: `mvn -B -q test -Dtest=RelatorioServiceTest`
- [x] Test count: 5 tests pass (no silent deletions)

**Tests**: integration
**Gate**: full

**Commit**: `feat: implementa RelatorioService assíncrono com CompletableFuture e Threads`

---

### T14: Expor RelatorioController REST

**What**: implementar `POST /api/relatorios` (`202 Accepted` com `jobId`), `GET /api/relatorios/{jobId}` (`200 OK` ou `404` se inexistente) e `GET /api/relatorios/{jobId}/csv` (`200 OK` `text/csv`)
**Where**: `src/main/java/com/ulix11/cyberinsight_explorer/controller/RelatorioController.java`
**Depends on**: T13
**Reuses**: T13
**Requirement**: REL-01, ERR-01, INT-01

**Done when**:

- [x] `RelatorioControllerTest` (MockMvc + H2) valida `POST /api/relatorios` -> `202`, `POST` sem dados da 1ª etapa -> `500`, `GET /{jobId}` até `CONCLUIDO`, `GET /{jobId}` desconhecido -> `404` e download `/csv`
- [x] Gate check passes: `mvn -B -q test -Dtest=RelatorioControllerTest`
- [x] Test count: 5 tests pass (no silent deletions)

**Tests**: integration
**Gate**: full

**Commit**: `feat: expõe RelatorioController para geração e consulta assíncrona`

---

### T15: Configurar documentação OpenAPI 3

**What**: configurar `OpenApiConfig` com título, descrição, versão e `@SecurityScheme` `basicAuth` para os endpoints REST do Projeto 2
**Where**: `src/main/java/com/ulix11/cyberinsight_explorer/config/OpenApiConfig.java`
**Depends on**: T14
**Reuses**: controllers de T11 e T14
**Requirement**: DOC-01

**Done when**:

- [x] `OpenApiConfigTest` (MockMvc) verifica `GET /v3/api-docs` retornando HTTP `200` com paths `/api/ataques`, `/api/ataques/estatisticas`, `/api/relatorios` e esquema `basicAuth`
- [x] Gate check passes: `mvn -B -q test -Dtest=OpenApiConfigTest`
- [x] Test count: 2 tests pass (no silent deletions)

**Tests**: integration
**Gate**: full

**Commit**: `feat: configura OpenAPI 3 e Swagger UI`

---

### T16: Criar página Web HTML + JavaScript consumindo a API

**What**: criar página estática `index.html` (`HTML` + `JavaScript` puro) com login HTTP Basic (`user`/`admin`), seletor de idioma (`pt-BR`/`en`), tabela paginada com os 10 filtros combinados, painel de estatísticas por `attackType`, formulário de criação/edição/exclusão lógica e painel de geração/polling/download de relatórios assíncronos
**Where**: `src/main/resources/static/index.html`
**Depends on**: T15
**Reuses**: endpoints de T11, T14 e i18n de T7
**Requirement**: WEB-01, I18N-01

**Done when**:

- [x] `WebPageTest` (MockMvc) verifica `GET /` e `GET /index.html` retornando HTTP `200` (`text/html`) contendo os controles de login, filtros, paginação, estatísticas, CRUD, idioma e relatório assíncrono
- [x] Gate check passes: `mvn -B -q test -Dtest=WebPageTest`
- [x] Test count: 2 tests pass (no silent deletions)

**Tests**: integration
**Gate**: full

**Commit**: `feat: adiciona página Web HTML e JavaScript integrada à API`

---

### T17: Documentar integração no README.md e atualizar context.md

**What**: escrever `README.md` com pré-requisitos, subida do PostgreSQL via `compose.yaml` do Projeto 1, execução sequencial Projeto 1 -> Projeto 2, credenciais `user`/`admin`, referência aos endpoints e OpenAPI, comandos `mvn test` e roteiro de demonstração integrada (incluindo o comportamento HTTP `500` caso a 1ª etapa não tenha rodado); atualizar `context.md` com evidências finais
**Where**: `README.md`
**Depends on**: T16
**Reuses**: `README_projeto01.md` e `context.md`
**Requirement**: DOC-02, INT-01

**Done when**:

- [x] `README.md` documenta integração passo a passo entre Projeto 1 e Projeto 2, `mvn test`, `/swagger-ui.html`, credenciais e comportamento sem a 1ª etapa
- [x] Gate check passes: `mvn -B -q clean package`

**Tests**: none
**Gate**: build

**Commit**: `docs: documenta integração Projeto 1 e Projeto 2 no README`

---

## Checks

**C1** - `GET /api/ataques` autenticado responde HTTP `200` com registros reais persistidos em `ataque_cibernetico` (API-01, AC 1; API-02, AC 1)
Proof: `mvn -B -q test -Dtest=AtaqueControllerTest#listaAtaquesPaginadosComSucesso`

**C2** - `GET /api/ataques/{id}` retorna HTTP `200` com `id`, `hash`, os 25 atributos e metadados de exclusão lógica (API-02, AC 2; CRUD-01, AC 2)
Proof: `mvn -B -q test -Dtest=AtaqueControllerTest#buscaAtaqueAtivoPorId`

**C3** - `GET /api/ataques/{id}` retorna HTTP `404` JSON padronizado para `id` inexistente ou excluído logicamente (CRUD-01, AC 3; ERR-01, AC 3)
Proof: `mvn -B -q test -Dtest=AtaqueControllerTest#retorna404ParaInexistenteOuExcluido`

**C4** - `POST /api/ataques` por `ADMIN` valida campos, gera `hash` SHA-256 `\u001f` igual ao Projeto 1 e retorna HTTP `201` com `Location` (CRUD-01, AC 4; INT-01, AC 4)
Proof: `mvn -B -q test -Dtest=AtaqueControllerTest#criaAtaqueComHashCompativel,SecurityConfigTest#adminCriaAtaqueComHashSha256Compativel`

**C5** - `POST /api/ataques` com `hash` já existente retorna HTTP `409` sem duplicar linha (CRUD-01, AC 5; INT-01, AC 5)
Proof: `mvn -B -q test -Dtest=AtaqueControllerTest#rejeitaHashDuplicadoCom409`

**C6** - `PUT /api/ataques/{id}` por `ADMIN` atualiza registro ativo, recalcula `hash` e retorna HTTP `200` (CRUD-01, AC 6)
Proof: `mvn -B -q test -Dtest=AtaqueControllerTest#atualizaAtaqueERecalculaHash`

**C7** - `DELETE /api/ataques/{id}` por `ADMIN` preenche `deleted_at` sem apagar fisicamente a linha e retorna HTTP `204` (CRUD-02, AC 7)
Proof: `mvn -B -q test -Dtest=AtaqueControllerTest#excluiLogicamenteSemRemoverDoBanco`

**C8** - Registros excluídos logicamente ficam ocultos em listagens, `GET /{id}`, estatísticas e relatórios assíncronos (CRUD-02, AC 8)
Proof: `mvn -B -q test -Dtest=AtaqueControllerTest#ocultaRegistrosExcluidosEmTodosOsFluxos`

**C9** - `POST`/`PUT` com campo tipado inválido ou negativo retorna HTTP `400` localizado (ERR-01, AC 9)
Proof: `mvn -B -q test -Dtest=AtaqueControllerTest#retorna400QuandoPayloadInvalido`

**C10** - `GET /api/ataques` combina os filtros opcionais simultaneamente sobre ativos (FILT-01, AC 1)
Proof: `mvn -B -q test -Dtest=AtaqueSpecificationTest#combinaMultiplosFiltrosSobreAtivos,AtaqueControllerTest#combinaTodosOsDezFiltrosViaHttp`

**C11** - Intervalo de filtro inválido (`dataInicio > dataFim` ou `scoreMin > scoreMax`) retorna HTTP `400` localizado (FILT-01, AC 2; ERR-01, AC 2)
Proof: `mvn -B -q test -Dtest=AtaqueControllerTest#retorna400ParaIntervaloDeFiltroInvalido`

**C12** - `GET /api/ataques` retorna resposta paginada (`content`, `totalElements`, `totalPages`, `number`, `size`) limitada a `1..100` (PAG-01, AC 3)
Proof: `mvn -B -q test -Dtest=AtaqueControllerTest#paginaComLimiteEntre1E100`

**C13** - `GET /api/ataques/estatisticas` retorna agregação SQL por `attackType` apenas sobre ativos (EST-01, AC 4)
Proof: `mvn -B -q test -Dtest=AtaqueCiberneticoRepositoryTest#agregaEstatisticasPorTipoApenasAtivos`

**C14** - Requisição sem credenciais a `/api/**` retorna HTTP `401` JSON (SEC-01, AC 1)
Proof: `mvn -B -q test -Dtest=SecurityConfigTest#rejeitaRequisicaoSemAutenticacaoCom401`

**C15** - Usuário `USER` em `POST`/`PUT`/`DELETE /api/ataques/**` recebe HTTP `403`, e é autorizado em `GET` e `/api/relatorios/**` (SEC-01, AC 2; SEC-01, AC 3)
Proof: `mvn -B -q test -Dtest=SecurityConfigTest#aplicaAutorizacaoPorPapelUserEAdmin`

**C16** - Falha inesperada ou indisponibilidade do banco retorna HTTP `500`/`503` JSON sem stack trace (ERR-01, AC 4)
Proof: `mvn -B -q test -Dtest=GlobalExceptionHandlerTest#trataErroBanco503EInesperado500SemStackTrace`

**C17** - Entidade com `deleted_at` anulável e `HashAtaque` preservam compatibilidade total com `ataque_cibernetico` do Projeto 1 (INT-01, AC 5)
Proof: `mvn -B -q test -Dtest=HashAtaqueTest#geraMesmoHashDoProjeto1,AtaqueCiberneticoTest#temVinteEOitoAtributosComTextEDeletedAtAnulavel`

**C18** - Quando `ataque_cibernetico` está ausente ou com `0` registros físicos, `GET /api/ataques`, `GET /api/ataques/estatisticas` e `POST /api/relatorios` retornam HTTP `500` esclarecendo que a primeira etapa não foi realizada (INT-01, AC 6)
Proof: `mvn -B -q test -Dtest=AtaqueControllerTest#retorna500QuandoPrimeiraEtapaNaoRealizada,RelatorioControllerTest#retorna500QuandoPrimeiraEtapaNaoRealizada,AtaqueServiceTest#lancaPrimeiraEtapaNaoRealizadaQuandoTabelaVaziaOuInexistente`

**C19** - `POST /api/relatorios` agenda `CompletableFuture` e retorna HTTP `202` com `jobId`, enquanto `GET /api/relatorios/{jobId}` devolve `CONCLUIDO` e payload filtrado (REL-01, AC 1; REL-01, AC 2)
Proof: `mvn -B -q test -Dtest=RelatorioControllerTest#geraEConsultaRelatorioAssincrono`

**C20** - Falha no processamento assíncrono grava status `ERRO` com mensagem localizada sem derrubar a aplicação (REL-01, AC 3)
Proof: `mvn -B -q test -Dtest=RelatorioServiceTest#registraEstadoErroQuandoProcessamentoFalha`

**C21** - `Accept-Language` / `?lang=` alterna mensagens entre `pt-BR` e `en` via `MessageSource` (I18N-01, AC 4)
Proof: `mvn -B -q test -Dtest=I18nConfigTest#resolveMensagensEmPtBrEEn,I18nConfigTest#resolveLocalePorQueryParamLangOuAcceptLanguage`

**C22** - `GET /index.html` entrega página Web `HTML`+`JS` com os controles da API e `/v3/api-docs` expõe OpenAPI 3 com `basicAuth` (WEB-01, AC 5; DOC-01, AC 6)
Proof: `mvn -B -q test -Dtest=WebPageTest,OpenApiConfigTest`

**C23** - `mvn clean package` compila e aprova toda a suíte, e `README.md` documenta integração Projeto 1 + Projeto 2 e `mvn test` (DOC-02, AC 7)
Proof: `mvn -B -q clean package && grep -q "cyberinsight-data-engine" README.md && grep -q "mvn test" README.md`

---

## Handoff

**Settled mid-build:** Spec aprovada em `2026-12-07` (`"1. Sim; 2. Sim; 3. Sim"`); `design.md` e `tasks.md` aprovados (`"1 Sim. Inicar em linha"`); ajuste de `**Build**:` para `mvn -B -q test-compile` aprovado pelo usuário (`"1"`) mantendo `mvn -B -q clean package` em `C23` e no gate `Build` após `T2`.
**Dispatched:** verifier at ce52d5b (returned)
**Walked:** none
