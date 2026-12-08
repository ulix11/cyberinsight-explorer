# api-rest-ataques proofs

**HEAD**: 418b155
**Tree**: clean
**Shell**: /bin/sh
**Result**: 24 pass, 0 fail

| Check | Proof | Result |
| --- | --- | --- |
| C1 | `mvn -B -q test -Dtest=AtaqueControllerTest#listaAtaquesPaginadosComSucesso` | pass |
| C2 | `mvn -B -q test -Dtest=AtaqueControllerTest#buscaAtaqueAtivoPorId` | pass |
| C3 | `mvn -B -q test -Dtest=AtaqueControllerTest#retorna404ParaInexistenteOuExcluido` | pass |
| C4 | `mvn -B -q test -Dtest=AtaqueControllerTest#criaAtaqueComHashCompativel,SecurityConfigTest#adminCriaAtaqueComHa` | pass |
| C5 | `mvn -B -q test -Dtest=AtaqueControllerTest#rejeitaHashDuplicadoCom409` | pass |
| C6 | `mvn -B -q test -Dtest=AtaqueControllerTest#atualizaAtaqueERecalculaHash` | pass |
| C7 | `mvn -B -q test -Dtest=AtaqueControllerTest#excluiLogicamenteSemRemoverDoBanco` | pass |
| C8 | `mvn -B -q test -Dtest=AtaqueControllerTest#ocultaRegistrosExcluidosEmTodosOsFluxos` | pass |
| C9 | `mvn -B -q test -Dtest=AtaqueControllerTest#retorna400QuandoPayloadInvalido` | pass |
| C10 | `mvn -B -q test -Dtest=AtaqueSpecificationTest#combinaMultiplosFiltrosSobreAtivos,AtaqueControllerTest#combinaT` | pass |
| C11 | `mvn -B -q test -Dtest=AtaqueControllerTest#retorna400ParaIntervaloDeFiltroInvalido` | pass |
| C12 | `mvn -B -q test -Dtest=AtaqueControllerTest#paginaComLimiteEntre1E100` | pass |
| C13 | `mvn -B -q test -Dtest=AtaqueCiberneticoRepositoryTest#agregaEstatisticasPorTipoApenasAtivos` | pass |
| C14 | `mvn -B -q test -Dtest=SecurityConfigTest#rejeitaRequisicaoSemAutenticacaoCom401` | pass |
| C15 | `mvn -B -q test -Dtest=SecurityConfigTest#aplicaAutorizacaoPorPapelUserEAdmin` | pass |
| C16 | `mvn -B -q test -Dtest=GlobalExceptionHandlerTest#trataErroBanco503EInesperado500SemStackTrace` | pass |
| C17 | `mvn -B -q test -Dtest=HashAtaqueTest#geraMesmoHashDoProjeto1,AtaqueCiberneticoTest#temVinteEOitoAtributosComTe` | pass |
| C18 | `mvn -B -q test -Dtest=AtaqueControllerTest#retorna500QuandoPrimeiraEtapaNaoRealizada,RelatorioControllerTest#r` | pass |
| C19 | `mvn -B -q test -Dtest=RelatorioControllerTest#geraEConsultaRelatorioAssincrono` | pass |
| C20 | `mvn -B -q test -Dtest=RelatorioServiceTest#registraEstadoErroQuandoProcessamentoFalha` | pass |
| C21 | `mvn -B -q test -Dtest=I18nConfigTest#resolveMensagensEmPtBrEEn,I18nConfigTest#resolveLocalePorQueryParamLangOu` | pass |
| C22 | `mvn -B -q test -Dtest=WebPageTest,OpenApiConfigTest` | pass |
| C23 | `mvn -B -q clean package && grep -q "cyberinsight-data-engine" README.md && grep -q "mvn test" README.md` | pass |
| Build | `mvn -B -q test-compile` | pass |

## Output

`mvn -B -q test -Dtest=AtaqueControllerTest#listaAtaquesPaginadosComSucesso` - exit 0

```
2026-12-08T02:39:46.016Z  WARN 95989 --- [           main] JpaBaseConfiguration$JpaWebConfiguration : spring.jpa.open-in-view is enabled by default. Therefore, database queries may be performed during view rendering. Explicitly configure spring.jpa.open-in-view to disable this warning
2026-12-08T02:39:46.228Z  INFO 95989 --- [           main] r$InitializeUserDetailsManagerConfigurer : Global AuthenticationManager configured with UserDetailsService bean with name userDetailsService
2026-12-08T02:39:46.585Z  INFO 95989 --- [           main] o.s.b.w.a.WelcomePageHandlerMapping      : Adding welcome page: class path resource [static/index.html]
2026-12-08T02:39:47.340Z  INFO 95989 --- [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-08T02:39:47.346Z  INFO 95989 --- [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-08T02:39:47.356Z  INFO 95989 --- [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 7 ms
2026-12-08T02:39:47.547Z  INFO 95989 --- [           main] c.u.c.controller.AtaqueControllerTest    : Started AtaqueControllerTest in 10.262 seconds (process running for 12.847)
2026-12-08T02:39:47.556Z  WARN 95989 --- [           main] o.s.core.events.SpringDocAppInitializer  : SpringDoc /v3/api-docs endpoint is enabled by default. To disable it in production, set the property 'springdoc.api-docs.enabled=false'
2026-12-08T02:39:47.558Z  WARN 95989 --- [           main] o.s.core.events.SpringDocAppInitializer  : SpringDoc /swagger-ui.html endpoint is enabled by default. To disable it in production, set the property 'springdoc.swagger-ui.enabled=false'
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/codespace/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`mvn -B -q test -Dtest=AtaqueControllerTest#buscaAtaqueAtivoPorId` - exit 0

