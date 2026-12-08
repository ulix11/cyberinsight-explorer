# api-rest-ataques proofs

**HEAD**: 266a48f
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
2026-12-08T01:49:17.332Z  WARN 49766 --- [           main] JpaBaseConfiguration$JpaWebConfiguration : spring.jpa.open-in-view is enabled by default. Therefore, database queries may be performed during view rendering. Explicitly configure spring.jpa.open-in-view to disable this warning
2026-12-08T01:49:17.579Z  INFO 49766 --- [           main] r$InitializeUserDetailsManagerConfigurer : Global AuthenticationManager configured with UserDetailsService bean with name userDetailsService
2026-12-08T01:49:17.870Z  INFO 49766 --- [           main] o.s.b.w.a.WelcomePageHandlerMapping      : Adding welcome page: class path resource [static/index.html]
2026-12-08T01:49:18.798Z  INFO 49766 --- [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-08T01:49:18.800Z  INFO 49766 --- [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-08T01:49:18.805Z  INFO 49766 --- [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 5 ms
2026-12-08T01:49:19.206Z  INFO 49766 --- [           main] c.u.c.controller.AtaqueControllerTest    : Started AtaqueControllerTest in 10.966 seconds (process running for 13.098)
2026-12-08T01:49:19.217Z  WARN 49766 --- [           main] o.s.core.events.SpringDocAppInitializer  : SpringDoc /v3/api-docs endpoint is enabled by default. To disable it in production, set the property 'springdoc.api-docs.enabled=false'
2026-12-08T01:49:19.218Z  WARN 49766 --- [           main] o.s.core.events.SpringDocAppInitializer  : SpringDoc /swagger-ui.html endpoint is enabled by default. To disable it in production, set the property 'springdoc.swagger-ui.enabled=false'
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/codespace/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`mvn -B -q test -Dtest=AtaqueControllerTest#buscaAtaqueAtivoPorId` - exit 0

```
2026-12-08T01:49:38.634Z  WARN 50223 --- [           main] JpaBaseConfiguration$JpaWebConfiguration : spring.jpa.open-in-view is enabled by default. Therefore, database queries may be performed during view rendering. Explicitly configure spring.jpa.open-in-view to disable this warning
2026-12-08T01:49:38.817Z  INFO 50223 --- [           main] r$InitializeUserDetailsManagerConfigurer : Global AuthenticationManager configured with UserDetailsService bean with name userDetailsService
2026-12-08T01:49:39.096Z  INFO 50223 --- [           main] o.s.b.w.a.WelcomePageHandlerMapping      : Adding welcome page: class path resource [static/index.html]
2026-12-08T01:49:39.767Z  INFO 50223 --- [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-08T01:49:39.770Z  INFO 50223 --- [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-08T01:49:39.787Z  INFO 50223 --- [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 14 ms
2026-12-08T01:49:40.266Z  INFO 50223 --- [           main] c.u.c.controller.AtaqueControllerTest    : Started AtaqueControllerTest in 9.835 seconds (process running for 12.517)
2026-12-08T01:49:40.271Z  WARN 50223 --- [           main] o.s.core.events.SpringDocAppInitializer  : SpringDoc /v3/api-docs endpoint is enabled by default. To disable it in production, set the property 'springdoc.api-docs.enabled=false'
2026-12-08T01:49:40.272Z  WARN 50223 --- [           main] o.s.core.events.SpringDocAppInitializer  : SpringDoc /swagger-ui.html endpoint is enabled by default. To disable it in production, set the property 'springdoc.swagger-ui.enabled=false'
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/codespace/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`mvn -B -q test -Dtest=AtaqueControllerTest#retorna404ParaInexistenteOuExcluido` - exit 0

```
2026-12-08T01:49:59.849Z  WARN 50679 --- [           main] JpaBaseConfiguration$JpaWebConfiguration : spring.jpa.open-in-view is enabled by default. Therefore, database queries may be performed during view rendering. Explicitly configure spring.jpa.open-in-view to disable this warning
2026-12-08T01:50:00.329Z  INFO 50679 --- [           main] r$InitializeUserDetailsManagerConfigurer : Global AuthenticationManager configured with UserDetailsService bean with name userDetailsService
2026-12-08T01:50:00.788Z  INFO 50679 --- [           main] o.s.b.w.a.WelcomePageHandlerMapping      : Adding welcome page: class path resource [static/index.html]
2026-12-08T01:50:01.555Z  INFO 50679 --- [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-08T01:50:01.557Z  INFO 50679 --- [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-08T01:50:01.562Z  INFO 50679 --- [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 5 ms
2026-12-08T01:50:01.725Z  INFO 50679 --- [           main] c.u.c.controller.AtaqueControllerTest    : Started AtaqueControllerTest in 10.385 seconds (process running for 12.974)
2026-12-08T01:50:01.730Z  WARN 50679 --- [           main] o.s.core.events.SpringDocAppInitializer  : SpringDoc /v3/api-docs endpoint is enabled by default. To disable it in production, set the property 'springdoc.api-docs.enabled=false'
2026-12-08T01:50:01.732Z  WARN 50679 --- [           main] o.s.core.events.SpringDocAppInitializer  : SpringDoc /swagger-ui.html endpoint is enabled by default. To disable it in production, set the property 'springdoc.swagger-ui.enabled=false'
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
2026-12-08T01:50:26.094Z  INFO 51159 --- [           main] org.hibernate.orm.core                   : HHH000489: No JTA platform available (set 'hibernate.transaction.jta.platform' to enable JTA platform integration)
2026-12-08T01:50:26.103Z  INFO 51159 --- [           main] j.LocalContainerEntityManagerFactoryBean : Initialized JPA EntityManagerFactory for persistence unit 'default'
2026-12-08T01:50:26.631Z  WARN 51159 --- [           main] JpaBaseConfiguration$JpaWebConfiguration : spring.jpa.open-in-view is enabled by default. Therefore, database queries may be performed during view rendering. Explicitly configure spring.jpa.open-in-view to disable this warning
2026-12-08T01:50:26.683Z  INFO 51159 --- [           main] r$InitializeUserDetailsManagerConfigurer : Global AuthenticationManager configured with UserDetailsService bean with name userDetailsService
2026-12-08T01:50:26.826Z  INFO 51159 --- [           main] o.s.b.w.a.WelcomePageHandlerMapping      : Adding welcome page: class path resource [static/index.html]
2026-12-08T01:50:26.970Z  INFO 51159 --- [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-08T01:50:26.971Z  INFO 51159 --- [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-08T01:50:26.973Z  INFO 51159 --- [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 1 ms
2026-12-08T01:50:27.034Z  INFO 51159 --- [           main] c.u.c.controller.AtaqueControllerTest    : Started AtaqueControllerTest in 2.196 seconds (process running for 16.402)
2026-12-08T01:50:27.036Z  WARN 51159 --- [           main] o.s.core.events.SpringDocAppInitializer  : SpringDoc /v3/api-docs endpoint is enabled by default. To disable it in production, set the property 'springdoc.api-docs.enabled=false'
2026-12-08T01:50:27.037Z  WARN 51159 --- [           main] o.s.core.events.SpringDocAppInitializer  : SpringDoc /swagger-ui.html endpoint is enabled by default. To disable it in production, set the property 'springdoc.swagger-ui.enabled=false'
```

`mvn -B -q test -Dtest=AtaqueControllerTest#rejeitaHashDuplicadoCom409` - exit 0

```
2026-12-08T01:50:46.168Z  WARN 51661 --- [           main] JpaBaseConfiguration$JpaWebConfiguration : spring.jpa.open-in-view is enabled by default. Therefore, database queries may be performed during view rendering. Explicitly configure spring.jpa.open-in-view to disable this warning
2026-12-08T01:50:46.378Z  INFO 51661 --- [           main] r$InitializeUserDetailsManagerConfigurer : Global AuthenticationManager configured with UserDetailsService bean with name userDetailsService
2026-12-08T01:50:46.733Z  INFO 51661 --- [           main] o.s.b.w.a.WelcomePageHandlerMapping      : Adding welcome page: class path resource [static/index.html]
2026-12-08T01:50:47.480Z  INFO 51661 --- [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-08T01:50:47.482Z  INFO 51661 --- [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-08T01:50:47.487Z  INFO 51661 --- [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 4 ms
2026-12-08T01:50:47.678Z  INFO 51661 --- [           main] c.u.c.controller.AtaqueControllerTest    : Started AtaqueControllerTest in 10.582 seconds (process running for 13.03)
2026-12-08T01:50:47.683Z  WARN 51661 --- [           main] o.s.core.events.SpringDocAppInitializer  : SpringDoc /v3/api-docs endpoint is enabled by default. To disable it in production, set the property 'springdoc.api-docs.enabled=false'
2026-12-08T01:50:47.684Z  WARN 51661 --- [           main] o.s.core.events.SpringDocAppInitializer  : SpringDoc /swagger-ui.html endpoint is enabled by default. To disable it in production, set the property 'springdoc.swagger-ui.enabled=false'
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
WARNING: A Java agent has been loaded dynamically (/home/codespace/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
```

`mvn -B -q test -Dtest=AtaqueControllerTest#atualizaAtaqueERecalculaHash` - exit 0

```
2026-12-08T01:51:07.361Z  WARN 52128 --- [           main] JpaBaseConfiguration$JpaWebConfiguration : spring.jpa.open-in-view is enabled by default. Therefore, database queries may be performed during view rendering. Explicitly configure spring.jpa.open-in-view to disable this warning
2026-12-08T01:51:07.650Z  INFO 52128 --- [           main] r$InitializeUserDetailsManagerConfigurer : Global AuthenticationManager configured with UserDetailsService bean with name userDetailsService
2026-12-08T01:51:07.963Z  INFO 52128 --- [           main] o.s.b.w.a.WelcomePageHandlerMapping      : Adding welcome page: class path resource [static/index.html]
2026-12-08T01:51:08.672Z  INFO 52128 --- [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-08T01:51:08.674Z  INFO 52128 --- [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-08T01:51:08.680Z  INFO 52128 --- [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 6 ms
2026-12-08T01:51:08.851Z  INFO 52128 --- [           main] c.u.c.controller.AtaqueControllerTest    : Started AtaqueControllerTest in 10.285 seconds (process running for 12.362)
2026-12-08T01:51:08.857Z  WARN 52128 --- [           main] o.s.core.events.SpringDocAppInitializer  : SpringDoc /v3/api-docs endpoint is enabled by default. To disable it in production, set the property 'springdoc.api-docs.enabled=false'
2026-12-08T01:51:08.858Z  WARN 52128 --- [           main] o.s.core.events.SpringDocAppInitializer  : SpringDoc /swagger-ui.html endpoint is enabled by default. To disable it in production, set the property 'springdoc.swagger-ui.enabled=false'
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
WARNING: A Java agent has been loaded dynamically (/home/codespace/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
```

`mvn -B -q test -Dtest=AtaqueControllerTest#excluiLogicamenteSemRemoverDoBanco` - exit 0

```
2026-12-08T01:51:28.163Z  WARN 52574 --- [           main] JpaBaseConfiguration$JpaWebConfiguration : spring.jpa.open-in-view is enabled by default. Therefore, database queries may be performed during view rendering. Explicitly configure spring.jpa.open-in-view to disable this warning
2026-12-08T01:51:28.457Z  INFO 52574 --- [           main] r$InitializeUserDetailsManagerConfigurer : Global AuthenticationManager configured with UserDetailsService bean with name userDetailsService
2026-12-08T01:51:28.803Z  INFO 52574 --- [           main] o.s.b.w.a.WelcomePageHandlerMapping      : Adding welcome page: class path resource [static/index.html]
2026-12-08T01:51:29.446Z  INFO 52574 --- [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-08T01:51:29.450Z  INFO 52574 --- [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-08T01:51:29.454Z  INFO 52574 --- [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 4 ms
2026-12-08T01:51:29.632Z  INFO 52574 --- [           main] c.u.c.controller.AtaqueControllerTest    : Started AtaqueControllerTest in 9.668 seconds (process running for 11.894)
2026-12-08T01:51:29.641Z  WARN 52574 --- [           main] o.s.core.events.SpringDocAppInitializer  : SpringDoc /v3/api-docs endpoint is enabled by default. To disable it in production, set the property 'springdoc.api-docs.enabled=false'
2026-12-08T01:51:29.644Z  WARN 52574 --- [           main] o.s.core.events.SpringDocAppInitializer  : SpringDoc /swagger-ui.html endpoint is enabled by default. To disable it in production, set the property 'springdoc.swagger-ui.enabled=false'
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
WARNING: A Java agent has been loaded dynamically (/home/codespace/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
```

`mvn -B -q test -Dtest=AtaqueControllerTest#ocultaRegistrosExcluidosEmTodosOsFluxos` - exit 0

```
2026-12-08T01:51:51.211Z  WARN 53026 --- [           main] JpaBaseConfiguration$JpaWebConfiguration : spring.jpa.open-in-view is enabled by default. Therefore, database queries may be performed during view rendering. Explicitly configure spring.jpa.open-in-view to disable this warning
2026-12-08T01:51:51.444Z  INFO 53026 --- [           main] r$InitializeUserDetailsManagerConfigurer : Global AuthenticationManager configured with UserDetailsService bean with name userDetailsService
2026-12-08T01:51:51.755Z  INFO 53026 --- [           main] o.s.b.w.a.WelcomePageHandlerMapping      : Adding welcome page: class path resource [static/index.html]
2026-12-08T01:51:52.516Z  INFO 53026 --- [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-08T01:51:52.518Z  INFO 53026 --- [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-08T01:51:52.524Z  INFO 53026 --- [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 6 ms
2026-12-08T01:51:52.680Z  INFO 53026 --- [           main] c.u.c.controller.AtaqueControllerTest    : Started AtaqueControllerTest in 10.636 seconds (process running for 13.301)
2026-12-08T01:51:52.683Z  WARN 53026 --- [           main] o.s.core.events.SpringDocAppInitializer  : SpringDoc /v3/api-docs endpoint is enabled by default. To disable it in production, set the property 'springdoc.api-docs.enabled=false'
2026-12-08T01:51:52.684Z  WARN 53026 --- [           main] o.s.core.events.SpringDocAppInitializer  : SpringDoc /swagger-ui.html endpoint is enabled by default. To disable it in production, set the property 'springdoc.swagger-ui.enabled=false'
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/codespace/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`mvn -B -q test -Dtest=AtaqueControllerTest#retorna400QuandoPayloadInvalido` - exit 0

```
2026-12-08T01:52:13.617Z  WARN 53510 --- [           main] JpaBaseConfiguration$JpaWebConfiguration : spring.jpa.open-in-view is enabled by default. Therefore, database queries may be performed during view rendering. Explicitly configure spring.jpa.open-in-view to disable this warning
2026-12-08T01:52:13.832Z  INFO 53510 --- [           main] r$InitializeUserDetailsManagerConfigurer : Global AuthenticationManager configured with UserDetailsService bean with name userDetailsService
2026-12-08T01:52:14.174Z  INFO 53510 --- [           main] o.s.b.w.a.WelcomePageHandlerMapping      : Adding welcome page: class path resource [static/index.html]
2026-12-08T01:52:14.948Z  INFO 53510 --- [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-08T01:52:14.950Z  INFO 53510 --- [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-08T01:52:14.954Z  INFO 53510 --- [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 4 ms
2026-12-08T01:52:15.146Z  INFO 53510 --- [           main] c.u.c.controller.AtaqueControllerTest    : Started AtaqueControllerTest in 10.404 seconds (process running for 12.844)
2026-12-08T01:52:15.151Z  WARN 53510 --- [           main] o.s.core.events.SpringDocAppInitializer  : SpringDoc /v3/api-docs endpoint is enabled by default. To disable it in production, set the property 'springdoc.api-docs.enabled=false'
2026-12-08T01:52:15.151Z  WARN 53510 --- [           main] o.s.core.events.SpringDocAppInitializer  : SpringDoc /swagger-ui.html endpoint is enabled by default. To disable it in production, set the property 'springdoc.swagger-ui.enabled=false'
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
2026-12-08T01:52:37.560Z  INFO 53981 --- [           main] org.hibernate.orm.core                   : HHH000489: No JTA platform available (set 'hibernate.transaction.jta.platform' to enable JTA platform integration)
2026-12-08T01:52:37.565Z  INFO 53981 --- [           main] j.LocalContainerEntityManagerFactoryBean : Initialized JPA EntityManagerFactory for persistence unit 'default'
2026-12-08T01:52:38.218Z  WARN 53981 --- [           main] JpaBaseConfiguration$JpaWebConfiguration : spring.jpa.open-in-view is enabled by default. Therefore, database queries may be performed during view rendering. Explicitly configure spring.jpa.open-in-view to disable this warning
2026-12-08T01:52:38.488Z  INFO 53981 --- [           main] r$InitializeUserDetailsManagerConfigurer : Global AuthenticationManager configured with UserDetailsService bean with name userDetailsService
2026-12-08T01:52:38.797Z  INFO 53981 --- [           main] o.s.b.w.a.WelcomePageHandlerMapping      : Adding welcome page: class path resource [static/index.html]
2026-12-08T01:52:39.487Z  INFO 53981 --- [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-08T01:52:39.489Z  INFO 53981 --- [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-08T01:52:39.495Z  INFO 53981 --- [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 6 ms
2026-12-08T01:52:39.674Z  INFO 53981 --- [           main] c.u.c.controller.AtaqueControllerTest    : Started AtaqueControllerTest in 4.143 seconds (process running for 15.304)
2026-12-08T01:52:39.676Z  WARN 53981 --- [           main] o.s.core.events.SpringDocAppInitializer  : SpringDoc /v3/api-docs endpoint is enabled by default. To disable it in production, set the property 'springdoc.api-docs.enabled=false'
2026-12-08T01:52:39.677Z  WARN 53981 --- [           main] o.s.core.events.SpringDocAppInitializer  : SpringDoc /swagger-ui.html endpoint is enabled by default. To disable it in production, set the property 'springdoc.swagger-ui.enabled=false'
```

`mvn -B -q test -Dtest=AtaqueControllerTest#retorna400ParaIntervaloDeFiltroInvalido` - exit 0

```
2026-12-08T01:52:59.348Z  WARN 54482 --- [           main] JpaBaseConfiguration$JpaWebConfiguration : spring.jpa.open-in-view is enabled by default. Therefore, database queries may be performed during view rendering. Explicitly configure spring.jpa.open-in-view to disable this warning
2026-12-08T01:52:59.549Z  INFO 54482 --- [           main] r$InitializeUserDetailsManagerConfigurer : Global AuthenticationManager configured with UserDetailsService bean with name userDetailsService
2026-12-08T01:52:59.888Z  INFO 54482 --- [           main] o.s.b.w.a.WelcomePageHandlerMapping      : Adding welcome page: class path resource [static/index.html]
2026-12-08T01:53:00.617Z  INFO 54482 --- [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-08T01:53:00.620Z  INFO 54482 --- [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-08T01:53:00.627Z  INFO 54482 --- [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 5 ms
2026-12-08T01:53:00.822Z  INFO 54482 --- [           main] c.u.c.controller.AtaqueControllerTest    : Started AtaqueControllerTest in 10.177 seconds (process running for 12.809)
2026-12-08T01:53:00.831Z  WARN 54482 --- [           main] o.s.core.events.SpringDocAppInitializer  : SpringDoc /v3/api-docs endpoint is enabled by default. To disable it in production, set the property 'springdoc.api-docs.enabled=false'
2026-12-08T01:53:00.832Z  WARN 54482 --- [           main] o.s.core.events.SpringDocAppInitializer  : SpringDoc /swagger-ui.html endpoint is enabled by default. To disable it in production, set the property 'springdoc.swagger-ui.enabled=false'
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/codespace/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
```

`mvn -B -q test -Dtest=AtaqueControllerTest#paginaComLimiteEntre1E100` - exit 0

```
2026-12-08T01:53:20.669Z  WARN 54937 --- [           main] JpaBaseConfiguration$JpaWebConfiguration : spring.jpa.open-in-view is enabled by default. Therefore, database queries may be performed during view rendering. Explicitly configure spring.jpa.open-in-view to disable this warning
2026-12-08T01:53:20.838Z  INFO 54937 --- [           main] r$InitializeUserDetailsManagerConfigurer : Global AuthenticationManager configured with UserDetailsService bean with name userDetailsService
2026-12-08T01:53:21.370Z  INFO 54937 --- [           main] o.s.b.w.a.WelcomePageHandlerMapping      : Adding welcome page: class path resource [static/index.html]
2026-12-08T01:53:22.130Z  INFO 54937 --- [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-08T01:53:22.131Z  INFO 54937 --- [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-08T01:53:22.138Z  INFO 54937 --- [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 6 ms
2026-12-08T01:53:22.311Z  INFO 54937 --- [           main] c.u.c.controller.AtaqueControllerTest    : Started AtaqueControllerTest in 10.487 seconds (process running for 13.007)
2026-12-08T01:53:22.315Z  WARN 54937 --- [           main] o.s.core.events.SpringDocAppInitializer  : SpringDoc /v3/api-docs endpoint is enabled by default. To disable it in production, set the property 'springdoc.api-docs.enabled=false'
2026-12-08T01:53:22.316Z  WARN 54937 --- [           main] o.s.core.events.SpringDocAppInitializer  : SpringDoc /swagger-ui.html endpoint is enabled by default. To disable it in production, set the property 'springdoc.swagger-ui.enabled=false'
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
WARNING: A Java agent has been loaded dynamically (/home/codespace/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
```

`mvn -B -q test -Dtest=AtaqueCiberneticoRepositoryTest#agregaEstatisticasPorTipoApenasAtivos` - exit 0

```
2026-12-08T01:53:38.528Z  INFO 55408 --- [           main] j.LocalContainerEntityManagerFactoryBean : Initialized JPA EntityManagerFactory for persistence unit 'default'
2026-12-08T01:53:38.739Z  INFO 55408 --- [           main] o.s.d.j.r.query.QueryEnhancerFactories   : Hibernate is in classpath; If applicable, HQL parser will be used.
2026-12-08T01:53:40.527Z  INFO 55408 --- [           main] c.u.c.r.AtaqueCiberneticoRepositoryTest  : Started AtaqueCiberneticoRepositoryTest in 7.093 seconds (process running for 9.452)
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/codespace/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
Hibernate: insert into ataque_cibernetico (action_taken,alerts_warnings,anomaly_scores,attack_signature,attack_type,deleted_at,destination_ip,destination_port,device_information,firewall_logs,geo_location_data,hash,ids_ips_alerts,log_source,malware_indicators,network_segment,packet_length,packet_type,payload_data,protocol,proxy_information,severity_level,source_ip,source_port,timestamp,traffic_type,user_information,id) values (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,default)
Hibernate: insert into ataque_cibernetico (action_taken,alerts_warnings,anomaly_scores,attack_signature,attack_type,deleted_at,destination_ip,destination_port,device_information,firewall_logs,geo_location_data,hash,ids_ips_alerts,log_source,malware_indicators,network_segment,packet_length,packet_type,payload_data,protocol,proxy_information,severity_level,source_ip,source_port,timestamp,traffic_type,user_information,id) values (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,default)
Hibernate: insert into ataque_cibernetico (action_taken,alerts_warnings,anomaly_scores,attack_signature,attack_type,deleted_at,destination_ip,destination_port,device_information,firewall_logs,geo_location_data,hash,ids_ips_alerts,log_source,malware_indicators,network_segment,packet_length,packet_type,payload_data,protocol,proxy_information,severity_level,source_ip,source_port,timestamp,traffic_type,user_information,id) values (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,default)
Hibernate: insert into ataque_cibernetico (action_taken,alerts_warnings,anomaly_scores,attack_signature,attack_type,deleted_at,destination_ip,destination_port,device_information,firewall_logs,geo_location_data,hash,ids_ips_alerts,log_source,malware_indicators,network_segment,packet_length,packet_type,payload_data,protocol,proxy_information,severity_level,source_ip,source_port,timestamp,traffic_type,user_information,id) values (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,default)
Hibernate: insert into ataque_cibernetico (action_taken,alerts_warnings,anomaly_scores,attack_signature,attack_type,deleted_at,destination_ip,destination_port,device_information,firewall_logs,geo_location_data,hash,ids_ips_alerts,log_source,malware_indicators,network_segment,packet_length,packet_type,payload_data,protocol,proxy_information,severity_level,source_ip,source_port,timestamp,traffic_type,user_information,id) values (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,default)
Hibernate: select ac1_0.attack_type,count(ac1_0.id),coalesce(avg(ac1_0.anomaly_scores),0.0) from ataque_cibernetico ac1_0 where ac1_0.deleted_at is null group by ac1_0.attack_type order by count(ac1_0.id) desc,ac1_0.attack_type
```

`mvn -B -q test -Dtest=SecurityConfigTest#rejeitaRequisicaoSemAutenticacaoCom401` - exit 0

```
2026-12-08T01:54:00.501Z  WARN 55795 --- [           main] JpaBaseConfiguration$JpaWebConfiguration : spring.jpa.open-in-view is enabled by default. Therefore, database queries may be performed during view rendering. Explicitly configure spring.jpa.open-in-view to disable this warning
2026-12-08T01:54:00.963Z  INFO 55795 --- [           main] r$InitializeUserDetailsManagerConfigurer : Global AuthenticationManager configured with UserDetailsService bean with name userDetailsService
2026-12-08T01:54:01.337Z  INFO 55795 --- [           main] o.s.b.w.a.WelcomePageHandlerMapping      : Adding welcome page: class path resource [static/index.html]
2026-12-08T01:54:02.097Z  INFO 55795 --- [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-08T01:54:02.098Z  INFO 55795 --- [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-08T01:54:02.102Z  INFO 55795 --- [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 3 ms
2026-12-08T01:54:02.318Z  INFO 55795 --- [           main] c.u.c.security.SecurityConfigTest        : Started SecurityConfigTest in 10.516 seconds (process running for 13.168)
2026-12-08T01:54:02.324Z  WARN 55795 --- [           main] o.s.core.events.SpringDocAppInitializer  : SpringDoc /v3/api-docs endpoint is enabled by default. To disable it in production, set the property 'springdoc.api-docs.enabled=false'
2026-12-08T01:54:02.324Z  WARN 55795 --- [           main] o.s.core.events.SpringDocAppInitializer  : SpringDoc /swagger-ui.html endpoint is enabled by default. To disable it in production, set the property 'springdoc.swagger-ui.enabled=false'
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
WARNING: A Java agent has been loaded dynamically (/home/codespace/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
```

`mvn -B -q test -Dtest=SecurityConfigTest#aplicaAutorizacaoPorPapelUserEAdmin` - exit 0

```
2026-12-08T01:54:21.942Z  WARN 56256 --- [           main] JpaBaseConfiguration$JpaWebConfiguration : spring.jpa.open-in-view is enabled by default. Therefore, database queries may be performed during view rendering. Explicitly configure spring.jpa.open-in-view to disable this warning
2026-12-08T01:54:22.156Z  INFO 56256 --- [           main] r$InitializeUserDetailsManagerConfigurer : Global AuthenticationManager configured with UserDetailsService bean with name userDetailsService
2026-12-08T01:54:22.430Z  INFO 56256 --- [           main] o.s.b.w.a.WelcomePageHandlerMapping      : Adding welcome page: class path resource [static/index.html]
2026-12-08T01:54:23.155Z  INFO 56256 --- [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-08T01:54:23.156Z  INFO 56256 --- [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-08T01:54:23.160Z  INFO 56256 --- [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 3 ms
2026-12-08T01:54:23.294Z  INFO 56256 --- [           main] c.u.c.security.SecurityConfigTest        : Started SecurityConfigTest in 9.879 seconds (process running for 12.395)
2026-12-08T01:54:23.298Z  WARN 56256 --- [           main] o.s.core.events.SpringDocAppInitializer  : SpringDoc /v3/api-docs endpoint is enabled by default. To disable it in production, set the property 'springdoc.api-docs.enabled=false'
2026-12-08T01:54:23.299Z  WARN 56256 --- [           main] o.s.core.events.SpringDocAppInitializer  : SpringDoc /swagger-ui.html endpoint is enabled by default. To disable it in production, set the property 'springdoc.swagger-ui.enabled=false'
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
2026-12-08T01:54:52.246Z  INFO 56991 --- [           main] org.hibernate.orm.core                   : HHH000489: No JTA platform available (set 'hibernate.transaction.jta.platform' to enable JTA platform integration)
Hibernate: drop table if exists ataque_cibernetico cascade 
Hibernate: create table ataque_cibernetico (anomaly_scores float(53), destination_port integer, packet_length integer, source_port integer, deleted_at timestamp(6), id bigint generated by default as identity, timestamp timestamp(6), action_taken varchar(255), alerts_warnings varchar(255), attack_signature varchar(255), attack_type varchar(255), destination_ip varchar(255), device_information TEXT, firewall_logs varchar(255), geo_location_data varchar(255), hash varchar(255) not null, ids_ips_alerts varchar(255), log_source varchar(255), malware_indicators varchar(255), network_segment varchar(255), packet_type varchar(255), payload_data TEXT, protocol varchar(255), proxy_information varchar(255), severity_level varchar(255), source_ip varchar(255), traffic_type varchar(255), user_information varchar(255), primary key (id), constraint uk_ataque_hash unique (hash))
2026-12-08T01:54:52.304Z  INFO 56991 --- [           main] j.LocalContainerEntityManagerFactoryBean : Initialized JPA EntityManagerFactory for persistence unit 'default'
2026-12-08T01:54:52.453Z  INFO 56991 --- [           main] o.s.d.j.r.query.QueryEnhancerFactories   : Hibernate is in classpath; If applicable, HQL parser will be used.
2026-12-08T01:54:53.929Z  INFO 56991 --- [           main] c.u.c.model.AtaqueCiberneticoTest        : Started AtaqueCiberneticoTest in 6.961 seconds (process running for 9.786)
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
2026-12-08T01:55:18.024Z  INFO 57373 --- [           main] org.hibernate.orm.core                   : HHH000489: No JTA platform available (set 'hibernate.transaction.jta.platform' to enable JTA platform integration)
2026-12-08T01:55:18.035Z  INFO 57373 --- [           main] j.LocalContainerEntityManagerFactoryBean : Initialized JPA EntityManagerFactory for persistence unit 'default'
2026-12-08T01:55:18.391Z  WARN 57373 --- [           main] JpaBaseConfiguration$JpaWebConfiguration : spring.jpa.open-in-view is enabled by default. Therefore, database queries may be performed during view rendering. Explicitly configure spring.jpa.open-in-view to disable this warning
2026-12-08T01:55:18.466Z  INFO 57373 --- [           main] r$InitializeUserDetailsManagerConfigurer : Global AuthenticationManager configured with UserDetailsService bean with name userDetailsService
2026-12-08T01:55:18.585Z  INFO 57373 --- [           main] o.s.b.w.a.WelcomePageHandlerMapping      : Adding welcome page: class path resource [static/index.html]
2026-12-08T01:55:18.756Z  INFO 57373 --- [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-08T01:55:18.756Z  INFO 57373 --- [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-08T01:55:18.759Z  INFO 57373 --- [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 2 ms
2026-12-08T01:55:18.803Z  INFO 57373 --- [           main] c.u.c.c.RelatorioControllerTest          : Started RelatorioControllerTest in 1.645 seconds (process running for 16.831)
2026-12-08T01:55:18.808Z  WARN 57373 --- [           main] o.s.core.events.SpringDocAppInitializer  : SpringDoc /v3/api-docs endpoint is enabled by default. To disable it in production, set the property 'springdoc.api-docs.enabled=false'
2026-12-08T01:55:18.808Z  WARN 57373 --- [           main] o.s.core.events.SpringDocAppInitializer  : SpringDoc /swagger-ui.html endpoint is enabled by default. To disable it in production, set the property 'springdoc.swagger-ui.enabled=false'
2026-12-08T01:55:19.027Z  WARN 57373 --- [           main] c.u.c.exception.GlobalExceptionHandler   : Consulta bloqueada antes da execução do Projeto 1 em /api/relatorios
```

`mvn -B -q test -Dtest=RelatorioControllerTest#geraEConsultaRelatorioAssincrono` - exit 0

```
2026-12-08T01:55:37.689Z  WARN 57900 --- [           main] JpaBaseConfiguration$JpaWebConfiguration : spring.jpa.open-in-view is enabled by default. Therefore, database queries may be performed during view rendering. Explicitly configure spring.jpa.open-in-view to disable this warning
2026-12-08T01:55:37.873Z  INFO 57900 --- [           main] r$InitializeUserDetailsManagerConfigurer : Global AuthenticationManager configured with UserDetailsService bean with name userDetailsService
2026-12-08T01:55:38.384Z  INFO 57900 --- [           main] o.s.b.w.a.WelcomePageHandlerMapping      : Adding welcome page: class path resource [static/index.html]
2026-12-08T01:55:39.026Z  INFO 57900 --- [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-08T01:55:39.027Z  INFO 57900 --- [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-08T01:55:39.031Z  INFO 57900 --- [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 3 ms
2026-12-08T01:55:39.247Z  INFO 57900 --- [           main] c.u.c.c.RelatorioControllerTest          : Started RelatorioControllerTest in 10.506 seconds (process running for 12.698)
2026-12-08T01:55:39.254Z  WARN 57900 --- [           main] o.s.core.events.SpringDocAppInitializer  : SpringDoc /v3/api-docs endpoint is enabled by default. To disable it in production, set the property 'springdoc.api-docs.enabled=false'
2026-12-08T01:55:39.255Z  WARN 57900 --- [           main] o.s.core.events.SpringDocAppInitializer  : SpringDoc /swagger-ui.html endpoint is enabled by default. To disable it in production, set the property 'springdoc.swagger-ui.enabled=false'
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
2026-12-08T01:56:40.609Z  INFO 59058 --- [           main] o.s.b.t.m.w.SpringBootMockServletContext : Initializing Spring TestDispatcherServlet ''
2026-12-08T01:56:40.611Z  INFO 59058 --- [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-08T01:56:40.616Z  INFO 59058 --- [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 3 ms
2026-12-08T01:56:40.754Z  INFO 59058 --- [           main] c.u.c.web.WebPageTest                    : Started WebPageTest in 17.486 seconds (process running for 21.005)
2026-12-08T01:56:40.760Z  WARN 59058 --- [           main] o.s.core.events.SpringDocAppInitializer  : SpringDoc /v3/api-docs endpoint is enabled by default. To disable it in production, set the property 'springdoc.api-docs.enabled=false'
2026-12-08T01:56:40.761Z  WARN 59058 --- [           main] o.s.core.events.SpringDocAppInitializer  : SpringDoc /swagger-ui.html endpoint is enabled by default. To disable it in production, set the property 'springdoc.swagger-ui.enabled=false'
Mockito is currently self-attaching to enable the inline-mock-maker. This will no longer work in future releases of the JDK. Please add Mockito as an agent to your build as described in Mockito's documentation: https://javadoc.io/doc/org.mockito/mockito-core/latest/org.mockito/org/mockito/Mockito.html#0.3
OpenJDK 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
WARNING: A Java agent has been loaded dynamically (/home/codespace/.m2/repository/net/bytebuddy/byte-buddy-agent/1.18.17/byte-buddy-agent-1.18.17.jar)
WARNING: If a serviceability tool is in use, please run with -XX:+EnableDynamicAgentLoading to hide this warning
WARNING: If a serviceability tool is not in use, please run with -Djdk.instrument.traceUsage for more information
WARNING: Dynamic loading of agents will be disallowed by default in a future release
2026-12-08T01:56:41.778Z  INFO 59058 --- [           main] t.c.s.AnnotationConfigContextLoaderUtils : Could not detect default configuration classes for test class [com.ulix11.cyberinsight_explorer.config.OpenApiConfigTest]: OpenApiConfigTest does not declare any static, non-private, non-final, nested classes annotated with @Configuration.
2026-12-08T01:56:41.794Z  INFO 59058 --- [           main] .b.t.c.SpringBootTestContextBootstrapper : Found @SpringBootConfiguration com.ulix11.cyberinsight_explorer.CyberinsightExplorerApplication for test class com.ulix11.cyberinsight_explorer.config.OpenApiConfigTest
2026-12-08T01:56:42.845Z  INFO 59058 --- [           main] o.springdoc.api.AbstractOpenApiResource  : Init duration for springdoc-openapi is: 997 ms
```

`mvn -B -q clean package && grep -q "cyberinsight-data-engine" README.md && grep -q "mvn test" README.md` - exit 0

```
	at org.apache.maven.surefire.booter.ForkedBooter.run(ForkedBooter.java:547) ~[surefire-booter-3.6.1.jar:3.6.1]
	at org.apache.maven.surefire.booter.ForkedBooter.main(ForkedBooter.java:535) ~[surefire-booter-3.6.1.jar:3.6.1]

2026-12-08T01:57:24.717Z  INFO 59822 --- [           main] o.s.mock.web.MockServletContext          : Initializing Spring TestDispatcherServlet ''
2026-12-08T01:57:24.718Z  INFO 59822 --- [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-08T01:57:24.724Z  INFO 59822 --- [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 0 ms
2026-12-08T01:57:24.728Z  WARN 59822 --- [           main] c.u.c.exception.GlobalExceptionHandler   : Consulta bloqueada antes da execução do Projeto 1 em /probe/primeira-etapa
2026-12-08T01:57:24.745Z  INFO 59822 --- [           main] o.s.mock.web.MockServletContext          : Initializing Spring TestDispatcherServlet ''
2026-12-08T01:57:24.746Z  INFO 59822 --- [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-08T01:57:24.746Z  INFO 59822 --- [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 0 ms
2026-12-08T01:57:24.771Z  INFO 59822 --- [           main] o.s.mock.web.MockServletContext          : Initializing Spring TestDispatcherServlet ''
2026-12-08T01:57:24.771Z  INFO 59822 --- [           main] o.s.t.web.servlet.TestDispatcherServlet  : Initializing Servlet ''
2026-12-08T01:57:24.771Z  INFO 59822 --- [           main] o.s.t.web.servlet.TestDispatcherServlet  : Completed initialization in 0 ms
2026-12-08T01:57:24.780Z  INFO 59822 --- [           main] t.c.s.AnnotationConfigContextLoaderUtils : Could not detect default configuration classes for test class [com.ulix11.cyberinsight_explorer.CyberinsightExplorerApplicationTests]: CyberinsightExplorerApplicationTests does not declare any static, non-private, non-final, nested classes annotated with @Configuration.
2026-12-08T01:57:24.785Z  INFO 59822 --- [           main] .b.t.c.SpringBootTestContextBootstrapper : Found @SpringBootConfiguration com.ulix11.cyberinsight_explorer.CyberinsightExplorerApplication for test class com.ulix11.cyberinsight_explorer.CyberinsightExplorerApplicationTests
```
