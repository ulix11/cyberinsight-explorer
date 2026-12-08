# api-rest-ataques verification

**Verdict**: PASS
**Proofs**: `proofs.md` at 266a48f
**Verifier**: independent sub-agent (author != verifier)

## Checks

| Check | Test | Holds |
| --- | --- | --- |
| C1 | `AtaqueControllerTest` `listaAtaquesPaginadosComSucesso` | yes |
| C2 | `AtaqueControllerTest` `buscaAtaqueAtivoPorId` | yes |
| C3 | `AtaqueControllerTest` `retorna404ParaInexistenteOuExcluido` | yes |
| C4 | `AtaqueControllerTest` `criaAtaqueComHashCompativel`; `SecurityConfigTest` `adminCriaAtaqueComHashSha256Compativel` | yes |
| C5 | `AtaqueControllerTest` `rejeitaHashDuplicadoCom409` | yes |
| C6 | `AtaqueControllerTest` `atualizaAtaqueERecalculaHash` | yes |
| C7 | `AtaqueControllerTest` `excluiLogicamenteSemRemoverDoBanco` | yes |
| C8 | `AtaqueControllerTest` `ocultaRegistrosExcluidosEmTodosOsFluxos` | yes |
| C9 | `AtaqueControllerTest` `retorna400QuandoPayloadInvalido` | yes |
| C10 | `AtaqueSpecificationTest` `combinaMultiplosFiltrosSobreAtivos`; `AtaqueControllerTest` `combinaTodosOsDezFiltrosViaHttp` | yes |
| C11 | `AtaqueControllerTest` `retorna400ParaIntervaloDeFiltroInvalido` | yes |
| C12 | `AtaqueControllerTest` `paginaComLimiteEntre1E100` | yes |
| C13 | `AtaqueCiberneticoRepositoryTest` `agregaEstatisticasPorTipoApenasAtivos` | yes |
| C14 | `SecurityConfigTest` `rejeitaRequisicaoSemAutenticacaoCom401` | yes |
| C15 | `SecurityConfigTest` `aplicaAutorizacaoPorPapelUserEAdmin` | yes |
| C16 | `GlobalExceptionHandlerTest` `trataErroBanco503EInesperado500SemStackTrace` | yes |
| C17 | `HashAtaqueTest` `geraMesmoHashDoProjeto1`; `AtaqueCiberneticoTest` `temVinteEOitoAtributosComTextEDeletedAtAnulavel` | yes |
| C18 | `AtaqueControllerTest` `retorna500QuandoPrimeiraEtapaNaoRealizada`; `RelatorioControllerTest` `retorna500QuandoPrimeiraEtapaNaoRealizada`; `AtaqueServiceTest` `lancaPrimeiraEtapaNaoRealizadaQuandoTabelaVaziaOuInexistente` | yes |
| C19 | `RelatorioControllerTest` `geraEConsultaRelatorioAssincrono` | yes |
| C20 | `RelatorioServiceTest` `registraEstadoErroQuandoProcessamentoFalha` | yes |
| C21 | `I18nConfigTest` `resolveMensagensEmPtBrEEn`; `I18nConfigTest` `resolveLocalePorQueryParamLangOuAcceptLanguage` | yes |
| C22 | `WebPageTest`, `OpenApiConfigTest` | yes |
| C23 | `mvn clean package` + `README.md` check | yes |

## Findings

| Finding | Evidence | Fix | Closed |
| --- | --- | --- | --- |
| Malformed filter query params (`scoreMin=abc`, `dataInicio=not-a-date`) return HTTP 500 instead of HTTP 400 (P1.2 AC 2) | Own probe against `HEAD` (`ce52d5b`): `@ModelAttribute AtaqueFiltroDto` (`AtaqueController.java:41`) raises `MethodArgumentNotValidException` on type/date conversion failure, which is unhandled in `GlobalExceptionHandler.java` (`60-66` only handles `MethodArgumentTypeMismatchException`) and falls through to `@ExceptionHandler(Exception.class)` returning HTTP 500 | Add localized HTTP 400 handling and MockMvc coverage for malformed filter values | `5ab7d48` |
| C2 asserts only 2 of the 25 attack attributes | `AtaqueControllerTest.java:63-74` only checked `id`, `hash`, `sourceIp`, `logSource`, and `deletedAt` | Assert all 25 attack attributes in `buscaAtaqueAtivoPorId` | `c42c514` |
| C4 asserts regex `[0-9a-f]{64}` instead of exact Projeto 1 SHA-256 `\u001f` hash | `AtaqueControllerTest.java:101` used a regex and bypassed filters | Assert the exact expected hash and exercise creation through the authenticated `ADMIN` flow | `266a48f` |
| C8 mocks repository filtering and omits asynchronous reports | `AtaqueServiceTest.java:79-99` stubbed repository results and never called `RelatorioService` | Point C8 to integration tests covering listing, `GET /{id}`, statistics, and asynchronous reports | `c42c514` |
| C9 omits `PUT`, 5 of 7 typed fields, and localized message assertion | `AtaqueControllerTest.java:158-168` only sent `POST` and checked two invalid fields | Assert localized errors for both `POST` and `PUT`, covering all seven typed fields | `c42c514` |
| C10 tests `AtaqueSpecification` only at repository layer without HTTP `@ModelAttribute` binding of all 10 filters | Repository test did not exercise the HTTP query parameters | Include an HTTP test combining all ten filters and checking the exact active result | `c42c514` |
| C11 omits localized message text and malformed parameter type cases | `AtaqueControllerTest.java:171-185` lacked localized and malformed-parameter assertions | Assert localized errors and malformed date, score, page, and sort values | `5ab7d48`, `c42c514` |
| C12 omits lower-bound pagination and sort-order assertions at controller layer | `AtaqueControllerTest.java:188-212` lacked those boundary assertions | Assert lower and upper bounds and descending sort order | `c42c514` |
| C15 omits `USER` authorization on `/api/relatorios/**` and `GET /api/ataques` | `SecurityConfigTest.java:84-126` lacked the read and report requests | Verify `USER` can read attacks and schedule/query reports | `c42c514` |
| C17 tests `HashAtaque` only and omits nullable `deleted_at` schema compatibility | The proof omitted `AtaqueCiberneticoTest` | Include the entity and schema compatibility test in C17's proof | `c42c514` |
| C18 omits `POST /api/relatorios` and the missing-table case | The selected test only covered list and statistics with an empty table | Include report controller and service coverage for empty or absent data | `c42c514` |
| C21 does not test `Accept-Language` or `?lang=` resolution | The original test passed hardcoded `Locale` values directly to `MessageSource` | Include the locale resolver test for query parameter and header resolution | `c42c514` |
| Web UI marks failed login as connected and keeps stale fields on `null` during edit | The login handler set the connected label before verifying the API response; form values were not cleared for `null` | Update the login status only after a successful request and clear null form values | `5ab7d48` |