```
2026-12-08T02:40:08.265Z  WARN 96463 --- [           main] JpaBaseConfiguration$JpaWebConfiguration : spring.jpa.open-in-view is enabled by default. Therefore, database queries may be performed during view rendering. Explicitly configure spring.jpa.open-in-view to disable this warning
2026-12-08T02:40:08.505Z  INFO 96463 --- [           main] r$InitializeUserDetailsManagerConfigurer : Global AuthenticationManager configured with UserDetailsService bean with name userDetailsService
2026-12-08T02:40:09.075Z  INFO 96463 --- [           main] o.s.b.w.a.WelcomePageHandlerMapping      : Adding welcome page: class path resource [static/index.html]
2026-12-08T02:40:09.667Z  INFO 96463 --- [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-08T02:40:09.668Z  INFO 96463 --- [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-08T02:40:09.673Z  INFO 96463 --- [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 5 ms
2026-12-08T02:40:09.844Z  INFO 96463 --- [           main] c.u.c.controller.AtaqueControllerTest    : Started AtaqueControllerTest in 10.648 seconds (process running for 13.317)
2026-12-08T02:40:09.848Z  WARN 96463 --- [           main] o.s.core.events.SpringDocAppInitializer  : SpringDoc /v3/api-docs endpoint is enabled by default. To disable it in production, set the property 'springdoc.api-docs.enabled=false'
2026-12-08T02:40:09.849Z  WARN 96463 --- [           main] o.s.core.events.SpringDocAppInitializer  : SpringDoc /swagger-ui.html endpoint is enabled by default. To disable it in production, set the property 'springdoc.swagger-ui.enabled=false'
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
WARNING: A Java agent has been loaded dynamically (/home/codespace/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
```

`mvn -B -q test -Dtest=AtaqueControllerTest#retorna404ParaInexistenteOuExcluido` - exit 0

```
2026-12-08T02:40:29.491Z  WARN 96925 --- [           main] JpaBaseConfiguration$JpaWebConfiguration : spring.jpa.open-in-view is enabled by default. Therefore, database queries may be performed during view rendering. Explicitly configure spring.jpa.open-in-view to disable this warning
2026-12-08T02:40:29.841Z  INFO 96925 --- [           main] r$InitializeUserDetailsManagerConfigurer : Global AuthenticationManager configured with UserDetailsService bean with name userDetailsService
2026-12-08T02:40:30.167Z  INFO 96925 --- [           main] o.s.b.w.a.WelcomePageHandlerMapping      : Adding welcome page: class path resource [static/index.html]
2026-12-08T02:40:31.063Z  INFO 96925 --- [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-08T02:40:31.065Z  INFO 96925 --- [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-08T02:40:31.070Z  INFO 96925 --- [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 5 ms
2026-12-08T02:40:31.226Z  INFO 96925 --- [           main] c.u.c.controller.AtaqueControllerTest    : Started AtaqueControllerTest in 10.077 seconds (process running for 12.755)
2026-12-08T02:40:31.230Z  WARN 96925 --- [           main] o.s.core.events.SpringDocAppInitializer  : SpringDoc /v3/api-docs endpoint is enabled by default. To disable it in production, set the property 'springdoc.api-docs.enabled=false'
2026-12-08T02:40:31.231Z  WARN 96925 --- [           main] o.s.core.events.SpringDocAppInitializer  : SpringDoc /swagger-ui.html endpoint is enabled by default. To disable it in production, set the property 'springdoc.swagger-ui.enabled=false'
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/codespace/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`mvn -B -q test -Dtest=AtaqueControllerTest#criaAtaqueComHashCompativel,SecurityConfigTest#adminCriaAtaqueComHa` - exit 0

```
	JDBC fetch size: 100
	Pool: DataSourceConnectionProvider
	Minimum pool size: undefined/unknown
	Maximum pool size: undefined/unknown
2026-12-08T02:40:55.506Z  INFO 97404 --- [           main] org.hibernate.orm.core                   : HHH000489: No JTA platform available (set 'hibernate.transaction.jta.platform' to enable JTA platform integration)
2026-12-08T02:40:55.524Z  INFO 97404 --- [           main] j.LocalContainerEntityManagerFactoryBean : Initialized JPA EntityManagerFactory for persistence unit 'default'
2026-12-08T02:40:55.936Z  WARN 97404 --- [           main] JpaBaseConfiguration$JpaWebConfiguration : spring.jpa.open-in-view is enabled by default. Therefore, database queries may be performed during view rendering. Explicitly configure spring.jpa.open-in-view to disable this warning
2026-12-08T02:40:55.978Z  INFO 97404 --- [           main] r$InitializeUserDetailsManagerConfigurer : Global AuthenticationManager configured with UserDetailsService bean with name userDetailsService
2026-12-08T02:40:56.089Z  INFO 97404 --- [           main] o.s.b.w.a.WelcomePageHandlerMapping      : Adding welcome page: class path resource [static/index.html]
2026-12-08T02:40:56.253Z  INFO 97404 --- [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-08T02:40:56.253Z  INFO 97404 --- [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-08T02:40:56.256Z  INFO 97404 --- [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 2 ms
2026-12-08T02:40:56.370Z  INFO 97404 --- [           main] c.u.c.controller.AtaqueControllerTest    : Started AtaqueControllerTest in 1.951 seconds (process running for 16.503)
2026-12-08T02:40:56.374Z  WARN 97404 --- [           main] o.s.core.events.SpringDocAppInitializer  : SpringDoc /v3/api-docs endpoint is enabled by default. To disable it in production, set the property 'springdoc.api-docs.enabled=false'
2026-12-08T02:40:56.375Z  WARN 97404 --- [           main] o.s.core.events.SpringDocAppInitializer  : SpringDoc /swagger-ui.html endpoint is enabled by default. To disable it in production, set the property 'springdoc.swagger-ui.enabled=false'
```

`mvn -B -q test -Dtest=AtaqueControllerTest#rejeitaHashDuplicadoCom409` - exit 0

