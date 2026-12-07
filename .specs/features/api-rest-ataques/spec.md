# API REST, Aplicação Web e Integração (CyberInsight Explorer) Specification

**Approved**: 2026-12-07 - user: "1. Sim; 2. Sim; 3. Sim"

## Problem Statement

O Projeto 1 (`cyberinsight-data-engine`) já lê o CSV `cybersecurity_attacks.csv` (25 colunas), valida os campos tipados e persiste os registros na tabela `ataque_cibernetico` do PostgreSQL, mas não expõe interface HTTP nem recursos de consulta, gerenciamento ou visualização. O Projeto 2 (`cyberinsight-explorer`) deve fornecer uma aplicação Web com API REST simples e funcional, adequada a um trabalho universitário, que se integre ao banco alimentado pelo Projeto 1 para consultar, filtrar, paginar, gerenciar com exclusão lógica, extrair estatísticas, gerar relatórios assíncronos e visualizar os registros com segurança, i18n e documentação OpenAPI.

## Natureza Acadêmica e Diretriz de Simplicidade

Este projeto faz parte de uma atividade acadêmica de faculdade (Projeto 2 em `.devtemp/Descricao_Projeto02.md`) complementar ao Projeto 1 (`.devtemp/Descricao_Projeto01.md`).

- A solução deve ser simples, funcional e organizada, atendendo aos 10 itens do enunciado sem complexidade ou abstrações desnecessárias.
- Não alterar arquivos nem o comportamento do Projeto 1 (`cyberinsight-data-engine`).
- A integração entre Projeto 1 e Projeto 2 ocorre de forma desacoplada pelo banco PostgreSQL compartilhado (`cyberinsight`, tabela `ataque_cibernetico`), preservando a responsabilidade de cada aplicação.

## Goals

- [ ] Expor API REST funcional conectada ao banco PostgreSQL compartilhado com o Projeto 1, retornando registros reais de `ataque_cibernetico` em JSON.
- [ ] Permitir operações CRUD completas com exclusão lógica compatível com futuras reexecuções do Projeto 1.
- [ ] Disponibilizar consultas com filtros combinados, paginação (`Pageable`) e estatísticas agrupadas por tipo de ataque (`attackType`).
- [ ] Proteger os endpoints com Spring Security (autenticação e autorização básica) e tratar erros com códigos HTTP padronizados e mensagens internacionalizadas (`i18n`).
- [ ] Gerar relatórios de forma assíncrona (`CompletableFuture` / `Threads`) e oferecer página Web estática (`HTML` + `JavaScript`) que consuma a API.
- [ ] Garantir integração funcional entre Projeto 1 e Projeto 2, com testes automatizados, documentação OpenAPI e guia de demonstração ponta a ponta.

## Out of Scope

Explicitly excluded. Documented to prevent scope creep.

| Feature | Reason |
| ------- | ------ |
| Importação de arquivos CSV dentro do Projeto 2 | Responsabilidade exclusiva do Projeto 1 (`cyberinsight-data-engine`) |
| Alterações no código ou schema do Projeto 1 | Restrição explícita do projeto: não modificar o Projeto 1 |
| JWT, OAuth2, cadastro dinâmico de usuários ou RBAC avançado | Item 06 pede autenticação e autorização básica adequada a projeto universitário |
| Mensageria externa (RabbitMQ/Kafka) ou persistência de jobs em banco | Item 08 pede `Threads` e `CompletableFuture`; controle em memória é suficiente |
| Frameworks SPA (React, Angular, Vue) ou SSR complexo (Thymeleaf) | Item 09 especifica `HTML` e `JavaScript` consumindo a API REST |
| Migrações Flyway/Liquibase, cache distribuído ou deploy em nuvem | Não constam no enunciado e contrariam a diretriz de simplicidade |

---

## Assumptions & Open Questions

Every ambiguity is resolved or recorded here - nothing is left silently unclear.

