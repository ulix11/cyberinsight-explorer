# API REST, Aplicação Web e Integração Design

**Spec**: `.specs/features/api-rest-ataques/spec.md`
**Status**: Approved (`2026-12-07` - user: `"1 Sim. Inicar em linha"`)

---

## Architecture Overview

### Exploração de Abordagens (Escopo Large/Complex)

| Abordagem | Descrição | Trade-offs | Decisão |
| --------- | --------- | ---------- | ------- |
| **A. Monolito modular em camadas com JPA `Specification` e `CompletableFuture` (Recomendada)** | Controllers REST finos, serviços coesos (`AtaqueService`, `RelatorioService`), filtros dinâmicos via `JpaSpecificationExecutor` + `Pageable`, estatísticas via JPQL/SQL, pool de threads dedicado com `ConcurrentHashMap`, Basic Auth in-memory, `MessageSource` i18n e página estática `HTML`+`JS`. | Estrutura simples de trabalho universitário, tipada, testável com H2/MockMvc sem servidor externo e sem dependências extras de infraestrutura. | **Selecionada** |
| **B. SQL Nativo Manual (`EntityManager`) para filtros** | Montagem manual de strings SQL para filtros combinados, contagem e paginação. | Maior risco de erro de sintaxe entre PostgreSQL e H2 nos testes, além de código repetitivo para paginação/ordenação. | Descartada |
| **C. Banco/Tabela própria isolada do Projeto 1** | Manter tabela exclusiva do Projeto 2 alimentada por processo intermediário. | Exigiria sincronização artificial e contraria a decisão `AD-001` aprovada pelo usuário. | Descartada |

### Fluxo Principal (REST, Segurança, Erros e Integração com Projeto 1)

```mermaid
sequenceDiagram
    participant C as Cliente / Browser (HTML+JS)
    participant S as Spring Security (Basic Auth)
    participant Ctrl as AtaqueController / RelatorioController
    participant Svc as AtaqueService / RelatorioService
    participant Repo as AtaqueCiberneticoRepository
    participant DB as PostgreSQL (cyberinsight.ataque_cibernetico)
    participant Adv as GlobalExceptionHandler (@RestControllerAdvice + i18n)

    C->>S: HTTP Request + Basic Auth + Accept-Language/?lang
    alt Não autenticado ou sem papel ADMIN em escrita
        S-->>C: 401 Unauthorized / 403 Forbidden (JSON localizado)
    else Autorizado
        S->>Ctrl: Encaminha requisição
        Ctrl->>Svc: Delega operação
        Svc->>Repo: countTotalFisico() (em GET list/estatísticas e POST /relatorios)
        alt Tabela ausente ou countTotalFisico == 0
            Repo-->>Svc: 0 ou exceção de tabela inexistente
            Svc-->>Adv: PrimeiraEtapaNaoRealizadaException
            Adv-->>C: 500 Internal Server Error (JSON localizado: 1ª etapa não realizada)
        else Dados da 1ª etapa presentes
            Svc->>Repo: Consulta Specification / Pageable / JPQL / Save / Soft Delete
            Repo->>DB: SQL sobre ataque_cibernetico (deleted_at IS NULL)
            DB-->>Ctrl: Entidade(s) / Projeção / Sucesso
            Ctrl-->>C: 200 / 201 / 202 / 204 JSON
        end
    end
```

### Fluxo Assíncrono de Relatórios (`CompletableFuture`)

```mermaid
flowchart LR
    A[POST /api/relatorios + Filtros] --> B{1ª etapa executada?}
    B -- Não --> C[HTTP 500 JSON localizado]
    B -- Sim --> D[Cria jobId PENDENTE em ConcurrentHashMap]
    D --> E[Retorna 202 Accepted com jobId]
    D -. CompletableFuture.runAsync .-> F[Executor dedicado: PROCESSANDO]
    F --> G[Consulta ativos filtrados + estatísticas]
    G -- Sucesso --> H[Estado CONCLUIDO + payload JSON/CSV]
    G -- Falha --> I[Estado ERRO + mensagem localizada]
    J[GET /api/relatorios/jobId] --> K[Retorna status atual e resultado quando CONCLUIDO]
```

