# API REST, Aplicação Web e Integração Context

**Gathered:** 2026-12-07
**Spec:** `.specs/features/api-rest-ataques/spec.md`
**Status:** Approved (`2026-12-07`) — Ready for Design and Tasks

---

## Feature Boundary

Aplicação Java 25 com Spring Boot `4.2.0` (`cyberinsight-explorer`, Projeto 2) que expõe API REST, filtros combinados, paginação, estatísticas por tipo de ataque, CRUD com exclusão lógica, Spring Security (autenticação e autorização básica), tratamento global de erros HTTP, relatórios assíncronos (`CompletableFuture`), internacionalização (`i18n`), página Web estática (`HTML` + `JavaScript`) e documentação OpenAPI, consumindo e gerenciando os dados gravados pelo Projeto 1 (`cyberinsight-data-engine`) na tabela `ataque_cibernetico` do PostgreSQL.

---

## Fatos Verificados no Projeto 1 (Não Perguntar ao Usuário)

- **Compilação e testes do Projeto 1:** validados diretamente no clone de `https://github.com/ulix11/cyberinsight-data-engine` (`mvn -B -o -Daether.syncContext.named.factory=noop test` -> 34/34 testes aprovados).
- **Banco e credenciais padrão:** `jdbc:postgresql://localhost:5432/cyberinsight`, usuário `cyberinsight`, senha `cyberinsight`, definido em `compose.yaml` (`postgres:16-alpine`, container `cyberinsight-postgres`) e `application.properties` com overrides `DB_URL`, `DB_USER`, `DB_PASSWORD`.
- **Tabela e entidade:** `ataque_cibernetico` com 27 atributos persistentes (`id` `IDENTITY`, `hash` `NOT NULL UNIQUE` com constraint `uk_ataque_hash`, e as 25 colunas do CSV, sendo `payload_data` e `device_information` do tipo `TEXT`).
- **Regra de hash e validação no Projeto 1:** SHA-256 hexadecimal das 25 colunas separadas por `\u001f`; 7 campos tipados obrigatórios (`timestamp` `yyyy-MM-dd HH:mm:ss`, `sourceIp`/`destinationIp` IPv4, `sourcePort`/`destinationPort` `0..65535`, `packetLength >= 0`, `anomalyScores >= 0` finito) e 18 campos de texto que aceitam vazio.
- **Estado atual do Projeto 2:** possui apenas esqueleto inicial (`pom.xml` com Spring Boot `4.2.0`, Java `25`, `webmvc`, `data-jpa`, `security`, `postgresql`; `application.properties` apenas com `spring.application.name=cyberinsight-explorer`, sem datasource e sem `h2` de teste — por isso `CyberinsightExplorerApplicationTests#contextLoads` falha atualmente ao rodar `mvn test`).

---

## Implementation Decisions

### 1. Integração e Exclusão Lógica na Tabela Compartilhada (`ataque_cibernetico`)
- user: `"1. sim"` (2026-12-07). Integração via banco PostgreSQL compartilhado (`cyberinsight.ataque_cibernetico`), adicionando coluna anulável `deleted_at` (`TIMESTAMP NULL`, onde `NULL` = ativo) na entidade do Projeto 2 para não quebrar `ddl-auto=update` nem futuras inserções do Projeto 1.

### 2. Regras de `POST` / `PUT` e Visibilidade de Excluídos (CRUD)
- user: `"2. Usar o Recomendado"` (2026-12-07). Validar os mesmos 7 campos tipados do Projeto 1, recalcular o `hash` SHA-256 com `\u001f` (retornando `409 Conflict` se já existir) e ocultar registros excluídos logicamente de listagens, `GET /{id}` (`404`), estatísticas e relatórios, sem endpoint de restauração.

### 3. Filtros Combinados e Limite de Paginação (Itens 04 e 05)
- user: `"3. Recomendado"` (2026-12-07). Suportar filtros opcionais combináveis (`attackType`, `severityLevel`, `protocol`, `actionTaken`, `sourceIp`, `destinationIp`, `dataInicio`, `dataFim`, `scoreMin`, `scoreMax`) e paginação com `size` entre `1` e `100` (padrão `page=0`, `size=20`, retornando `400` para faixa ou `size` inválidos).

### 4. Autenticação e Autorização Básica (Item 06)
- user: `"4. Dois usuários em memória"` (2026-12-07). HTTP Basic com dois usuários em memória (`ROLE_USER` para leitura, estatísticas e relatórios; `ROLE_ADMIN` para leitura + `POST`/`PUT`/`DELETE`). Página estática (`/`, `/index.html`) e OpenAPI (`/swagger-ui/**`, `/v3/api-docs/**`) permanecem públicos; `/api/**` exige autenticação.

### 5. Formato e Ciclo do Relatório Assíncrono (Item 08)
- user: `"5. Recomendado"` (2026-12-07). `POST /api/relatorios` agenda `CompletableFuture` em executor próprio, controla jobs em memória (`ConcurrentHashMap`) e retorna `202 Accepted` com `jobId`; `GET /api/relatorios/{jobId}` retorna status (`PENDENTE`, `PROCESSANDO`, `CONCLUIDO`, `ERRO`) e resultado JSON (com opção de download CSV).

### 6. Comportamento quando a Primeira Etapa (Projeto 1) Não Foi Executada
- user: `"altere o primeiro edge case em @spec.md oretorne um erro esclarecendo que a primeira etapa não foi realizada. Se possível algum erro do tipo 500."` e `"2. Sim"` (2026-12-07). Quando `ataque_cibernetico` não existir ou possuir `0` registros físicos, `GET /api/ataques`, `GET /api/ataques/estatisticas` e `POST /api/relatorios` retornam HTTP `500` com mensagem JSON localizada esclarecendo que a primeira etapa (importação pelo Projeto 1) ainda não foi realizada. (Se houver registros físicos e todos estiverem excluídos logicamente, retorna HTTP `200` com lista/página vazia.)

### 7. Internacionalização (`i18n`) e Página Web (Item 09)
- user: `"1. Sim"` (2026-12-07). Suporte a `pt-BR` (padrão) e `en` via `MessageSource` (`Accept-Language` ou `?lang=`), e página estática única `src/main/resources/static/index.html` (`HTML` + `JavaScript`) com login Basic Auth, seletor de idioma, filtros + tabela paginada, estatísticas por `attackType`, CRUD e acompanhamento de relatório assíncrono.

### Agent's Discretion
*(Nenhuma área delegada com "você decide".)*

### Open Questions
*(Nenhuma questão pendente — todas as decisões foram respondidas e a spec foi aprovada em `2026-12-07` com `"1. Sim; 2. Sim; 3. Sim"`.)*

---

## Specific References

- `.devtemp/Descricao_Projeto02.md`
- `.devtemp/Descricao_Projeto01.md`
- `.devtemp/.specs_projeto01/features/ataques-ciberneticos/spec.md`
- `https://github.com/ulix11/cyberinsight-data-engine`

---

## Deferred Ideas

- Nenhuma ideia fora do escopo foi adicionada; todas as decisões mantêm a diretriz de trabalho universitário simples e funcional.
