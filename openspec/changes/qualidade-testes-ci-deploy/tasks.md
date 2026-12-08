# Tasks

## 1. Observabilidade

- [x] 1.1 Adicionar `spring-boot-starter-actuator` no `pom.xml`, expor `health` e `metrics` com `show-details: when_authorized` e liberar apenas `/actuator/health/**` sem auth no `SecurityConfig`
- [x] 1.2 Ativar `logging.structured.format.console: ecs` no `application.yml` e criar `CorrelacaoFiltro` (`X-Correlation-Id` + `MDC`)
- [x] 1.3 Criar `CepMetricas` e instrumentar `CadeiaProvedoresCep` e `ProvedorCepComCache`
- [x] 1.4 Verificação: `ObservabilidadeIntegrationTest` cobrindo `/actuator/health`, proteção de `/actuator/metrics`, `X-Correlation-Id` e métricas de CEP

## 2. Testcontainers e cobertura JaCoCo

- [x] 2.1 Adicionar `spring-boot-testcontainers`, `testcontainers-postgresql`, `testcontainers-junit-jupiter`, `maven-failsafe-plugin` e `jacoco-maven-plugin` com limites mínimos por pacote
- [x] 2.2 Criar `FluxoCompletoPostgresIT` (Testcontainers PostgreSQL 16 + `HttpServer` local sem rede) cobrindo login → CRUD
- [x] 2.3 Verificação: `mvn clean verify` verde com cobertura acima de 80% nos pacotes configurados

## 3. CI, Docker e documentação

- [x] 3.1 Criar `.github/workflows/ci.yml` com cache Maven, `./mvnw verify` e upload do relatório JaCoCo
- [x] 3.2 Criar `Dockerfile` multi-stage (não-root + `MaxRAMPercentage`), `.dockerignore` e atualizar `docker-compose.yml` com `app` + `postgres`
- [x] 3.3 Atualizar `README.md` e criar coleção HTTP `docs/api.http`
- [x] 3.4 Verificação: `docker compose up -d --build --wait` saudável com `uid=100(app)` e `/actuator/health` respondendo `200`, e `openspec validate --all --strict` limpo