---

## Code Reuse Analysis

### Referências Reutilizadas do Projeto 1 (`cyberinsight-data-engine`)

| Artefato de Referência (Projeto 1) | Localização no Projeto 1 | Como Será Replicado no Projeto 2 |
| ---------------------------------- | ------------------------ | -------------------------------- |
| Entidade `AtaqueCibernetico` | `cyberinsight-data-engine/.../AtaqueCibernetico.java` | Mesma tabela `ataque_cibernetico`, constraint `uk_ataque_hash`, 27 atributos originais (`TEXT` em `payloadData` e `deviceInformation`) + coluna anulável `deleted_at` |
| Cálculo de `hash` SHA-256 | `cyberinsight-data-engine/.../HashRegistro.java` | Classe `HashAtaque` no Projeto 2 com exatamente o mesmo algoritmo SHA-256 hexadecimal e separador `\u001f` nas 25 colunas |
| Validação de 7 campos tipados | `cyberinsight-data-engine/.../ValidadorFormato.java` | Classe `ValidadorAtaque` no Projeto 2 validando `Timestamp` (`yyyy-MM-dd HH:mm:ss`), IPv4, portas `0..65535`, `Packet Length >= 0` e `Anomaly Scores >= 0` finito |
| Configuração PostgreSQL / H2 | `application.properties` e `src/test/resources/application.properties` | Mesmos defaults (`localhost:5432/cyberinsight`, `cyberinsight`/`cyberinsight`, env `DB_URL`, `DB_USER`, `DB_PASSWORD`, `ddl-auto=update`) e H2 em memória para testes |

### Integration Points

| Sistema | Método de Integração |
| ------- | -------------------- |
| Projeto 1 (`cyberinsight-data-engine`) | Banco PostgreSQL compartilhado (`cyberinsight.ataque_cibernetico`). O Projeto 1 insere linhas sem preencher `deleted_at` (fica `NULL` = ativo) e preserva linhas existentes/excluídas por `existsByHash(hash)`. |
| Banco PostgreSQL (`compose.yaml` do Projeto 1) | Conexão JDBC padrão `jdbc:postgresql://localhost:5432/cyberinsight`. Se o schema ainda não existir ou tiver `0` linhas físicas, consultas/relatórios respondem `500` orientando executar o Projeto 1 primeiro. |

---

## Components

Organização simples sob o pacote existente `com.ulix11.cyberinsight_explorer`:

### 1. Persistência (`model` & `repository`)
- **`AtaqueCibernetico`** (`src/main/java/com/ulix11/cyberinsight_explorer/model/AtaqueCibernetico.java`):
  - **Purpose**: Entidade JPA compatível com a tabela `ataque_cibernetico` do Projeto 1 acrescida de `deletedAt` (`LocalDateTime`, `@Column(name = "deleted_at")`, anulável).
- **`AtaqueCiberneticoRepository`** (`src/main/java/com/ulix11/cyberinsight_explorer/repository/AtaqueCiberneticoRepository.java`):
  - **Purpose**: Acesso JPA e `JpaSpecificationExecutor<AtaqueCibernetico>`.
  - **Interfaces**:
    - `long countTotalFisico()` (JPQL `SELECT COUNT(a) FROM AtaqueCibernetico a`)
    - `Optional<AtaqueCibernetico> findByIdAndDeletedAtIsNull(Long id)`
    - `boolean existsByHash(String hash)`
    - `boolean existsByHashAndIdNot(String hash, Long id)`
    - `List<EstatisticaAtaqueDto> buscarEstatisticasPorTipoAtaque()` (JPQL agregando `attackType`, `COUNT(a)` e `AVG(a.anomalyScores)` onde `deletedAt IS NULL`)
- **`AtaqueSpecification`** (`src/main/java/com/ulix11/cyberinsight_explorer/repository/AtaqueSpecification.java`):
  - **Purpose**: Constrói predicados combinados (`deletedAt IS NULL` sempre ativo + filtros opcionais: `attackType`, `severityLevel`, `protocol`, `actionTaken`, `sourceIp`, `destinationIp`, `dataInicio`, `dataFim`, `scoreMin`, `scoreMax`).

