# Contexto do Projeto 02 — cyberinsight-explorer

## Propósito

Aplicação Web com API REST em Java 25 e Spring Boot `4.2.0` (`com.ulix11.cyberinsight_explorer`) que complementa o Projeto 1 (`cyberinsight-data-engine`), permitindo consultar, filtrar, paginar, gerenciar com exclusão lógica, extrair estatísticas por tipo de ataque, gerar relatórios assíncronos e visualizar no navegador os registros de ataques cibernéticos armazenados no PostgreSQL.

Diretriz do projeto: solução simples, funcional, testável e organizada, adequada a um trabalho universitário, sem complexidade ou arquiteturas desnecessárias e sem alterar os arquivos do Projeto 1.

---

## Integração Funcional com o Projeto 1 (`cyberinsight-data-engine`)

Os dois projetos operam de forma complementar e desacoplada sobre o mesmo banco de dados PostgreSQL:

| Aspecto | Projeto 1 (`cyberinsight-data-engine`) | Projeto 2 (`cyberinsight-explorer`) |
| ------- | -------------------------------------- | ----------------------------------- |
| Papel | Ingestão CLI (`CommandLineRunner`) de `cybersecurity_attacks.csv` | API REST + aplicação Web para consulta, gestão e relatórios |
| Porta / Runtime | Executa e encerra (sem servidor HTTP) | Servidor Web (`spring-boot-starter-webmvc`, porta padrão `8080`) |
| Banco de Dados | PostgreSQL `cyberinsight` (`localhost:5432`, user/pass `cyberinsight`) | Mesmo PostgreSQL `cyberinsight` (com override por `DB_URL`, `DB_USER`, `DB_PASSWORD`) |
| Tabela Compartilhada | `ataque_cibernetico` (27 atributos: `id`, `hash` único `uk_ataque_hash`, 25 colunas do CSV) | Mesma tabela `ataque_cibernetico`, respeitando `hash` e adicionando coluna compatível de exclusão lógica |
| Regra de Compatibilidade | Não conhece colunas exclusivas do Projeto 2 | Coluna de exclusão lógica deve ser anulável (ou ter default no banco) para não quebrar `INSERT`s do Projeto 1; `POST`/`PUT` do Projeto 2 devem respeitar `hash NOT NULL UNIQUE` e as validações dos 7 campos tipados |

### Schema de Referência Herdado do Projeto 1 (`ataque_cibernetico`)

- **Chave e idempotência:** `id` (`BIGINT IDENTITY`), `hash` (`VARCHAR`, `NOT NULL`, `UNIQUE` `uk_ataque_hash`, SHA-256 hexadecimal das 25 colunas separadas por `\u001f`).
- **7 campos tipados obrigatórios:** `timestamp` (`LocalDateTime`, `yyyy-MM-dd HH:mm:ss`), `sourceIp` e `destinationIp` (`String` IPv4), `sourcePort` e `destinationPort` (`Integer` `0..65535`), `packetLength` (`Integer >= 0`), `anomalyScores` (`Double` finito `>= 0`).
- **18 campos de texto (aceitam vazio):** `protocol`, `packetType`, `trafficType`, `payloadData` (`TEXT`), `malwareIndicators`, `alertsWarnings`, `attackType`, `attackSignature`, `actionTaken`, `severityLevel`, `userInformation`, `deviceInformation` (`TEXT`), `networkSegment`, `geoLocationData`, `proxyInformation`, `firewallLogs`, `idsIpsAlerts`, `logSource`.

---

## Arquitetura Definida (Spec Aprovada em 2026-12-07; Design e Tasks Prontos para Aprovação)