```
2026-12-08T02:41:17.666Z  WARN 98012 --- [           main] JpaBaseConfiguration$JpaWebConfiguration : spring.jpa.open-in-view is enabled by default. Therefore, database queries may be performed during view rendering. Explicitly configure spring.jpa.open-in-view to disable this warning
2026-12-08T02:41:17.883Z  INFO 98012 --- [           main] r$InitializeUserDetailsManagerConfigurer : Global AuthenticationManager configured with UserDetailsService bean with name userDetailsService
2026-12-08T02:41:18.319Z  INFO 98012 --- [           main] o.s.b.w.a.WelcomePageHandlerMapping      : Adding welcome page: class path resource [static/index.html]
2026-12-08T02:41:18.998Z  INFO 98012 --- [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-08T02:41:19.000Z  INFO 98012 --- [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-08T02:41:19.008Z  INFO 98012 --- [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 6 ms
2026-12-08T02:41:19.176Z  INFO 98012 --- [           main] c.u.c.controller.AtaqueControllerTest    : Started AtaqueControllerTest in 10.418 seconds (process running for 12.881)
2026-12-08T02:41:19.180Z  WARN 98012 --- [           main] o.s.core.events.SpringDocAppInitializer  : SpringDoc /v3/api-docs endpoint is enabled by default. To disable it in production, set the property 'springdoc.api-docs.enabled=false'
2026-12-08T02:41:19.182Z  WARN 98012 --- [           main] o.s.core.events.SpringDocAppInitializer  : SpringDoc /swagger-ui.html endpoint is enabled by default. To disable it in production, set the property 'springdoc.swagger-ui.enabled=false'
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/codespace/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`mvn -B -q test -Dtest=AtaqueControllerTest#atualizaAtaqueERecalculaHash` - exit 0

```
2026-12-08T02:41:41.044Z  WARN 98435 --- [           main] JpaBaseConfiguration$JpaWebConfiguration : spring.jpa.open-in-view is enabled by default. Therefore, database queries may be performed during view rendering. Explicitly configure spring.jpa.open-in-view to disable this warning
2026-12-08T02:41:41.267Z  INFO 98435 --- [           main] r$InitializeUserDetailsManagerConfigurer : Global AuthenticationManager configured with UserDetailsService bean with name userDetailsService
2026-12-08T02:41:41.565Z  INFO 98435 --- [           main] o.s.b.w.a.WelcomePageHandlerMapping      : Adding welcome page: class path resource [static/index.html]
2026-12-08T02:41:42.141Z  INFO 98435 --- [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-08T02:41:42.142Z  INFO 98435 --- [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-08T02:41:42.148Z  INFO 98435 --- [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 5 ms
2026-12-08T02:41:42.298Z  INFO 98435 --- [           main] c.u.c.controller.AtaqueControllerTest    : Started AtaqueControllerTest in 10.469 seconds (process running for 13.104)
2026-12-08T02:41:42.302Z  WARN 98435 --- [           main] o.s.core.events.SpringDocAppInitializer  : SpringDoc /v3/api-docs endpoint is enabled by default. To disable it in production, set the property 'springdoc.api-docs.enabled=false'
2026-12-08T02:41:42.303Z  WARN 98435 --- [           main] o.s.core.events.SpringDocAppInitializer  : SpringDoc /swagger-ui.html endpoint is enabled by default. To disable it in production, set the property 'springdoc.swagger-ui.enabled=false'
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
WARNING: A Java agent has been loaded dynamically (/home/codespace/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
```

`mvn -B -q test -Dtest=AtaqueControllerTest#excluiLogicamenteSemRemoverDoBanco` - exit 0

```
2026-12-08T02:42:02.767Z  WARN 98955 --- [           main] JpaBaseConfiguration$JpaWebConfiguration : spring.jpa.open-in-view is enabled by default. Therefore, database queries may be performed during view rendering. Explicitly configure spring.jpa.open-in-view to disable this warning
2026-12-08T02:42:03.026Z  INFO 98955 --- [           main] r$InitializeUserDetailsManagerConfigurer : Global AuthenticationManager configured with UserDetailsService bean with name userDetailsService
2026-12-08T02:42:03.335Z  INFO 98955 --- [           main] o.s.b.w.a.WelcomePageHandlerMapping      : Adding welcome page: class path resource [static/index.html]
2026-12-08T02:42:04.200Z  INFO 98955 --- [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-08T02:42:04.203Z  INFO 98955 --- [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-08T02:42:04.207Z  INFO 98955 --- [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 4 ms
2026-12-08T02:42:04.377Z  INFO 98955 --- [           main] c.u.c.controller.AtaqueControllerTest    : Started AtaqueControllerTest in 10.182 seconds (process running for 12.602)
2026-12-08T02:42:04.382Z  WARN 98955 --- [           main] o.s.core.events.SpringDocAppInitializer  : SpringDoc /v3/api-docs endpoint is enabled by default. To disable it in production, set the property 'springdoc.api-docs.enabled=false'
2026-12-08T02:42:04.383Z  WARN 98955 --- [           main] o.s.core.events.SpringDocAppInitializer  : SpringDoc /swagger-ui.html endpoint is enabled by default. To disable it in production, set the property 'springdoc.swagger-ui.enabled=false'
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/codespace/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`mvn -B -q test -Dtest=AtaqueControllerTest#ocultaRegistrosExcluidosEmTodosOsFluxos` - exit 0

```
2026-12-08T02:42:24.736Z  WARN 99406 --- [           main] JpaBaseConfiguration$JpaWebConfiguration : spring.jpa.open-in-view is enabled by default. Therefore, database queries may be performed during view rendering. Explicitly configure spring.jpa.open-in-view to disable this warning
2026-12-08T02:42:24.965Z  INFO 99406 --- [           main] r$InitializeUserDetailsManagerConfigurer : Global AuthenticationManager configured with UserDetailsService bean with name userDetailsService
2026-12-08T02:42:25.315Z  INFO 99406 --- [           main] o.s.b.w.a.WelcomePageHandlerMapping      : Adding welcome page: class path resource [static/index.html]
2026-12-08T02:42:26.115Z  INFO 99406 --- [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-08T02:42:26.117Z  INFO 99406 --- [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-08T02:42:26.127Z  INFO 99406 --- [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 8 ms
2026-12-08T02:42:26.410Z  INFO 99406 --- [           main] c.u.c.controller.AtaqueControllerTest    : Started AtaqueControllerTest in 10.348 seconds (process running for 13.037)
2026-12-08T02:42:26.423Z  WARN 99406 --- [           main] o.s.core.events.SpringDocAppInitializer  : SpringDoc /v3/api-docs endpoint is enabled by default. To disable it in production, set the property 'springdoc.api-docs.enabled=false'
2026-12-08T02:42:26.425Z  WARN 99406 --- [           main] o.s.core.events.SpringDocAppInitializer  : SpringDoc /swagger-ui.html endpoint is enabled by default. To disable it in production, set the property 'springdoc.swagger-ui.enabled=false'
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/codespace/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`mvn -B -q test -Dtest=AtaqueControllerTest#retorna400QuandoPayloadInvalido` - exit 0