| Assumption / decision | Chosen default | Rationale | Confirmed? |
| --------------------- | -------------- | --------- | ---------- |
| Modelo de integração com o Projeto 1 | Compartilhamento do PostgreSQL `cyberinsight` (`localhost:5432`, usuário/senha `cyberinsight`, tabela `ataque_cibernetico`), mantendo o Projeto 1 como ingestor CLI e o Projeto 2 como API REST + Web | O Projeto 1 não possui camada Web/API (`CommandLineRunner`); compartilhar o banco é a integração mais simples e compatível | y - user: "1. sim" |
| Compatibilidade da exclusão lógica com o Projeto 1 | Adicionar coluna anulável `deleted_at` (`TIMESTAMP NULL`, onde `NULL` = ativo) na entidade do Projeto 2, com `ddl-auto=update` | Se a coluna fosse `NOT NULL` sem default, o `ddl-auto=update` falharia em dados já importados e novos `INSERT`s do Projeto 1 quebrariam | y - user: "1. sim" |
| Geração de `hash` e validação em `POST`/`PUT` | Reaplicar no Projeto 2 as mesmas regras de validação dos 7 campos tipados e o cálculo de `hash` SHA-256 com separador `\u001f` usado no Projeto 1 | A tabela `ataque_cibernetico` tem `hash NOT NULL` com `uk_ataque_hash`; manter visibilidade de excluídos oculta sem restauração | y - user: "2. Usar o Recomendado" |
| Conjunto de filtros combinados (item 04) | Filtrar por `attackType`, `severityLevel`, `protocol`, `actionTaken`, `sourceIp`, `destinationIp`, intervalo de `timestamp` (`dataInicio`/`dataFim`) e faixa de `anomalyScores` (`scoreMin`/`scoreMax`), com `size` `1..100` (padrão `20`, `400` se inválido) | Cobre os principais atributos analíticos sem expor 25 parâmetros desnecessários | y - user: "3. Recomendado" |
| Perfis e regras de autenticação (item 06) | HTTP Basic com dois usuários em memória (`USER` para leitura/estatísticas/relatórios e `ADMIN` para CRUD); página estática (`/`, `/index.html`) e OpenAPI (`/swagger-ui/**`, `/v3/api-docs/**`) públicos | Atende autenticação e autorização básica sem exigir tabela de usuários | y - user: "4. Dois usuários em memória" |
| Formato e fluxo do relatório assíncrono (item 08) | `POST /api/relatorios` retorna `202 Accepted` com `jobId` em memória (`CompletableFuture`), `GET /api/relatorios/{id}` consulta status e resultado JSON/CSV | Demonstra `Threads`/`CompletableFuture` de forma simples e testável | y - user: "5. Recomendado" |
| Ausência de dados da 1ª etapa (Projeto 1 não executado) | Quando `ataque_cibernetico` não existir ou tiver `0` registros físicos, `GET /api/ataques`, `GET /api/ataques/estatisticas` e `POST /api/relatorios` retornam HTTP `500` esclarecendo que a primeira etapa não foi realizada | Evita falso positivo de lista vazia ou geração de relatório sem ingestão prévia do Projeto 1 | y - user: "2. Sim" |
| Idiomas do i18n e página Web (item 09) | `pt-BR` (padrão) e `en` via `MessageSource` (`Accept-Language` ou `?lang=`), com página estática em `src/main/resources/static/index.html` | Alinhado a `Java i18n, HTML, JavaScript` e `spring-boot-starter-webmvc` | y - user: "1. Sim" |
| Testes automatizados e H2 | JUnit 5 + Spring Boot Test + MockMvc + H2 em memória em `src/test/resources/application.properties`; runtime em PostgreSQL | Mesmo padrão validado no Projeto 1, sem depender de servidor externo nos testes | n |
| Banco em desenvolvimento local / Codespaces | Reutilizar o `compose.yaml` do Projeto 1 (`cyberinsight-postgres` na porta `5432`) e/ou fornecer `compose.yaml` compatível documentado no README | Facilita subir o ambiente integrado no GitHub Codespaces | n |
| Dependência OpenAPI no Spring Boot `4.2.0` | Adotar `springdoc-openapi-starter-webmvc-ui` `3.x` compatível com Spring Boot 4 (a validar na fase de Design/T1) | Necessário para atender `OpenAPI` (item 10) com Spring Boot `4.2.0` | n |

**Open questions:** none - all resolved or logged above (required before the spec is confirmed).

---

## User Stories

### P1: API REST conectada ao PostgreSQL com CRUD e exclusão lógica ⭐ MVP

**User Story**: As a analista de segurança, I want consultar, criar, atualizar e excluir logicamente registros de ataques cibernéticos via API REST so that os dados importados pelo Projeto 1 possam ser gerenciados sem perda física do histórico.

**Why P1**: Entrega a base da aplicação Web/REST (itens 01, 02, 03 e 07) e viabiliza a leitura e escrita compatível na tabela `ataque_cibernetico` do Projeto 1.

**Acceptance Criteria** (each line is one EARS pattern):