- **Integração e Exclusão Lógica (`ataque_cibernetico` — `AD-001`):** compartilhamento do PostgreSQL `cyberinsight` com coluna anulável `deleted_at` (`TIMESTAMP NULL`, `NULL` = ativo), mantendo compatibilidade com `INSERT`s do Projeto 1. Se `ataque_cibernetico` não existir ou tiver `0` registros físicos, `GET /api/ataques`, `GET /api/ataques/estatisticas` e `POST /api/relatorios` retornam HTTP `500` esclarecendo que a primeira etapa (importação do Projeto 1) ainda não foi realizada.
- **Camada Web / REST e CRUD:** `@RestController`s para `/api/ataques`, `/api/ataques/estatisticas` e `/api/relatorios`, `@RestControllerAdvice` para erros HTTP padronizados e localizados (`i18n`), validação dos 7 campos tipados e cálculo de `hash` SHA-256 (`\u001f`) idênticos ao Projeto 1 (`409 Conflict` em duplicidade) e ocultação de excluídos logicamente sem restauração.
- **Consultas, Paginação e Estatísticas:** filtros opcionais combinados (`attackType`, `severityLevel`, `protocol`, `actionTaken`, `sourceIp`, `destinationIp`, `dataInicio`, `dataFim`, `scoreMin`, `scoreMax`) via Spring Data JPA `Specification`, `Pageable` (`1 <= size <= 100`, padrão `20`, `400` se inválido) e agregação SQL por `attackType`.
- **Concorrência (`CompletableFuture`):** `POST /api/relatorios` agenda processamento assíncrono em pool dedicado com jobs em `ConcurrentHashMap` (`202 Accepted` + `jobId`) e `GET /api/relatorios/{jobId}` retorna status e payload JSON (com opção de download CSV).
- **Segurança:** Spring Security HTTP Basic com dois usuários em memória (`ROLE_USER` para leitura/estatísticas/relatórios e `ROLE_ADMIN` para leitura + escrita CRUD); página estática (`/`, `/index.html`) e OpenAPI (`/swagger-ui/**`, `/v3/api-docs/**`) públicos.
- **Internacionalização, Frontend e Documentação:** `MessageSource` em `pt-BR` (padrão) e `en` (`Accept-Language` ou `?lang=`), página estática `HTML` + `JavaScript` em `src/main/resources/static/index.html` e OpenAPI 3 (`springdoc-openapi-starter-webmvc-ui` `3.x`).

---

## Estrutura Atual do Repositório (Pré-Implementação)

```text
cyberinsight-explorer/
├── pom.xml                                  # Java 25, Spring Boot 4.2.0 (webmvc, data-jpa, security, postgresql)
├── README.md                                # Descrição inicial do projeto
├── context.md                               # Este documento de contexto do Projeto 2
├── .specs/
│   ├── STATE.md                             # Memória do projeto (AD-001, AD-002 e handoff)
│   └── features/api-rest-ataques/
│       ├── spec.md                          # Especificação aprovada em notação EARS (15 requisitos)
│       ├── context.md                       # Decisões fechadas com o usuário
│       ├── design.md                        # Arquitetura, componentes, contratos e riscos (Draft)
│       └── tasks.md                         # 17 tarefas atômicas em 4 fases e 23 checks (Draft)
├── src/main/java/com/ulix11/cyberinsight_explorer/
│   └── CyberinsightExplorerApplication.java # Classe principal @SpringBootApplication
├── src/main/resources/
│   ├── application.properties               # Apenas spring.application.name=cyberinsight-explorer (sem datasource ainda)
│   ├── static/                              # Vazio (receberá HTML/JS)
│   └── templates/                           # Vazio
└── src/test/java/com/ulix11/cyberinsight_explorer/
    └── CyberinsightExplorerApplicationTests.java
```

---

## Testes Evidenciados

### Linha de Base Verificada Antes da Implementação (2026-12-07)

- **Projeto 1 (`https://github.com/ulix11/cyberinsight-data-engine` — referência de compatibilidade):**
  - Comando executado: `mvn -B -o -Daether.syncContext.named.factory=noop test`
  - Resultado observado: **BUILD SUCCESS** — `Tests run: 34, Failures: 0, Errors: 0, Skipped: 0`.
  - Observação de ambiente: em ambiente sandbox com `~/.m2/repository` somente leitura, o Maven exige `-Daether.syncContext.named.factory=noop` (e `-o` quando as dependências já estão em cache).
- **Projeto 2 (`cyberinsight-explorer` — esqueleto inicial atual):**
  - `mvn -B -q -Daether.syncContext.named.factory=noop test-compile`: **exit 0** (compila).
  - `mvn -B -o -Daether.syncContext.named.factory=noop test`: **BUILD FAILURE** (`Tests run: 1, Failures: 0, Errors: 1` em `CyberinsightExplorerApplicationTests.contextLoads`) porque o projeto ainda não possui configuração de datasource/H2 em `application.properties` ou `pom.xml`.

### Evidências Futuras de Implementação do Projeto 2

*(Seção reservada para registrar comandos reais, contagens JUnit, cobertura dos endpoints REST, exclusão lógica, filtros, paginação, estatísticas, segurança, relatórios assíncronos, i18n, testes da página Web e teste integrado real com o Projeto 1 no PostgreSQL após a fase de execução.)*