```
2026-12-08T02:42:46.787Z  WARN 99925 --- [           main] JpaBaseConfiguration$JpaWebConfiguration : spring.jpa.open-in-view is enabled by default. Therefore, database queries may be performed during view rendering. Explicitly configure spring.jpa.open-in-view to disable this warning
2026-12-08T02:42:47.150Z  INFO 99925 --- [           main] r$InitializeUserDetailsManagerConfigurer : Global AuthenticationManager configured with UserDetailsService bean with name userDetailsService
2026-12-08T02:42:47.436Z  INFO 99925 --- [           main] o.s.b.w.a.WelcomePageHandlerMapping      : Adding welcome page: class path resource [static/index.html]
2026-12-08T02:42:48.024Z  INFO 99925 --- [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-08T02:42:48.026Z  INFO 99925 --- [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-08T02:42:48.030Z  INFO 99925 --- [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 4 ms
2026-12-08T02:42:48.216Z  INFO 99925 --- [           main] c.u.c.controller.AtaqueControllerTest    : Started AtaqueControllerTest in 10.132 seconds (process running for 12.58)
2026-12-08T02:42:48.222Z  WARN 99925 --- [           main] o.s.core.events.SpringDocAppInitializer  : SpringDoc /v3/api-docs endpoint is enabled by default. To disable it in production, set the property 'springdoc.api-docs.enabled=false'
2026-12-08T02:42:48.223Z  WARN 99925 --- [           main] o.s.core.events.SpringDocAppInitializer  : SpringDoc /swagger-ui.html endpoint is enabled by default. To disable it in production, set the property 'springdoc.swagger-ui.enabled=false'
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/codespace/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`mvn -B -q test -Dtest=AtaqueSpecificationTest#combinaMultiplosFiltrosSobreAtivos,AtaqueControllerTest#combinaT` - exit 0

```
	JDBC fetch size: 100
	Pool: DataSourceConnectionProvider
	Minimum pool size: undefined/unknown
	Maximum pool size: undefined/unknown
2026-12-08T02:43:09.378Z  INFO 100375 --- [           main] org.hibernate.orm.core                   : HHH000489: No JTA platform available (set 'hibernate.transaction.jta.platform' to enable JTA platform integration)
2026-12-08T02:43:09.385Z  INFO 100375 --- [           main] j.LocalContainerEntityManagerFactoryBean : Initialized JPA EntityManagerFactory for persistence unit 'default'
2026-12-08T02:43:10.136Z  WARN 100375 --- [           main] JpaBaseConfiguration$JpaWebConfiguration : spring.jpa.open-in-view is enabled by default. Therefore, database queries may be performed during view rendering. Explicitly configure spring.jpa.open-in-view to disable this warning
2026-12-08T02:43:10.496Z  INFO 100375 --- [           main] r$InitializeUserDetailsManagerConfigurer : Global AuthenticationManager configured with UserDetailsService bean with name userDetailsService
2026-12-08T02:43:10.965Z  INFO 100375 --- [           main] o.s.b.w.a.WelcomePageHandlerMapping      : Adding welcome page: class path resource [static/index.html]
2026-12-08T02:43:11.548Z  INFO 100375 --- [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-08T02:43:11.550Z  INFO 100375 --- [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-08T02:43:11.555Z  INFO 100375 --- [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 5 ms
2026-12-08T02:43:11.712Z  INFO 100375 --- [           main] c.u.c.controller.AtaqueControllerTest    : Started AtaqueControllerTest in 4.186 seconds (process running for 14.907)
2026-12-08T02:43:11.715Z  WARN 100375 --- [           main] o.s.core.events.SpringDocAppInitializer  : SpringDoc /v3/api-docs endpoint is enabled by default. To disable it in production, set the property 'springdoc.api-docs.enabled=false'
2026-12-08T02:43:11.716Z  WARN 100375 --- [           main] o.s.core.events.SpringDocAppInitializer  : SpringDoc /swagger-ui.html endpoint is enabled by default. To disable it in production, set the property 'springdoc.swagger-ui.enabled=false'
```

`mvn -B -q test -Dtest=AtaqueControllerTest#retorna400ParaIntervaloDeFiltroInvalido` - exit 0

```
2026-12-08T02:43:30.506Z  WARN 100848 --- [           main] JpaBaseConfiguration$JpaWebConfiguration : spring.jpa.open-in-view is enabled by default. Therefore, database queries may be performed during view rendering. Explicitly configure spring.jpa.open-in-view to disable this warning
2026-12-08T02:43:30.884Z  INFO 100848 --- [           main] r$InitializeUserDetailsManagerConfigurer : Global AuthenticationManager configured with UserDetailsService bean with name userDetailsService
2026-12-08T02:43:31.156Z  INFO 100848 --- [           main] o.s.b.w.a.WelcomePageHandlerMapping      : Adding welcome page: class path resource [static/index.html]
2026-12-08T02:43:31.882Z  INFO 100848 --- [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-08T02:43:31.884Z  INFO 100848 --- [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-08T02:43:31.888Z  INFO 100848 --- [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 3 ms
2026-12-08T02:43:32.099Z  INFO 100848 --- [           main] c.u.c.controller.AtaqueControllerTest    : Started AtaqueControllerTest in 10.338 seconds (process running for 12.9)
2026-12-08T02:43:32.103Z  WARN 100848 --- [           main] o.s.core.events.SpringDocAppInitializer  : SpringDoc /v3/api-docs endpoint is enabled by default. To disable it in production, set the property 'springdoc.api-docs.enabled=false'
2026-12-08T02:43:32.104Z  WARN 100848 --- [           main] o.s.core.events.SpringDocAppInitializer  : SpringDoc /swagger-ui.html endpoint is enabled by default. To disable it in production, set the property 'springdoc.swagger-ui.enabled=false'
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/codespace/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`mvn -B -q test -Dtest=AtaqueControllerTest#paginaComLimiteEntre1E100` - exit 0

