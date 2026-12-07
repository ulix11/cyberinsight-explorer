# cyberinsight-explorer

Aplicação Web com API REST em Java 25 e Spring Boot `4.2.0` (`com.ulix11.cyberinsight_explorer`) que complementa o Projeto 1 (`cyberinsight-data-engine`), conectando-se ao banco PostgreSQL compartilhado para consultar, filtrar, paginar, gerenciar com exclusão lógica, extrair estatísticas, gerar relatórios assíncronos e visualizar registros de ataques cibernéticos.

## Pré-requisitos

- Java 25 (OpenJDK `25.0.5`)
- Maven 3.9+ (ou `./mvnw`)
- Docker / Docker Compose (para subir o PostgreSQL via `compose.yaml` do `cyberinsight-data-engine`) ou PostgreSQL 16+ local
- Projeto 1 (`cyberinsight-data-engine`) para importação inicial da tabela `ataque_cibernetico`

## Subida do PostgreSQL e Integração (Projeto 1 -> Projeto 2)

Os dois projetos compartilham o banco `cyberinsight` na porta `5432` (`DB_URL=jdbc:postgresql://localhost:5432/cyberinsight`, `DB_USER=cyberinsight`, `DB_PASSWORD=cyberinsight`):

1. **Subir o PostgreSQL (via `compose.yaml` do Projeto 1):**
   ```bash
   cd ../cyberinsight-data-engine
   docker compose up -d
   ```
   *(Sem Docker, crie o usuário `cyberinsight` com senha `cyberinsight` e o banco `cyberinsight`.)*

2. **Executar a 1ª etapa (`cyberinsight-data-engine`):**
   ```bash
   mvn spring-boot:run -Dspring-boot.run.arguments="--app.csv.path=src/test/resources/amostra.csv"
   ```
   O Projeto 1 cria e popula a tabela `ataque_cibernetico` (27 atributos com `hash` SHA-256 único `uk_ataque_hash`).

3. **Executar a 2ª etapa (`cyberinsight-explorer`):**
   ```bash
   cd ../cyberinsight-explorer
   mvn spring-boot:run
   ```
   O Hibernate (`spring.jpa.hibernate.ddl-auto=update`) adiciona a coluna anulável `deleted_at` (`TIMESTAMP NULL`) sem quebrar os registros já importados nem futuras reexecuções do Projeto 1.

> **Comportamento caso a 1ª etapa não tenha sido executada:** se a tabela `ataque_cibernetico` não existir ou estiver com `0` registros físicos, `GET /api/ataques`, `GET /api/ataques/estatisticas` e `POST /api/relatorios` retornam **HTTP `500`** com mensagem JSON localizada informando que a primeira etapa (`cyberinsight-data-engine`) ainda não foi executada.

## Credenciais HTTP Basic

| Usuário | Senha | Papéis | Permissões |
| ------- | ----- | ------ | ---------- |
| `user` | `user123` | `ROLE_USER` | `GET /api/ataques/**`, `GET /api/ataques/estatisticas`, `POST`/`GET /api/relatorios/**` |
| `admin` | `admin123` | `ROLE_USER`, `ROLE_ADMIN` | Todas as permissões de `USER` + `POST`, `PUT` e `DELETE` em `/api/ataques/**` |

As rotas `/`, `/index.html`, `/swagger-ui.html`, `/swagger-ui/**` e `/v3/api-docs/**` são públicas.

## Endpoints Principais, Web e OpenAPI

- **Página Web (`HTML` + `JavaScript`):** `http://localhost:8080/` ou `http://localhost:8080/index.html`
- **Swagger UI:** `http://localhost:8080/swagger-ui.html`
- **OpenAPI 3 JSON:** `http://localhost:8080/v3/api-docs`
- **Ataques e Estatísticas:**
  - `GET /api/ataques` — paginação (`page`, `size` `1..100`, `sort`) e filtros combinados (`attackType`, `severityLevel`, `protocol`, `actionTaken`, `sourceIp`, `destinationIp`, `dataInicio`, `dataFim`, `scoreMin`, `scoreMax`)
  - `GET /api/ataques/{id}` — detalhe de registro ativo (`404` se inexistente ou excluído logicamente)
  - `POST /api/ataques` (`ADMIN`) — valida os 7 campos tipados, calcula `hash` SHA-256 (`\u001f`) idêntico ao Projeto 1 (`201 Created`, `409 Conflict` se duplicado, `400` se inválido)
  - `PUT /api/ataques/{id}` (`ADMIN`) — atualiza registro ativo e recalcula `hash`
  - `DELETE /api/ataques/{id}` (`ADMIN`) — exclusão lógica preenchendo `deleted_at` (`204 No Content`)
  - `GET /api/ataques/estatisticas` — contagem e média de `anomalyScores` agrupadas por `attackType` sobre registros ativos
- **Relatórios Assíncronos (`CompletableFuture` + pool dedicado):**
  - `POST /api/relatorios` — agenda processamento assíncrono com os filtros opcionais (`202 Accepted` com `jobId`)
  - `GET /api/relatorios/{jobId}` — consulta status (`PENDENTE`, `PROCESSANDO`, `CONCLUIDO`, `ERRO`) e resultado
  - `GET /api/relatorios/{jobId}/csv` — download do relatório concluído em CSV UTF-8
- **Internacionalização (`i18n`):** alternância entre `pt-BR` (padrão) e `en` via cabeçalho `Accept-Language` ou parâmetro `?lang=pt-BR` / `?lang=en`.

## Testes Automatizados

Os testes utilizam JUnit 5, Spring Boot Test, MockMvc e H2 em memória (`src/test/resources/application.properties`):

```bash
mvn test
```

Para compilar, executar toda a suíte e empacotar o `.jar`:

```bash
mvn clean package
```

## Roteiro de Demonstração Integrada

1. Suba o PostgreSQL (`docker compose up -d`) e tente `curl -u user:user123 http://localhost:8080/api/ataques` antes de rodar o Projeto 1 -> resposta HTTP `500` indicando que a primeira etapa não foi realizada.
2. Execute o `cyberinsight-data-engine` para importar o CSV na tabela `ataque_cibernetico`.
3. Acesse `http://localhost:8080/` no navegador, autentique com `admin` / `admin123`, teste filtros combinados, paginação e estatísticas.
4. Crie ou edite um registro, realize a exclusão lógica (`DELETE`) e confirme que ele desaparece das listagens, estatísticas e relatórios, mas permanece fisicamente no PostgreSQL com `deleted_at` preenchido.
5. Reexecute o Projeto 1 sobre o mesmo CSV e confirme que os registros existentes (incluindo o excluído logicamente) não são duplicados nem reativados por conta da checagem por `hash`.
6. Gere um relatório assíncrono pela interface Web ou `/api/relatorios`, acompanhe até `CONCLUIDO`, baixe o CSV e explore `/swagger-ui.html`.