### 2. Regras de Domínio e Validação (`service`)
- **`HashAtaque`** (`src/main/java/com/ulix11/cyberinsight_explorer/service/HashAtaque.java`):
  - **Purpose**: Calcula SHA-256 hexadecimal das 25 colunas ordenadas separadas por `\u001f`, idêntico ao `HashRegistro` do Projeto 1.
- **`ValidadorAtaque`** (`src/main/java/com/ulix11/cyberinsight_explorer/service/ValidadorAtaque.java`):
  - **Purpose**: Valida os 7 campos tipados obrigatórios e limites (lançando `ValidacaoAtaqueException` com chave i18n em caso de falha).
- **`AtaqueService`** (`src/main/java/com/ulix11/cyberinsight_explorer/service/AtaqueService.java`):
  - **Purpose**: Orquestra verificação da 1ª etapa (`countTotalFisico() == 0` -> `PrimeiraEtapaNaoRealizadaException`), listagem paginada com filtros (`1 <= size <= 100`), leitura por ID, criação (`POST`), atualização (`PUT`), exclusão lógica (`DELETE` preenchendo `deletedAt = LocalDateTime.now()`) e estatísticas.

### 3. Relatórios Assíncronos (`service` & `controller`)
- **`RelatorioService`** (`src/main/java/com/ulix11/cyberinsight_explorer/service/RelatorioService.java`):
  - **Purpose**: Gerencia geração assíncrona via `CompletableFuture` e `ExecutorService` dedicado com armazenamento em `ConcurrentHashMap<String, RelatorioJobDto>`.
  - **Interfaces**:
    - `RelatorioStatusDto iniciarRelatorio(AtaqueFiltroDto filtro)` (valida 1ª etapa e faixa de filtros antes de agendar; retorna `jobId` e status `PENDENTE`)
    - `RelatorioJobDto consultarRelatorio(String jobId)`
    - `String exportarCsv(String jobId)` (gera CSV UTF-8 quando o job estiver `CONCLUIDO`)

### 4. API REST, Erros e i18n (`controller`, `exception`, `config`)
- **`AtaqueController`** (`src/main/java/com/ulix11/cyberinsight_explorer/controller/AtaqueController.java`):
  - `GET /api/ataques` (filtros combinados + `Pageable`)
  - `GET /api/ataques/{id}`
  - `POST /api/ataques` (`201 Created` + `Location`)
  - `PUT /api/ataques/{id}` (`200 OK`)
  - `DELETE /api/ataques/{id}` (`204 No Content`)
  - `GET /api/ataques/estatisticas` (`200 OK`)
- **`RelatorioController`** (`src/main/java/com/ulix11/cyberinsight_explorer/controller/RelatorioController.java`):
  - `POST /api/relatorios` (`202 Accepted`)
  - `GET /api/relatorios/{jobId}` (`200 OK`)
  - `GET /api/relatorios/{jobId}/csv` (`200 OK`, `text/csv`)
- **`GlobalExceptionHandler`** (`src/main/java/com/ulix11/cyberinsight_explorer/exception/GlobalExceptionHandler.java`):
  - **Purpose**: `@RestControllerAdvice` traduzindo exceções de domínio, Bean Validation, parâmetros malformados, ordenação inválida (`PropertyReferenceException`), indisponibilidade de banco (`DataAccessException`) e falha da 1ª etapa (`PrimeiraEtapaNaoRealizadaException` -> HTTP `500`) em `ErroApiDto` localizado via `MessageSource`.
- **`I18nConfig`** (`src/main/java/com/ulix11/cyberinsight_explorer/config/I18nConfig.java`):
  - **Purpose**: Configura `ResourceBundleMessageSource` (`UTF-8`) e resolução de idioma por `Accept-Language` ou parâmetro `?lang=` (`pt-BR` padrão e `en`).