```
2026-12-08T02:43:51.383Z  WARN 101323 --- [           main] JpaBaseConfiguration$JpaWebConfiguration : spring.jpa.open-in-view is enabled by default. Therefore, database queries may be performed during view rendering. Explicitly configure spring.jpa.open-in-view to disable this warning
2026-12-08T02:43:51.578Z  INFO 101323 --- [           main] r$InitializeUserDetailsManagerConfigurer : Global AuthenticationManager configured with UserDetailsService bean with name userDetailsService
2026-12-08T02:43:51.921Z  INFO 101323 --- [           main] o.s.b.w.a.WelcomePageHandlerMapping      : Adding welcome page: class path resource [static/index.html]
2026-12-08T02:43:52.558Z  INFO 101323 --- [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-08T02:43:52.560Z  INFO 101323 --- [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-08T02:43:52.567Z  INFO 101323 --- [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 5 ms
2026-12-08T02:43:52.763Z  INFO 101323 --- [           main] c.u.c.controller.AtaqueControllerTest    : Started AtaqueControllerTest in 9.641 seconds (process running for 12.072)
2026-12-08T02:43:52.768Z  WARN 101323 --- [           main] o.s.core.events.SpringDocAppInitializer  : SpringDoc /v3/api-docs endpoint is enabled by default. To disable it in production, set the property 'springdoc.api-docs.enabled=false'
2026-12-08T02:43:52.769Z  WARN 101323 --- [           main] o.s.core.events.SpringDocAppInitializer  : SpringDoc /swagger-ui.html endpoint is enabled by default. To disable it in production, set the property 'springdoc.swagger-ui.enabled=false'
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/codespace/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`mvn -B -q test -Dtest=AtaqueCiberneticoRepositoryTest#agregaEstatisticasPorTipoApenasAtivos` - exit 0

```
2026-12-08T02:44:09.693Z  INFO 101781 --- [           main] j.LocalContainerEntityManagerFactoryBean : Initialized JPA EntityManagerFactory for persistence unit 'default'
2026-12-08T02:44:09.890Z  INFO 101781 --- [           main] o.s.d.j.r.query.QueryEnhancerFactories   : Hibernate is in classpath; If applicable, HQL parser will be used.
2026-12-08T02:44:11.469Z  INFO 101781 --- [           main] c.u.c.r.AtaqueCiberneticoRepositoryTest  : Started AtaqueCiberneticoRepositoryTest in 6.873 seconds (process running for 9.337)
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
WARNING: A Java agent has been loaded dynamically (/home/codespace/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
Hibernate: insert into ataque_cibernetico (action_taken,alerts_warnings,anomaly_scores,attack_signature,attack_type,deleted_at,destination_ip,destination_port,device_information,firewall_logs,geo_location_data,hash,ids_ips_alerts,log_source,malware_indicators,network_segment,packet_length,packet_type,payload_data,protocol,proxy_information,severity_level,source_ip,source_port,timestamp,traffic_type,user_information,id) values (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,default)
Hibernate: insert into ataque_cibernetico (action_taken,alerts_warnings,anomaly_scores,attack_signature,attack_type,deleted_at,destination_ip,destination_port,device_information,firewall_logs,geo_location_data,hash,ids_ips_alerts,log_source,malware_indicators,network_segment,packet_length,packet_type,payload_data,protocol,proxy_information,severity_level,source_ip,source_port,timestamp,traffic_type,user_information,id) values (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,default)
Hibernate: insert into ataque_cibernetico (action_taken,alerts_warnings,anomaly_scores,attack_signature,attack_type,deleted_at,destination_ip,destination_port,device_information,firewall_logs,geo_location_data,hash,ids_ips_alerts,log_source,malware_indicators,network_segment,packet_length,packet_type,payload_data,protocol,proxy_information,severity_level,source_ip,source_port,timestamp,traffic_type,user_information,id) values (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,default)
Hibernate: insert into ataque_cibernetico (action_taken,alerts_warnings,anomaly_scores,attack_signature,attack_type,deleted_at,destination_ip,destination_port,device_information,firewall_logs,geo_location_data,hash,ids_ips_alerts,log_source,malware_indicators,network_segment,packet_length,packet_type,payload_data,protocol,proxy_information,severity_level,source_ip,source_port,timestamp,traffic_type,user_information,id) values (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,default)
Hibernate: insert into ataque_cibernetico (action_taken,alerts_warnings,anomaly_scores,attack_signature,attack_type,deleted_at,destination_ip,destination_port,device_information,firewall_logs,geo_location_data,hash,ids_ips_alerts,log_source,malware_indicators,network_segment,packet_length,packet_type,payload_data,protocol,proxy_information,severity_level,source_ip,source_port,timestamp,traffic_type,user_information,id) values (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,default)
Hibernate: select ac1_0.attack_type,count(ac1_0.id),coalesce(avg(ac1_0.anomaly_scores),0.0) from ataque_cibernetico ac1_0 where ac1_0.deleted_at is null group by ac1_0.attack_type order by count(ac1_0.id) desc,ac1_0.attack_type
```

`mvn -B -q test -Dtest=SecurityConfigTest#rejeitaRequisicaoSemAutenticacaoCom401` - exit 0

