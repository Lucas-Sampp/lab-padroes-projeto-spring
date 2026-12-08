# Spec Delta

## Purpose

Garante qualidade verificável no build, integração com banco real em contêiner, empacotamento seguro, pipeline contínuo e documentação reproduzível.

## ADDED Requirements

### Requirement: Teste de integração com banco PostgreSQL em contêiner e HTTP simulado

`./mvnw verify` SHALL executar teste de integração com PostgreSQL 16 via Testcontainers e provedor CEP HTTP simulado localmente, cobrindo login, criação, consulta, atualização e remoção sem acesso à rede real.

#### Scenario: Fluxo completo sem rede externa

- **WHEN** `./mvnw verify` executa `FluxoCompletoPostgresIT`
- **THEN** o login e todo o CRUD SHALL passar contra PostgreSQL 16 e servidor HTTP local simulado

### Requirement: Cobertura mínima exigida no build

O build Maven SHALL medir cobertura com JaCoCo e SHALL falhar durante `verify` caso a cobertura por pacote fique abaixo do mínimo configurado.

#### Scenario: Cobertura verificada no verify

- **WHEN** `./mvnw verify` conclui os testes
- **THEN** o relatório JaCoCo SHALL ser gerado e `jacoco:check` SHALL validar os limites por pacote

### Requirement: Pipeline CI e empacotamento Docker não-root

O repositório SHALL fornecer workflow em `.github/workflows/` rodando `./mvnw verify` e publicando o relatório de cobertura, além de `Dockerfile` multi-stage com usuário não-root e `docker-compose.yml` orquestrando banco e aplicação.

#### Scenario: Subida completa via Docker Compose

- **WHEN** `docker compose up -d --build` é executado
- **THEN** o banco e a aplicação SHALL subir como serviços saudáveis e a aplicação SHALL rodar com usuário sem privilégio de root
