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
| Tabela Compartilhada | `ataque_cibernetico` (27 atributos: `id`, `hash` único `uk_ataque_hash`, 25 colunas do CSV) | Mesma tabela `ataque_cibernetico`, respeitando `hash` e adicionando `deleted_at` anulável |
| Regra de Compatibilidade | Não conhece colunas exclusivas do Projeto 2 | `deleted_at` (`TIMESTAMP NULL`) preserva `INSERT`s do Projeto 1; `POST`/`PUT` replicam `hash` SHA-256 (`\u001f`) e validação dos 7 campos tipados |

---

## Arquitetura Implementada

- **Persistência (`model`, `repository`):** `AtaqueCibernetico` (27 campos do Projeto 1 + `deletedAt`), `AtaqueCiberneticoRepository` (`countTotalFisico()`, `findByIdAndDeletedAtIsNull`, `existsByHash`, `existsByHashAndIdNot`, `buscarEstatisticasPorTipoAtaque()`) e `AtaqueSpecification` (filtros combinados sobre ativos).
- **Domínio e Validação (`service`):** `HashAtaque` (SHA-256 `\u001f`), `ValidadorAtaque` (7 campos tipados), `AtaqueService` (verificação física da 1ª etapa, CRUD, exclusão lógica, paginação `1..100` e estatísticas) e `RelatorioService` (`CompletableFuture` + `ExecutorService` dedicado + `ConcurrentHashMap` + exportação CSV UTF-8).
- **API REST, Erros e i18n (`controller`, `exception`, `config`):** `AtaqueController`, `RelatorioController`, `GlobalExceptionHandler` (`400`/`404`/`409`/`500`/`503` em `ErroApiDto`), `I18nConfig` (`pt-BR` e `en` via `Accept-Language` e `?lang=`) e `OpenApiConfig` (`basicAuth`).
- **Segurança e Frontend (`security`, `static`):** `SecurityConfig` (Basic Auth com `user`/`ROLE_USER` e `admin`/`ROLE_ADMIN`; `/`, `/index.html`, `/swagger-ui/**`, `/v3/api-docs/**` públicos) e `src/main/resources/static/index.html` (`HTML` + `JavaScript`).

---

## Estrutura Final do Repositório

```text
cyberinsight-explorer/
├── pom.xml                                  # Java 25, Spring Boot 4.2.0, H2 (test), springdoc-openapi 3.2.1
├── README.md                                # Guia de integração Projeto 1 + Projeto 2, endpoints e execução
├── context.md                               # Contexto e evidências do Projeto 2
├── .specs/
│   ├── STATE.md                             # Memória do projeto (AD-001, AD-002 e handoff)
│   └── features/api-rest-ataques/
│       ├── spec.md                          # Especificação aprovada em notação EARS (15 requisitos)
│       ├── context.md                       # Decisões fechadas com o usuário
│       ├── design.md                        # Arquitetura, componentes, contratos e riscos
│       └── tasks.md                         # 17 tarefas atômicas em 4 fases e 23 checks
└── src/
    ├── main/
    │   ├── java/com/ulix11/cyberinsight_explorer/
    │   │   ├── CyberinsightExplorerApplication.java
    │   │   ├── config/                      # I18nConfig, OpenApiConfig
    │   │   ├── controller/                  # AtaqueController, RelatorioController
    │   │   ├── dto/                         # Ataque*, EstatisticaAtaqueDto, PaginaResponseDto, Relatorio*, ErroApiDto
    │   │   ├── exception/                   # GlobalExceptionHandler e exceções de domínio
    │   │   ├── model/                       # AtaqueCibernetico
    │   │   ├── repository/                  # AtaqueCiberneticoRepository, AtaqueSpecification
    │   │   ├── security/                    # SecurityConfig
    │   │   └── service/                     # AtaqueService, HashAtaque, ValidadorAtaque, RelatorioService
    │   └── resources/
    │       ├── application.properties       # PostgreSQL compartilhado (DB_URL, DB_USER, DB_PASSWORD)
    │       ├── messages_pt_BR.properties
    │       ├── messages_en.properties
    │       └── static/index.html            # Interface Web HTML + JavaScript
    └── test/
        ├── java/com/ulix11/cyberinsight_explorer/... # 15 classes de teste (69 testes)
        └── resources/application.properties # H2 em memória (jdbc:h2:mem:ataques)
```

---

## Testes Evidenciados

### Suíte Automatizada Executada em H2 + MockMvc (2026-12-07)

Comando executado (modo sandbox offline com repositório Maven somente leitura):

```bash
mvn -B -q -o -Daether.syncContext.named.factory=noop test
```

Contagens observadas por classe (`69` testes aprovados, `0` falhas, `0` erros, `0` ignorados):

| Classe de Teste | Testes | Resultado |
| --------------- | ------ | --------- |
| `CyberinsightExplorerApplicationTests` | 1 | Aprovado |
| `I18nConfigTest` | 3 | Aprovado |
| `OpenApiConfigTest` | 2 | Aprovado |
| `AtaqueControllerTest` | 11 | Aprovado |
| `RelatorioControllerTest` | 5 | Aprovado |
| `GlobalExceptionHandlerTest` | 5 | Aprovado |
| `AtaqueCiberneticoTest` | 2 | Aprovado |
| `AtaqueCiberneticoRepositoryTest` | 4 | Aprovado |
| `AtaqueSpecificationTest` | 4 | Aprovado |
| `SecurityConfigTest` | 6 | Aprovado |
| `AtaqueServiceTest` | 8 | Aprovado |
| `HashAtaqueTest` | 3 | Aprovado |
| `RelatorioServiceTest` | 5 | Aprovado |
| `ValidadorAtaqueTest` | 8 | Aprovado |
| `WebPageTest` | 2 | Aprovado |
