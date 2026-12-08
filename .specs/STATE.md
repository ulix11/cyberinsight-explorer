# STATE

## Decisions

### AD-001
- **Decision**: Integrar `cyberinsight-data-engine` (Projeto 1) e `cyberinsight-explorer` (Projeto 2) via banco PostgreSQL compartilhado (`cyberinsight`, tabela `ataque_cibernetico`), adicionando coluna anulável `deleted_at` (`TIMESTAMP NULL`) para exclusão lógica e retornando HTTP `500` em consultas/relatórios quando a tabela estiver ausente ou sem registros físicos.
- **Reason**: O Projeto 1 é um ingestor CLI (`CommandLineRunner`) sem API HTTP e não pode ser alterado; uma coluna anulável evita quebra de `ddl-auto=update` e de novos `INSERT`s do Projeto 1, enquanto a checagem de contagem física (`== 0`) impede falso positivo quando a primeira etapa ainda não foi executada.
- **Trade-off**: O Projeto 2 depende diretamente do schema da tabela `ataque_cibernetico` do Projeto 1 em vez de manter banco próprio sincronizado por API ou mensageria.
- **Scope**: Entidade `AtaqueCibernetico`, repositórios, serviços de consulta/estatística/relatório e configuração de datasource do Projeto 2.
- **Date**: 2026-12-07
- **Status**: active

### AD-002
- **Decision**: Replicar no Projeto 2 a validação dos 7 campos tipados e o cálculo de `hash` SHA-256 com separador `\u001f` das 25 colunas implementado no Projeto 1, rejeitando duplicatas com HTTP `409 Conflict`.
- **Reason**: A tabela `ataque_cibernetico` impõe `hash NOT NULL` com constraint única `uk_ataque_hash`; manter a mesma fórmula permite que registros criados ou editados via API coexistam com reexecuções idempotentes do Projeto 1 sem gerar duplicidade.
- **Trade-off**: Pequena duplicação controlada da lógica de hash/validação entre dois repositórios independentes, em troca de zero acoplamento de build/JAR entre os projetos.
- **Scope**: Camada de validação, hashing e escrita CRUD (`POST`/`PUT`) do Projeto 2.
- **Date**: 2026-12-07
- **Status**: active

## Handoff

- **Feature**: `api-rest-ataques` (`.specs/features/api-rest-ataques/`)
- **Phase / Task**: Feature implementation and proof verification complete; manual UI walk pending
- **Completed**: Tasks `T1`-`T17`; verifier findings closed in `5ab7d48`, `c42c514`, and `266a48f`; `check_proofs.py` reports 24 pass, 0 fail at `418b155`; `validate_verification.py` exits 0
- **In-progress** (file:line): none
- **Next step**: Walk the Web UI in a browser through sign-in, filters/pagination, statistics, CRUD, language switching, and async report polling; record the result in `tasks.md` `**Walked:**`
- **Blockers**: No browser or browser automation tool is available in this environment; the UI walk needs a user-operated browser
- **Uncommitted files**: `.specs/STATE.md`, `.specs/features/api-rest-ataques/proofs.md`
- **Branch**: `main`