1. WHEN a client sends `GET /api/ataques` with valid credentials THEN the system SHALL respond with HTTP `200` and a JSON payload containing persisted records from `ataque_cibernetico`  <!-- API-01, API-02 -->
2. WHEN a client sends `GET /api/ataques/{id}` for an active record THEN the system SHALL return HTTP `200` and the JSON representation with `id`, `hash`, the 25 attack attributes and logical-deletion metadata  <!-- API-02, CRUD-01 -->
3. IF a client requests `GET /api/ataques/{id}` for a nonexistent or logically deleted `id` THEN the system SHALL return HTTP `404` with a standardized JSON error body  <!-- CRUD-01, ERR-01 -->
4. WHEN an authorized `ADMIN` sends `POST /api/ataques` with valid typed fields THEN the system SHALL compute the SHA-256 `hash`, persist the record in `ataque_cibernetico` and return HTTP `201` with the created JSON and `Location` header  <!-- CRUD-01, INT-01 -->
5. IF a `POST /api/ataques` payload produces a `hash` already present in `ataque_cibernetico` THEN the system SHALL reject the request with HTTP `409` and not insert a duplicate row  <!-- CRUD-01, INT-01 -->
6. WHEN an authorized `ADMIN` sends `PUT /api/ataques/{id}` with valid fields for an active record THEN the system SHALL update the record, recalculate `hash` and return HTTP `200` with the updated JSON  <!-- CRUD-01 -->
7. WHEN an authorized `ADMIN` sends `DELETE /api/ataques/{id}` for an active record THEN the system SHALL mark the record as logically deleted without executing physical `DELETE` in PostgreSQL and return HTTP `204`  <!-- CRUD-02 -->
8. WHILE a record is marked as logically deleted the system SHALL exclude it from default listings, `GET /api/ataques/{id}`, statistics and asynchronous reports  <!-- CRUD-02 -->
9. IF an incoming `POST` or `PUT` payload fails field format validation (or has negative `packetLength` or `anomalyScores`) THEN the system SHALL return HTTP `400` with localized validation error details  <!-- ERR-01 -->

**Independent Test**: Com registros gravados no banco (via Projeto 1 ou fixture de teste), executar `GET`, `POST`, `PUT` e `DELETE` na API e verificar que `DELETE` mantém a linha no banco marcada como excluída e oculta das consultas.

---

### P1: Filtros combinados, paginação e estatísticas por tipo de ataque ⭐ MVP

**User Story**: As a analista de segurança, I want filtrar ataques por múltiplos critérios, navegar por páginas e consultar estatísticas por tipo de ataque so that eu consiga investigar grandes volumes de dados sem sobrecarregar a API.

**Why P1**: Cobre os itens 04 e 05 do enunciado e dá utilidade analítica real aos 40.000 registros do dataset do Projeto 1.

**Acceptance Criteria** (each line is one EARS pattern):

1. WHEN a client sends `GET /api/ataques` with one or more optional filter parameters combined (`attackType`, `severityLevel`, `protocol`, `actionTaken`, `sourceIp`, `destinationIp`, `dataInicio`, `dataFim`, `scoreMin`, `scoreMax`) THEN the system SHALL return HTTP `200` with only active records matching all informed criteria simultaneously  <!-- FILT-01 -->
2. IF a client informs an invalid filter range (`dataInicio > dataFim` or `scoreMin > scoreMax`) or malformed parameter type THEN the system SHALL return HTTP `400` with a localized error message  <!-- FILT-01, ERR-01 -->
3. WHEN a client sends `GET /api/ataques` with `page`, `size` and `sort` parameters THEN the system SHALL return a paginated JSON response (`content`, `totalElements`, `totalPages`, `number`, `size`) bounded to `1 <= size <= 100` (default `page=0`, `size=20`)  <!-- PAG-01 -->
4. WHEN a client sends `GET /api/ataques/estatisticas` THEN the system SHALL return HTTP `200` with aggregated counts (and average `anomalyScores`) grouped by `attackType` calculated in SQL over active records only  <!-- EST-01 -->

**Independent Test**: Inserir registros com diferentes `attackType`, `severityLevel`, datas e `anomalyScores` (incluindo um excluído logicamente), consultar com filtros combinados + `Pageable` e validar os totais retornados por `/api/ataques/estatisticas`.

---

### P1: Autenticação, autorização básica, tratamento de erros e integração com o Projeto 1 ⭐ MVP