```
2026-12-08T02:44:31.176Z  WARN 102182 --- [           main] JpaBaseConfiguration$JpaWebConfiguration : spring.jpa.open-in-view is enabled by default. Therefore, database queries may be performed during view rendering. Explicitly configure spring.jpa.open-in-view to disable this warning
2026-12-08T02:44:31.514Z  INFO 102182 --- [           main] r$InitializeUserDetailsManagerConfigurer : Global AuthenticationManager configured with UserDetailsService bean with name userDetailsService
2026-12-08T02:44:31.779Z  INFO 102182 --- [           main] o.s.b.w.a.WelcomePageHandlerMapping      : Adding welcome page: class path resource [static/index.html]
2026-12-08T02:44:32.461Z  INFO 102182 --- [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-08T02:44:32.464Z  INFO 102182 --- [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-08T02:44:32.474Z  INFO 102182 --- [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 9 ms
2026-12-08T02:44:32.660Z  INFO 102182 --- [           main] c.u.c.security.SecurityConfigTest        : Started SecurityConfigTest in 10.306 seconds (process running for 12.789)
2026-12-08T02:44:32.668Z  WARN 102182 --- [           main] o.s.core.events.SpringDocAppInitializer  : SpringDoc /v3/api-docs endpoint is enabled by default. To disable it in production, set the property 'springdoc.api-docs.enabled=false'
2026-12-08T02:44:32.669Z  WARN 102182 --- [           main] o.s.core.events.SpringDocAppInitializer  : SpringDoc /swagger-ui.html endpoint is enabled by default. To disable it in production, set the property 'springdoc.swagger-ui.enabled=false'
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/codespace/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`mvn -B -q test -Dtest=SecurityConfigTest#aplicaAutorizacaoPorPapelUserEAdmin` - exit 0

```
2026-12-08T02:44:52.733Z  WARN 102651 --- [           main] JpaBaseConfiguration$JpaWebConfiguration : spring.jpa.open-in-view is enabled by default. Therefore, database queries may be performed during view rendering. Explicitly configure spring.jpa.open-in-view to disable this warning
2026-12-08T02:44:52.916Z  INFO 102651 --- [           main] r$InitializeUserDetailsManagerConfigurer : Global AuthenticationManager configured with UserDetailsService bean with name userDetailsService
2026-12-08T02:44:53.219Z  INFO 102651 --- [           main] o.s.b.w.a.WelcomePageHandlerMapping      : Adding welcome page: class path resource [static/index.html]
2026-12-08T02:44:54.063Z  INFO 102651 --- [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-08T02:44:54.064Z  INFO 102651 --- [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-08T02:44:54.068Z  INFO 102651 --- [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 3 ms
2026-12-08T02:44:54.220Z  INFO 102651 --- [           main] c.u.c.security.SecurityConfigTest        : Started SecurityConfigTest in 10.747 seconds (process running for 12.942)
2026-12-08T02:44:54.224Z  WARN 102651 --- [           main] o.s.core.events.SpringDocAppInitializer  : SpringDoc /v3/api-docs endpoint is enabled by default. To disable it in production, set the property 'springdoc.api-docs.enabled=false'
2026-12-08T02:44:54.225Z  WARN 102651 --- [           main] o.s.core.events.SpringDocAppInitializer  : SpringDoc /swagger-ui.html endpoint is enabled by default. To disable it in production, set the property 'springdoc.swagger-ui.enabled=false'
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/codespace/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`mvn -B -q test -Dtest=GlobalExceptionHandlerTest#trataErroBanco503EInesperado500SemStackTrace` - exit 0

```
	at org.junit.platform.launcher.core.ClasspathAlignmentCheckingLauncherInterceptor.intercept(ClasspathAlignmentCheckingLauncherInterceptor.java:25)
	at org.junit.platform.launcher.core.InterceptingLauncher.execute(InterceptingLauncher.java:65)
	at org.junit.platform.launcher.core.DelegatingLauncher.execute(DelegatingLauncher.java:71)
	at java.base/jdk.internal.reflect.DirectMethodHandleAccessor.invoke(DirectMethodHandleAccessor.java:104)
	at java.base/java.lang.reflect.Method.invoke(Method.java:565)
	at org.apache.maven.surefire.api.util.ReflectionUtils.invokeMethodWithArray(ReflectionUtils.java:125)
	at org.apache.maven.surefire.junitplatform.LauncherAdapter.executeWithCancellationToken(LauncherAdapter.java:68)
	at org.apache.maven.surefire.junitplatform.LauncherAdapter.execute(LauncherAdapter.java:54)
	at org.apache.maven.surefire.junitplatform.JUnitPlatformProvider.execute(JUnitPlatformProvider.java:334)
	at org.apache.maven.surefire.junitplatform.JUnitPlatformProvider.invokeAllTests(JUnitPlatformProvider.java:304)
	at org.apache.maven.surefire.junitplatform.JUnitPlatformProvider.invoke(JUnitPlatformProvider.java:251)
	at org.apache.maven.surefire.booter.ForkedBooter.runSuitesInProcess(ForkedBooter.java:409)
	at org.apache.maven.surefire.booter.ForkedBooter.execute(ForkedBooter.java:190)
	at org.apache.maven.surefire.booter.ForkedBooter.run(ForkedBooter.java:547)
	at org.apache.maven.surefire.booter.ForkedBooter.main(ForkedBooter.java:535)
```

`mvn -B -q test -Dtest=HashAtaqueTest#geraMesmoHashDoProjeto1,AtaqueCiberneticoTest#temVinteEOitoAtributosComTe` - exit 0

```
	Pool: DataSourceConnectionProvider
	Minimum pool size: undefined/unknown
	Maximum pool size: undefined/unknown
2026-12-08T02:45:23.341Z  INFO 103416 --- [           main] org.hibernate.orm.core                   : HHH000489: No JTA platform available (set 'hibernate.transaction.jta.platform' to enable JTA platform integration)
Hibernate: drop table if exists ataque_cibernetico cascade 
Hibernate: create table ataque_cibernetico (anomaly_scores float(53), destination_port integer, packet_length integer, source_port integer, deleted_at timestamp(6), id bigint generated by default as identity, timestamp timestamp(6), action_taken varchar(255), alerts_warnings varchar(255), attack_signature varchar(255), attack_type varchar(255), destination_ip varchar(255), device_information TEXT, firewall_logs varchar(255), geo_location_data varchar(255), hash varchar(255) not null, ids_ips_alerts varchar(255), log_source varchar(255), malware_indicators varchar(255), network_segment varchar(255), packet_type varchar(255), payload_data TEXT, protocol varchar(255), proxy_information varchar(255), severity_level varchar(255), source_ip varchar(255), traffic_type varchar(255), user_information varchar(255), primary key (id), constraint uk_ataque_hash unique (hash))
2026-12-08T02:45:23.390Z  INFO 103416 --- [           main] j.LocalContainerEntityManagerFactoryBean : Initialized JPA EntityManagerFactory for persistence unit 'default'
2026-12-08T02:45:23.540Z  INFO 103416 --- [           main] o.s.d.j.r.query.QueryEnhancerFactories   : Hibernate is in classpath; If applicable, HQL parser will be used.
2026-12-08T02:45:25.391Z  INFO 103416 --- [           main] c.u.c.model.AtaqueCiberneticoTest        : Started AtaqueCiberneticoTest in 7.254 seconds (process running for 9.716)
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/codespace/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`mvn -B -q test -Dtest=AtaqueControllerTest#retorna500QuandoPrimeiraEtapaNaoRealizada,RelatorioControllerTest#r` - exit 0