### 5. Segurança, OpenAPI e Frontend (`security`, `config`, `static`)
- **`SecurityConfig`** (`src/main/java/com/ulix11/cyberinsight_explorer/security/SecurityConfig.java`):
  - **Purpose**: HTTP Basic Auth com `InMemoryUserDetailsManager` (`user`/`ROLE_USER` e `admin`/`ROLE_ADMIN`), rotas públicas `/`, `/index.html`, `/swagger-ui/**`, `/swagger-ui.html`, `/v3/api-docs/**`, e handlers JSON localizados para `401` e `403`.
- **`OpenApiConfig`** (`src/main/java/com/ulix11/cyberinsight_explorer/config/OpenApiConfig.java`):
  - **Purpose**: Metadados OpenAPI 3 (`springdoc-openapi-starter-webmvc-ui` `3.x`) com esquema `basicAuth`.
- **Página Web Estática** (`src/main/resources/static/index.html`):
  - **Purpose**: Interface `HTML` + `JavaScript` consumindo a API com login Basic Auth, troca de idioma (`pt-BR`/`en`), tabela paginada + filtros, gráfico/resumo de estatísticas por `attackType`, formulário CRUD e geração/polling/download de relatórios assíncronos.

---

## Data Models

### `AtaqueCibernetico` (Tabela `ataque_cibernetico`)
- Campos idênticos ao Projeto 1: `id` (`Long`), `hash` (`String`, único e não nulo), `timestamp` (`LocalDateTime`), `sourceIp`, `destinationIp`, `sourcePort` (`Integer`), `destinationPort` (`Integer`), `protocol`, `packetLength` (`Integer`), `packetType`, `trafficType`, `payloadData` (`TEXT`), `malwareIndicators`, `anomalyScores` (`Double`), `alertsWarnings`, `attackType`, `attackSignature`, `actionTaken`, `severityLevel`, `userInformation`, `deviceInformation` (`TEXT`), `networkSegment`, `geoLocationData`, `proxyInformation`, `firewallLogs`, `idsIpsAlerts`, `logSource`.
- Campo novo compatível do Projeto 2: `deletedAt` (`LocalDateTime`, `@Column(name = "deleted_at")`, `NULL` quando ativo).

### DTOs Principais
- **`AtaqueRequestDto` / `AtaqueResponseDto`**: espelham as 25 colunas (`timestamp` no formato `yyyy-MM-dd HH:mm:ss` em string ou ISO compatível, validado pelo `ValidadorAtaque`) + `id`, `hash`, `deletedAt` na resposta.
- **`AtaqueFiltroDto`**: `attackType`, `severityLevel`, `protocol`, `actionTaken`, `sourceIp`, `destinationIp`, `dataInicio` (`LocalDateTime`), `dataFim` (`LocalDateTime`), `scoreMin` (`Double`), `scoreMax` (`Double`).
- **`EstatisticaAtaqueDto`**: `attackType` (`String`), `quantidade` (`long`), `mediaAnomalyScores` (`double`).
- **`RelatorioJobDto`**: `jobId` (`String`), `status` (`PENDENTE | PROCESSANDO | CONCLUIDO | ERRO`), `criadoEm` (`LocalDateTime`), `concluidoEm` (`LocalDateTime`), `totalRegistros` (`long`), `estatisticas` (`List<EstatisticaAtaqueDto>`), `registros` (`List<AtaqueResponseDto>`), `mensagemErro` (`String`).
- **`ErroApiDto`**: `timestamp` (`LocalDateTime`), `status` (`int`), `erro` (`String`), `mensagem` (`String`), `caminho` (`String`), `detalhes` (`List<String>`).

---

## Error Handling Strategy

