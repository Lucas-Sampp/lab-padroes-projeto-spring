# Proposal

## Why

A aplicação ainda sobe apenas com H2 em memória sem schema versionado: cada reinício apaga os dados e as restrições de integridade existem apenas nos DTOs, não no banco. Precisamos de persistência durável em PostgreSQL 16 com migrações Flyway e perfis separados para execução local e testes.

## What Changes

- Adicionar `docker-compose.yml` com PostgreSQL 16, volume nomeado e healthcheck, acompanhado de `.env.example`.
- Adicionar `spring-boot-starter-flyway`, `flyway-database-postgresql`, driver PostgreSQL e `spring-boot-starter-data-jpa-test` no `pom.xml`, restringindo `h2` ao escopo `test`.
- Criar migrações SQL `V1__criar_tabela_endereco.sql` (PK `cep`) e `V2__criar_tabela_cliente.sql` (PK identity, FK para `endereco`, índices).
- Configurar perfis `local` (PostgreSQL por variáveis de ambiente + `ddl-auto: validate`) e `test` (H2 em memória com modo PostgreSQL + Flyway + `ddl-auto: validate`).
- Espelhar as regras de obrigatoriedade e tamanho nas entidades `Cliente` e `Endereco` (`@JoinColumn(nullable = false)`, `length`, `GenerationType.IDENTITY`).

## Capabilities

### New Capabilities

- `persistencia-dados`: banco PostgreSQL 16 em contêiner, schema versionado por Flyway, perfis `local`/`test` e restrições de integridade no schema.

### Modified Capabilities

Nenhuma: o contrato HTTP da API não muda nesta fase.

## Impact

- `docker-compose.yml`, `.env.example` e `.gitignore`.
- `pom.xml`, `src/main/resources/application.yml`, `application-local.yml`, `db/migration/V1__*.sql`, `V2__*.sql` e `src/test/resources/application-test.yml`.
- Entidades `Cliente` e `Endereco`, testes de integração e novo teste `@DataJpaTest`.
- **Fora de escopo:** múltiplos provedores de CEP com cache/resiliência, JWT/roles e pipeline Docker/CI.