```
	Pool: DataSourceConnectionProvider
	Minimum pool size: undefined/unknown
	Maximum pool size: undefined/unknown
2026-12-08T02:45:49.677Z  INFO 103804 --- [           main] org.hibernate.orm.core                   : HHH000489: No JTA platform available (set 'hibernate.transaction.jta.platform' to enable JTA platform integration)
2026-12-08T02:45:49.696Z  INFO 103804 --- [           main] j.LocalContainerEntityManagerFactoryBean : Initialized JPA EntityManagerFactory for persistence unit 'default'
2026-12-08T02:45:50.089Z  WARN 103804 --- [           main] JpaBaseConfiguration$JpaWebConfiguration : spring.jpa.open-in-view is enabled by default. Therefore, database queries may be performed during view rendering. Explicitly configure spring.jpa.open-in-view to disable this warning
2026-12-08T02:45:50.182Z  INFO 103804 --- [           main] r$InitializeUserDetailsManagerConfigurer : Global AuthenticationManager configured with UserDetailsService bean with name userDetailsService
2026-12-08T02:45:50.447Z  INFO 103804 --- [           main] o.s.b.w.a.WelcomePageHandlerMapping      : Adding welcome page: class path resource [static/index.html]
2026-12-08T02:45:50.817Z  INFO 103804 --- [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-08T02:45:50.818Z  INFO 103804 --- [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-08T02:45:50.820Z  INFO 103804 --- [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-08T02:45:50.869Z  INFO 103804 --- [           main] c.u.c.c.RelatorioControllerTest          : Started RelatorioControllerTest in 2.084 seconds (process running for 17.396)
2026-12-08T02:45:50.870Z  WARN 103804 --- [           main] o.s.core.events.SpringDocAppInitializer  : SpringDoc /v3/api-docs endpoint is enabled by default. To disable it in production, set the property 'springdoc.api-docs.enabled=false'
2026-12-08T02:45:50.872Z  WARN 103804 --- [           main] o.s.core.events.SpringDocAppInitializer  : SpringDoc /swagger-ui.html endpoint is enabled by default. To disable it in production, set the property 'springdoc.swagger-ui.enabled=false'
2026-12-08T02:45:51.106Z  WARN 103804 --- [           main] c.u.c.exception.GlobalExceptionHandler   : Consulta bloqueada antes da execução do Projeto 1 em /api/relatorios
```

`mvn -B -q test -Dtest=RelatorioControllerTest#geraEConsultaRelatorioAssincrono` - exit 0

```
2026-12-08T02:46:09.840Z  WARN 104335 --- [           main] JpaBaseConfiguration$JpaWebConfiguration : spring.jpa.open-in-view is enabled by default. Therefore, database queries may be performed during view rendering. Explicitly configure spring.jpa.open-in-view to disable this warning
2026-12-08T02:46:10.090Z  INFO 104335 --- [           main] r$InitializeUserDetailsManagerConfigurer : Global AuthenticationManager configured with UserDetailsService bean with name userDetailsService
2026-12-08T02:46:10.793Z  INFO 104335 --- [           main] o.s.b.w.a.WelcomePageHandlerMapping      : Adding welcome page: class path resource [static/index.html]
2026-12-08T02:46:11.392Z  INFO 104335 --- [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-08T02:46:11.397Z  INFO 104335 --- [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-08T02:46:11.404Z  INFO 104335 --- [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 6 ms
2026-12-08T02:46:11.597Z  INFO 104335 --- [           main] c.u.c.c.RelatorioControllerTest          : Started RelatorioControllerTest in 10.652 seconds (process running for 13.14)
2026-12-08T02:46:11.601Z  WARN 104335 --- [           main] o.s.core.events.SpringDocAppInitializer  : SpringDoc /v3/api-docs endpoint is enabled by default. To disable it in production, set the property 'springdoc.api-docs.enabled=false'
2026-12-08T02:46:11.602Z  WARN 104335 --- [           main] o.s.core.events.SpringDocAppInitializer  : SpringDoc /swagger-ui.html endpoint is enabled by default. To disable it in production, set the property 'springdoc.swagger-ui.enabled=false'
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
WARNING: A Java agent has been loaded dynamically (/home/codespace/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
```

`mvn -B -q test -Dtest=RelatorioServiceTest#registraEstadoErroQuandoProcessamentoFalha` - exit 0