**User Story**: As a avaliador do projeto, I want que a API proteja operações de escrita com autenticação básica, trate falhas com códigos HTTP corretos e compartilhe o banco com o Projeto 1 sem conflitos so that os dois projetos funcionem juntos com segurança.

**Why P1**: Garante os itens 06, 07 e 10 (integração funcional obrigatória entre Projeto 1 e Projeto 2).

**Acceptance Criteria** (each line is one EARS pattern):

1. IF an unauthenticated client calls a protected `/api/**` endpoint THEN the system SHALL reject the request with HTTP `401`  <!-- SEC-01 -->
2. IF an authenticated user with role `USER` sends `POST`, `PUT` or `DELETE` to `/api/ataques/**` THEN the system SHALL reject the request with HTTP `403`  <!-- SEC-01 -->
3. WHEN an authenticated user with role `USER` sends `GET` to `/api/ataques/**` or triggers/consults `/api/relatorios/**` THEN the system SHALL authorize the request  <!-- SEC-01 -->
4. IF an unhandled exception or database connectivity failure occurs THEN the system SHALL respond with HTTP `500` (or `503` when database is unreachable) and a standardized JSON error without exposing stack traces  <!-- ERR-01 -->
5. WHEN Projeto 1 imports records into PostgreSQL (`cyberinsight.ataque_cibernetico`) and Projeto 2 starts against the same database THEN Projeto 2 SHALL read all imported records without schema conflict, and a subsequent re-run of Projeto 1 SHALL keep existing and logically deleted records without error or duplication  <!-- INT-01 -->
6. IF the `ataque_cibernetico` table does not exist or has zero physical records when a client calls `GET /api/ataques`, `GET /api/ataques/estatisticas` or `POST /api/relatorios` THEN the system SHALL return HTTP `500` with a localized JSON error message stating that the first stage (data import by Project 1) has not been executed yet  <!-- INT-01, ERR-01 -->

**Independent Test**: Subir o PostgreSQL com `compose.yaml`, executar a importação do Projeto 1, iniciar o Projeto 2 apontando para o mesmo banco, testar `401`/`403`/`200` e reexecutar o Projeto 1 após uma exclusão lógica feita no Projeto 2.

---

### P2: Relatórios assíncronos, i18n, página Web e documentação OpenAPI

**User Story**: As a operador da aplicação Web, I want solicitar relatórios assíncronos, alternar o idioma das mensagens e usar uma página Web simples conectada à API e documentada via OpenAPI so that eu possa operar e demonstrar o sistema pelo navegador.

**Why P2**: Entrega os itens 08, 09 e 10 completos sobre a base REST/segurança já estabilizada.

**Acceptance Criteria** (each line is one EARS pattern):

1. WHEN an authorized client sends `POST /api/relatorios` (optionally with filter criteria) THEN the system SHALL schedule asynchronous report generation via `CompletableFuture` on a dedicated thread pool and immediately return HTTP `202` with a `jobId` and initial status  <!-- REL-01 -->
2. WHEN a client queries `GET /api/relatorios/{jobId}` after asynchronous processing completes THEN the system SHALL return HTTP `200` with status `CONCLUIDO` and the generated report payload over active records matching the requested filters  <!-- REL-01 -->
3. IF asynchronous report generation fails THEN the system SHALL record status `ERRO` and a localized failure message in `GET /api/relatorios/{jobId}` without terminating the application  <!-- REL-01, ERR-01 -->
4. WHEN a client sends `Accept-Language: en` or `Accept-Language: pt-BR` (or `?lang=`) THEN the system SHALL localize API error and status messages using `MessageSource` bundles (`messages_pt_BR.properties` and `messages_en.properties`)  <!-- I18N-01 -->
5. WHEN a user opens the Web page (`/` or `/index.html`) in a browser THEN the system SHALL serve an `HTML` + `JavaScript` interface capable of authenticating via Basic Auth, listing/filtering paginated attacks, viewing statistics by `attackType`, creating/editing/logically deleting records, switching language (`pt-BR`/`en`) and triggering/polling async reports  <!-- WEB-01 -->
6. WHEN a user accesses the OpenAPI endpoint (`/v3/api-docs` and `/swagger-ui.html`) THEN the system SHALL expose up-to-date OpenAPI 3 documentation for all REST endpoints and security schemes  <!-- DOC-01 -->
7. The system SHALL provide automated tests (`mvn test`), `README.md` and integration instructions demonstrating Projeto 1 and Projeto 2 working together from scratch  <!-- DOC-02, INT-01 -->

