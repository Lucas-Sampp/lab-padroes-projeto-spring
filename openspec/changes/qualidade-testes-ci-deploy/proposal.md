# Proposal

## Why

O projeto já possui padrões de projeto, PostgreSQL/Flyway e segurança JWT, mas ainda falta comprovar o caminho completo contra PostgreSQL real em teste automatizado, impor cobertura mínima no build, empacotar em imagem Docker segura, expor saúde/métricas/logs correlacionados, configurar CI e entregar documentação completa de uso.

## What Changes

- Adicionar testes de integração com Testcontainers (PostgreSQL 16) + servidor HTTP simulado local cobrindo login até CRUD completo (`FluxoCompletoPostgresIT`), sem acesso à rede externa.
- Configurar JaCoCo no `pom.xml` com verificação de cobertura mínima por pacote em `./mvnw verify` (quebrando o build abaixo do limite).
- Criar pipeline GitHub Actions (`.github/workflows/ci.yml`) com cache Maven, `./mvnw verify` e publicação do relatório JaCoCo como artefato.
- Criar `Dockerfile` multi-stage (usuário não-root e `MaxRAMPercentage`) e atualizar `docker-compose.yml` subindo `postgres` e `app` com healthchecks.
- Adicionar `spring-boot-starter-actuator`, `CorrelacaoFiltro` (`X-Correlation-Id` / MDC), log estruturado ECS e métricas Micrometer da resolução de CEP (`cep.provedor.chamadas` e `cep.cache.atendimentos`).
- Atualizar `README.md`, fechar `modernizacao-stack-e-api` e versionar coleção HTTP em `docs/api.http`.

## Capabilities

### New Capabilities

- `qualidade-e-entrega`: integração Testcontainers, cobertura mínima JaCoCo no build, pipeline CI, imagem Docker não-root e documentação/coleção HTTP.
- `observabilidade`: `/actuator/health` público, métricas restritas a `ADMIN`, log estruturado com `correlationId` e contadores de CEP.

### Modified Capabilities

Nenhuma: o contrato funcional da API permanece intacto.

## Impact

- `pom.xml`, `src/main/java/.../observabilidade/`, `CadeiaProvedoresCep`, `ProvedorCepComCache`, `SecurityConfig`, `application*.yml`.
- `Dockerfile`, `.dockerignore`, `docker-compose.yml`, `.github/workflows/ci.yml`, `docs/api.http`, `README.md`.
- Novos testes `FluxoCompletoPostgresIT`, `ObservabilidadeIntegrationTest` e testes unitários de métricas/correlação.
- **Fora de escopo neste ambiente:** publicação efetiva em conta de nuvem externa (requer credencial do mantenedor).