| Error Scenario | Handling | User Impact |
| -------------- | -------- | ----------- |
| Tabela `ataque_cibernetico` ausente ou com `0` registros físicos em `GET /api/ataques`, `GET /api/ataques/estatisticas` ou `POST /api/relatorios` | `PrimeiraEtapaNaoRealizadaException` (ou captura de tabela ausente) -> `HTTP 500` | JSON `ErroApiDto` localizado esclarecendo que a primeira etapa (importação pelo Projeto 1) não foi realizada |
| Registro inexistente ou já excluído logicamente (`deletedAt != null`) | `RecursoNaoEncontradoException` -> `HTTP 404` | JSON `ErroApiDto` localizado informando registro não encontrado |
| `hash` já existente em `POST` ou colidindo em `PUT` | `HashDuplicadoException` / `DataIntegrityViolationException` -> `HTTP 409` | JSON `ErroApiDto` localizado informando duplicidade |
| Campos tipados inválidos, `size` fora de `1..100`, `page < 0`, `dataInicio > dataFim`, `scoreMin > scoreMax` ou `sort` inválido | `ValidacaoAtaqueException` / `FiltroInvalidoException` / `MethodArgumentTypeMismatchException` -> `HTTP 400` | JSON `ErroApiDto` localizado com detalhes do campo inválido |
| Credenciais ausentes/inválidas ou perfil `USER` tentando `POST`/`PUT`/`DELETE` | `AuthenticationEntryPoint` (`HTTP 401`) / `AccessDeniedHandler` (`HTTP 403`) | JSON `ErroApiDto` localizado sem redirecionar para página de login HTML |
| PostgreSQL fora do ar | `DataAccessResourceFailureException` -> `HTTP 503` (demais falhas não previstas -> `HTTP 500`) | JSON `ErroApiDto` localizado sem expor stack trace |

---

## Risks & Concerns

| Concern | Location | Impact | Mitigation |
| ------- | -------- | ------ | ---------- |
| `ddl-auto=update` com `deleted_at` em tabela já populada pelo Projeto 1 | `AtaqueCibernetico.java` | Se `deleted_at` fosse `NOT NULL` sem default, falharia em linhas existentes e nos `INSERT`s do Projeto 1 | Manter `deleted_at` anulável (`NULL` = ativo) (`AD-001`) |
| `CyberinsightExplorerApplicationTests#contextLoads` falha hoje por falta de datasource/H2 | `pom.xml`, `application.properties` | Build falha antes da configuração de banco | Configurar H2 em `src/test/resources/application.properties` e `h2` no `pom.xml` logo em T1/T2 |
| Compatibilidade exata de `springdoc-openapi-starter-webmvc-ui` `3.x` com Spring Boot `4.2.0` | `pom.xml`, `OpenApiConfig.java` | Swagger/OpenAPI pode falhar na inicialização se versão `3.x` divergir do Spring Framework 7 / Boot 4.2 | Validar compilação e subida do `/v3/api-docs` em T1 e `OpenApiConfigTest` (T15) |
| Divergência silenciosa do cálculo de `hash` entre Projeto 1 e Projeto 2 | `HashAtaque.java` | `POST` no Projeto 2 não detectaria duplicidade de registro importado pelo Projeto 1 | Teste unitário dedicado em `HashAtaqueTest` comparando exatamente contra o hash gerado pelo `HashRegistro` do Projeto 1 para o 1º registro de `amostra.csv` |
| Consulta de tabela inexistente caso Projeto 2 rode com `ddl-auto=validate` ou antes de qualquer criação | `AtaqueService.java` | SQL `SELECT COUNT(*)` lançaria erro SQL genérico de relação inexistente | Tratar tabela inexistente / `countTotalFisico() == 0` no mesmo fluxo de `PrimeiraEtapaNaoRealizadaException` (`HTTP 500`) |

---

## Tech Decisions

| Decision | Choice | Rationale |
| -------- | ------ | --------- |
| Verificação da 1ª etapa sem acoplamento ao Projeto 1 | `countTotalFisico() == 0` na tabela `ataque_cibernetico` | Permite detectar ausência de dados importados sem acoplar o Projeto 2 ao código ou logs do Projeto 1 (`AD-001`) |
| Suporte a `?lang=` além de `Accept-Language` | Interceptor/resolver de locale híbrido em `I18nConfig` | Facilita testar i18n tanto via cabeçalho HTTP quanto diretamente pela página Web e navegador |
| Pool de threads dos relatórios | `ThreadPoolExecutor` / `Executors.newFixedThreadPool(2)` gerenciado como bean Spring com shutdown limpo | Evita uso de `ForkJoinPool.commonPool()` e demonstra uso explícito de `Threads` + `CompletableFuture` (item 08) |