**Independent Test**: Abrir `index.html`, autenticar, filtrar ataques, excluir um registro, disparar relatório assíncrono até `CONCLUIDO`, alternar idioma e acessar `/swagger-ui.html`.

---

## Implicit-Requirement Dimensions Coverage

| Dimension | Covered By / Decision |
| --------- | --------------------- |
| Input validation & bounds | `CRUD-01`, `ERR-01`, `FILT-01`, `PAG-01` (mesma validação de 7 campos tipados do Projeto 1 + `1 <= size <= 100` + intervalos válidos) |
| Failure / partial-failure states | `ERR-01` (`400`/`404`/`409`/`500`/`503`) e `REL-01` AC 3 (status `ERRO` isolado no job assíncrono) |
| Idempotency / retry / duplicate handling | `CRUD-01` AC 5 (`409` em `hash` duplicado) e `INT-01` AC 5 (reexecução do Projeto 1 preserva linhas já existentes e excluídas logicamente) |
| Auth boundaries & rate limits | `SEC-01` (Basic Auth com `USER` e `ADMIN`); rate limit `N/A because trabalho universitário simples sem requisito de throttling` |
| Concurrency / ordering | `REL-01` (`CompletableFuture` + `Executor` dedicado + mapa concorrente de jobs) e `PAG-01` (ordenação padrão determinística) |
| Data lifecycle / expiry | `CRUD-02` (exclusão lógica sem remoção física) e `REL-01` (jobs mantidos em memória durante o ciclo da aplicação) |
| Observability | Logs SLF4J padronizados para erros, rejeições e ciclo do relatório assíncrono; métricas/Actuator `N/A because fora do enunciado simples` |
| External-dependency failure | `ERR-01` AC 4 (indisponibilidade do PostgreSQL) e `INT-01` AC 6 (HTTP `500` claro quando a primeira etapa de importação do Projeto 1 ainda não populou `ataque_cibernetico`) |
| State-transition integrity | `CRUD-02` AC 8 (registro excluído logicamente não aceita atualização nem nova exclusão, retornando `404`) e máquina de estados do relatório (`PENDENTE` -> `PROCESSANDO` -> `CONCLUIDO`/`ERRO`) |

---

## Edge Cases

- IF the `ataque_cibernetico` table does not exist or contains zero physical records (Projeto 1 has not executed the first stage yet) THEN `GET /api/ataques`, `GET /api/ataques/estatisticas` and `POST /api/relatorios` SHALL return HTTP `500` with a localized JSON error message clarifying that the first stage (data import by Project 1) has not been executed yet.
- IF `ataque_cibernetico` contains at least one physical record and all records are logically deleted THEN `GET /api/ataques` SHALL return HTTP `200` with an empty page (`content: []`, `totalElements: 0`) and `GET /api/ataques/estatisticas` SHALL return HTTP `200` with an empty list.
- IF a client sends `DELETE /api/ataques/{id}` or `PUT /api/ataques/{id}` for a record already logically deleted THEN the system SHALL return HTTP `404` without altering the record.
- IF `GET /api/ataques` receives `size > 100`, `size <= 0`, or `page < 0` THEN the system SHALL return HTTP `400` with a localized validation error message.
- IF a client queries `GET /api/relatorios/{jobId}` with an unknown `jobId` THEN the system SHALL return HTTP `404`.
- IF Projeto 1 runs again after records were logically deleted in Projeto 2 THEN Projeto 1 SHALL recognize the existing `hash` via `existsByHash` and NOT re-insert or re-activate the deleted record.

---

## Requirement Traceability

