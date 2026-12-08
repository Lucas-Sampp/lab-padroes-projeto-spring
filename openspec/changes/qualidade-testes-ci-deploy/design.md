# Design

## Context

- As fases anteriores já estabeleceram PostgreSQL 16 + Flyway (`V1`–`V3`), padrões GoF no módulo `cep/` e autenticação JWT HS256 com papéis `USER`/`ADMIN`.
- Precisamos fechar a entrega com verificação automática completa (`./mvnw verify`), observabilidade nativa e containerização pronta para qualquer host.

## Goals / Non-Goals

**Goals:**

- Teste de integração real contra PostgreSQL 16 em Testcontainers e HTTP simulado sem rede.
- Cobertura mínima por pacote verificada pelo JaCoCo durante `./mvnw verify`.
- Imagem Docker enxuta rodando sem privilégio de root e `docker-compose.yml` subindo banco e app.
- Logs estruturados correlacionados, `/actuator/health` público e métricas de CEP protegidas.

**Non-Goals:**

- Deploy automático acoplado a provedor de nuvem específico ou segredos de conta externa.

## Decisions

**D1 — Testcontainers (`*IT.java` via Maven Failsafe) + `HttpServer` local embutido.**
`./mvnw test` permanece rápido em H2 sem Docker; `./mvnw verify` executa `FluxoCompletoPostgresIT` contra `postgres:16-alpine` real com `HttpServer` simulando o provedor de CEP sem dependência de rede ou bibliotecas extras de mock HTTP.

**D2 — JaCoCo unificado (`jacoco.exec`) verificado por pacote no `verify`.**
Tanto Surefire quanto Failsafe gravam em `target/jacoco.exec`, e `jacoco:check` valida cobertura mínima de linhas nos pacotes `controller`, `service/impl`, `cep` e `seguranca`.

**D3 — Observabilidade nativa (Actuator + Micrometer + `logging.structured.format.console: ecs`).**
`CorrelacaoFiltro` garante `X-Correlation-Id` em `MDC` e cabeçalho de resposta. `/actuator/health` fica `permitAll()`, enquanto `/actuator/**` exige `ROLE_ADMIN`.

**D4 — `Dockerfile` em dois estágios com usuário sem privilégio e `MaxRAMPercentage=75.0`.**
Estágio 1 usa `eclipse-temurin:21-jdk-alpine` para gerar o JAR; estágio 2 usa `eclipse-temurin:21-jre-alpine` com usuário `app`, sem Maven ou código-fonte na imagem final.
