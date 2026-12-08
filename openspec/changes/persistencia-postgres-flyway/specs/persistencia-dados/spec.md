# Spec Delta

## Purpose

Define persistência durável em PostgreSQL 16, schema versionado por Flyway, separação entre perfis `local` e `test`, e restrições de integridade no banco espelhando a validação da API.

## ADDED Requirements

### Requirement: Banco PostgreSQL em contêiner com volume persistente

O ambiente local SHALL disponibilizar PostgreSQL 16 em `docker-compose.yml` com volume nomeado, healthcheck e documentação de variáveis em `.env.example` sem credenciais de produção.

#### Scenario: Reinício do contêiner preserva dados

- **WHEN** o contêiner passa por `docker compose down` e `docker compose up -d`
- **THEN** o serviço SHALL atingir estado saudável e os registros gravados no volume SHALL permanecer acessíveis

### Requirement: Migrações versionadas e validação estrita de schema

O sistema SHALL aplicar `V1__criar_tabela_endereco.sql` e `V2__criar_tabela_cliente.sql` via Flyway e SHALL iniciar com `ddl-auto: validate` sem alterar o schema fora das migrações.

#### Scenario: Subida repetida com schema já migrado

- **WHEN** a aplicação sobe uma segunda vez contra o mesmo banco já migrado
- **THEN** nenhuma migração SHALL ser reaplicada e a validação do Hibernate SHALL concluir sem erro

### Requirement: Perfis separados para execução local e testes

O perfil `local` SHALL conectar ao PostgreSQL usando variáveis de ambiente, e o perfil `test` SHALL executar contra H2 em memória com Flyway ativo e `h2` restrito ao escopo de teste.

#### Scenario: Execução da suíte sem contêiner Postgres

- **WHEN** a suíte de testes roda com o perfil `test` sem nenhum contêiner PostgreSQL em execução
- **THEN** todos os testes SHALL passar usando H2 em memória

### Requirement: Integridade referencial e restrições espelhadas no schema

As entidades JPA e as tabelas SHALL exigir `nome` não nulo (máximo 100), `cep` não nulo (8 caracteres) e vínculo obrigatório `@JoinColumn(name = "endereco_cep", nullable = false)` com chave estrangeira e índice.

#### Scenario: Gravação e consulta de cliente por CEP na fatia JPA

- **WHEN** um `Endereco` e um `Cliente` vinculados são persistidos na fatia `@DataJpaTest`
- **THEN** a busca por CEP SHALL retornar o endereço e a persistência de cliente sem endereço ou sem nome SHALL falhar por violação de integridade