```
	at org.junit.platform.launcher.core.ClasspathAlignmentCheckingLauncherInterceptor.intercept(ClasspathAlignmentCheckingLauncherInterceptor.java:25) ~[junit-platform-launcher-6.1.3.jar:6.1.3]
	at org.junit.platform.launcher.core.InterceptingLauncher.execute(InterceptingLauncher.java:65) ~[junit-platform-launcher-6.1.3.jar:6.1.3]
	at org.junit.platform.launcher.core.DelegatingLauncher.execute(DelegatingLauncher.java:71) ~[junit-platform-launcher-6.1.3.jar:6.1.3]
	at java.base/jdk.internal.reflect.DirectMethodHandleAccessor.invoke(DirectMethodHandleAccessor.java:104) ~[na:na]
	at java.base/java.lang.reflect.Method.invoke(Method.java:565) ~[na:na]
	at org.apache.maven.surefire.api.util.ReflectionUtils.invokeMethodWithArray(ReflectionUtils.java:125) ~[surefire-api-3.6.1.jar:3.6.1]
	at org.apache.maven.surefire.junitplatform.LauncherAdapter.executeWithCancellationToken(LauncherAdapter.java:68) ~[surefire-junit-platform-3.6.1.jar:3.6.1]
	at org.apache.maven.surefire.junitplatform.LauncherAdapter.execute(LauncherAdapter.java:54) ~[surefire-junit-platform-3.6.1.jar:3.6.1]
	at org.apache.maven.surefire.junitplatform.JUnitPlatformProvider.execute(JUnitPlatformProvider.java:334) ~[surefire-junit-platform-3.6.1.jar:3.6.1]
	at org.apache.maven.surefire.junitplatform.JUnitPlatformProvider.invokeAllTests(JUnitPlatformProvider.java:304) ~[surefire-junit-platform-3.6.1.jar:3.6.1]
	at org.apache.maven.surefire.junitplatform.JUnitPlatformProvider.invoke(JUnitPlatformProvider.java:251) ~[surefire-junit-platform-3.6.1.jar:3.6.1]
	at org.apache.maven.surefire.booter.ForkedBooter.runSuitesInProcess(ForkedBooter.java:409) ~[surefire-booter-3.6.1.jar:3.6.1]
	at org.apache.maven.surefire.booter.ForkedBooter.execute(ForkedBooter.java:190) ~[surefire-booter-3.6.1.jar:3.6.1]
	at org.apache.maven.surefire.booter.ForkedBooter.run(ForkedBooter.java:547) ~[surefire-booter-3.6.1.jar:3.6.1]
	at org.apache.maven.surefire.booter.ForkedBooter.main(ForkedBooter.java:535) ~[surefire-booter-3.6.1.jar:3.6.1]
```

`mvn -B -q test -Dtest=I18nConfigTest#resolveMensagensEmPtBrEEn,I18nConfigTest#resolveLocalePorQueryParamLangOu` - exit 0

```
(no output)
```

`mvn -B -q test -Dtest=WebPageTest,OpenApiConfigTest` - exit 0

```
2026-12-08T02:47:04.309Z  INFO 105537 --- [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-08T02:47:04.311Z  INFO 105537 --- [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-08T02:47:04.315Z  INFO 105537 --- [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 4 ms
2026-12-08T02:47:04.514Z  INFO 105537 --- [           main] c.u.c.web.WebPageTest                    : Started WebPageTest in 10.404 seconds (process running for 12.563)
2026-12-08T02:47:04.519Z  WARN 105537 --- [           main] o.s.core.events.SpringDocAppInitializer  : SpringDoc /v3/api-docs endpoint is enabled by default. To disable it in production, set the property 'springdoc.api-docs.enabled=false'
2026-12-08T02:47:04.520Z  WARN 105537 --- [           main] o.s.core.events.SpringDocAppInitializer  : SpringDoc /swagger-ui.html endpoint is enabled by default. To disable it in production, set the property 'springdoc.swagger-ui.enabled=false'
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
WARNING: A Java agent has been loaded dynamically (/home/codespace/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
2026-12-08T02:47:05.633Z  INFO 105537 --- [           main] t.c.s.AnnotationConfigContextLoaderUtils : Could not detect default configuration classes for test class [com.ulix11.cyberinsight_explorer.config.OpenApiConfigTest]: OpenApiConfigTest does not declare any static, non-private, non-final, nested classes annotated with @Configuration.
2026-12-08T02:47:05.701Z  INFO 105537 --- [           main] .b.t.c.SpringBootTestContextBootstrapper : Found @SpringBootConfiguration com.ulix11.cyberinsight_explorer.CyberinsightExplorerApplication for test class com.ulix11.cyberinsight_explorer.config.OpenApiConfigTest
2026-12-08T02:47:06.881Z  INFO 105537 --- [           main] o.springdoc.api.AbstractOpenApiResource  : Init duration for springdoc-openapi is: 928 ms
```

`mvn -B -q clean package && grep -q "cyberinsight-data-engine" README.md && grep -q "mvn test" README.md` - exit 0

```
	at org.apache.maven.surefire.booter.ForkedBooter.run(ForkedBooter.java:547) ~[surefire-booter-3.6.1.jar:3.6.1]
	at org.apache.maven.surefire.booter.ForkedBooter.main(ForkedBooter.java:535) ~[surefire-booter-3.6.1.jar:3.6.1]

2026-12-08T02:47:46.285Z  INFO 106133 --- [           main] o.s.mock.web.MockServletContext          : Initializing Spring TestDispatcherServlet ''
2026-12-08T02:47:46.285Z  INFO 106133 --- [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-08T02:47:46.285Z  INFO 106133 --- [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 0 ms
2026-12-08T02:47:46.287Z  WARN 106133 --- [           main] c.u.c.exception.GlobalExceptionHandler   : Consulta bloqueada antes da execução do Projeto 1 em /probe/primeira-etapa
2026-12-08T02:47:46.303Z  INFO 106133 --- [           main] o.s.mock.web.MockServletContext          : Initializing Spring TestDispatcherServlet ''
2026-12-08T02:47:46.304Z  INFO 106133 --- [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-08T02:47:46.304Z  INFO 106133 --- [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 0 ms
2026-12-08T02:47:46.342Z  INFO 106133 --- [           main] o.s.mock.web.MockServletContext          : Initializing Spring TestDispatcherServlet ''
2026-12-08T02:47:46.343Z  INFO 106133 --- [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-08T02:47:46.344Z  INFO 106133 --- [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-08T02:47:46.354Z  INFO 106133 --- [           main] t.c.s.AnnotationConfigContextLoaderUtils : Could not detect default configuration classes for test class [com.ulix11.cyberinsight_explorer.CyberinsightExplorerApplicationTests]: CyberinsightExplorerApplicationTests does not declare any static, non-private, non-final, nested classes annotated with @Configuration.
2026-12-08T02:47:46.360Z  INFO 106133 --- [           main] .b.t.c.SpringBootTestContextBootstrapper : Found @SpringBootConfiguration com.ulix11.cyberinsight_explorer.CyberinsightExplorerApplication for test class com.ulix11.cyberinsight_explorer.CyberinsightExplorerApplicationTests
```