| Requirement ID | Item Projeto 02 (`.devtemp/Descricao_Projeto02.md`) | Story | Critérios (AC) | Phase | Status |
| -------------- | ---------------------------------------------------- | ----- | -------------- | ----- | ------ |
| API-01 | 01 - Aplicação que responda a requisição HTTP | P1: API REST com CRUD e exclusão lógica | P1.1 AC 1 | Tasks (T11) | In Tasks |
| API-02 | 02 - Conectar API ao banco e retornar registro real em JSON | P1: API REST com CRUD e exclusão lógica | P1.1 AC 1, AC 2 | Tasks (T2, T3, T10, T11) | In Tasks |
| CRUD-01 | 03 - Operações CRUD | P1: API REST com CRUD e exclusão lógica | P1.1 AC 2, AC 3, AC 4, AC 5, AC 6 | Tasks (T4, T5, T6, T10, T11) | In Tasks |
| CRUD-02 | 03 - Exclusão lógica | P1: API REST com CRUD e exclusão lógica | P1.1 AC 7, AC 8 | Tasks (T3, T4, T9, T10, T11, T13) | In Tasks |
| FILT-01 | 04 - Consultas com filtros combinados | P1: Filtros, paginação e estatísticas | P1.2 AC 1, AC 2 | Tasks (T9, T10, T11) | In Tasks |
| PAG-01 | 05 - Paginação (`Pageable`) | P1: Filtros, paginação e estatísticas | P1.2 AC 3 | Tasks (T10, T11) | In Tasks |
| EST-01 | 05 - Estatísticas por tipo de ataque | P1: Filtros, paginação e estatísticas | P1.2 AC 4 | Tasks (T4, T10, T11) | In Tasks |
| SEC-01 | 06 - Autenticação e autorização básica (Spring Security) | P1: Segurança, erros e integração | P1.3 AC 1, AC 2, AC 3 | Tasks (T12) | In Tasks |
| ERR-01 | 07 - Tratar erros com códigos HTTP adequados | P1: API REST / Filtros / Segurança / Relatórios | P1.1 AC 3, AC 9; P1.2 AC 2; P1.3 AC 4, AC 6; P2.1 AC 3 | Tasks (T6, T7, T8, T11, T12, T14) | In Tasks |
| REL-01 | 08 - Relatórios assíncronos (`Threads`, `CompletableFuture`) | P2: Relatórios, i18n, Web e OpenAPI | P2.1 AC 1, AC 2, AC 3 | Tasks (T13, T14) | In Tasks |
| I18N-01 | 09 - Internacionalizar mensagens (`Java i18n`) | P2: Relatórios, i18n, Web e OpenAPI | P2.1 AC 4 | Tasks (T7, T12, T16) | In Tasks |
| WEB-01 | 09 - Página Web consumindo a API (`HTML`, `JavaScript`) | P2: Relatórios, i18n, Web e OpenAPI | P2.1 AC 5 | Tasks (T16) | In Tasks |
| DOC-01 | 10 - Documentar com OpenAPI | P2: Relatórios, i18n, Web e OpenAPI | P2.1 AC 6 | Tasks (T1, T15) | In Tasks |
| DOC-02 | 10 - Testar e documentar execução | P2: Relatórios, i18n, Web e OpenAPI | P2.1 AC 7 | Tasks (T1, T17) | In Tasks |
| INT-01 | 10 + Objetivo 5 - Integrar e demonstrar os dois projetos | P1: API / Segurança e integração; P2: Entrega | P1.1 AC 4, AC 5; P1.3 AC 5, AC 6; P2.1 AC 7 | Tasks (T2, T3, T4, T5, T6, T8, T10, T13, T14, T17) | In Tasks |

**Coverage:** 15 total, 15 mapped to tasks, 0 unmapped

---

## Sources

- `.devtemp/Descricao_Projeto02.md` - os 10 itens do Projeto 2 e definição da entrega
- `.devtemp/Descricao_Projeto01.md` - escopo e regras do Projeto 1
- `.devtemp/.specs_projeto01/features/ataques-ciberneticos/spec.md` - schema exato de 25 colunas + `id` + `hash`, validações e banco do Projeto 1
- `.devtemp/README_projeto01.md` e repositório `https://github.com/ulix11/cyberinsight-data-engine` (verificado compilando e passando 34/34 testes em 2026-12-07) - entidade `AtaqueCibernetico`, `HashRegistro`, `ValidadorFormato`, `compose.yaml` e `application.properties`
- `pom.xml` e `src/main/resources/application.properties` do Projeto 2 - Spring Boot `4.2.0`, Java `25`, pacote `com.ulix11.cyberinsight_explorer`

---

## Success Criteria

- [ ] Todos os 10 itens de `.devtemp/Descricao_Projeto02.md` cobertos por endpoints testáveis, interface Web funcional e documentação OpenAPI.
- [ ] Integração ponta a ponta comprovada entre Projeto 1 (`cyberinsight-data-engine`) e Projeto 2 (`cyberinsight-explorer`) compartilhando a mesma instância PostgreSQL (`cyberinsight.ataque_cibernetico`) sem erros de schema ou duplicidade.
- [ ] `mvn clean package` verde no Projeto 2 com cobertura automatizada das regras de negócio, filtros, segurança, i18n, relatórios assíncronos e exclusão lógica.
