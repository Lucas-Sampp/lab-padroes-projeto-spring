# Tasks

## 1. Ambiente Docker e variáveis

- [x] 1.1 Criar `docker-compose.yml` com PostgreSQL 16, volume nomeado e healthcheck
- [x] 1.2 Criar `.env.example` e garantir `.env` no `.gitignore`
- [x] 1.3 Verificação: `docker compose down && docker compose up -d` com contêiner `healthy` e persistência no volume confirmada

## 2. Dependências, migrações e perfis

- [x] 2.1 Atualizar `pom.xml` com `spring-boot-starter-flyway`, `flyway-database-postgresql`, `postgresql`, `spring-boot-starter-data-jpa-test` e `h2` em `scope=test`
- [x] 2.2 Criar `V1__criar_tabela_endereco.sql` e `V2__criar_tabela_cliente.sql` em `src/main/resources/db/migration/`
- [x] 2.3 Configurar `application.yml`, `application-local.yml` (`ddl-auto: validate` + env vars) e `src/test/resources/application-test.yml` (H2 + Flyway + `ddl-auto: validate`)
- [x] 2.4 Verificação: aplicação subida 2x contra PostgreSQL 16 (`flyway_schema_history` com v1/v2 e segunda subida sem reaplicação)

## 3. Entidades e testes de fatia

- [x] 3.1 Atualizar `Cliente` e `Endereco` com `GenerationType.IDENTITY`, `@Column(length, nullable)` e `@JoinColumn(name = "endereco_cep", nullable = false)`
- [x] 3.2 Adicionar `@ActiveProfiles("test")` nos testes de contexto/serviço e criar `ClienteRepositoryTest` (`@DataJpaTest`) cobrindo gravação/busca por CEP e restrições de schema
- [x] 3.3 Verificação: `mvn clean test` verde sem contêiner de pé (`21` testes) e `openspec validate --all --strict` limpo
