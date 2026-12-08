# API Cadastro de Clientes — Padrões de Projeto com Spring Boot

API REST evoluída a partir do laboratório **"Explorando Padrões de Projetos na Prática com Java"** da Digital Innovation One, com **Spring Boot 4.1.3**, **Java 21**, **PostgreSQL 16 + Flyway**, **cadeia resiliente de provedores de CEP**, **segurança JWT por papéis**, **observabilidade** e **Docker**.

## Arquitetura e Padrões

O mapa completo de padrões (**Singleton**, **Strategy**, **Repository**, **Facade**, **Adapter**, **Factory**, **Chain of Responsibility**, **Decorator** e **DTO/Mapper**) está documentado em [docs/PADROES.md](docs/PADROES.md).

## Requisitos

- **Java 21** (ou Docker + Docker Compose)
- **Docker** e **Docker Compose** (para subir PostgreSQL 16, aplicação empacotada e testes Testcontainers)

## Subida rápida (Docker Compose: banco + aplicação)

```bash
cp .env.example .env
# Se as portas 5432 ou 8080 estiverem ocupadas no host, ajuste DB_PORT / SERVER_PORT no .env
docker compose up -d --build
```

Verifique a saúde da aplicação (endpoint público):

```bash
curl http://localhost:8080/actuator/health
```

Swagger UI (com botão **Authorize** para JWT): `http://localhost:8080/swagger-ui/index.html`

## Execução local via Maven

```bash
# Subir apenas o PostgreSQL 16
docker compose up -d --wait postgres

# Rodar a aplicação no perfil local
chmod +x mvnw
./mvnw spring-boot:run
```

## Testes e Cobertura (`./mvnw verify`)

- `./mvnw clean test` — executa testes unitários e de fatia em H2 (sem precisar do contêiner Postgres).
- `./mvnw verify` — executa também os testes de integração com **Testcontainers (PostgreSQL 16 + HTTP simulado)**, gera o relatório **JaCoCo** em `target/site/jacoco/index.html` e valida a cobertura mínima de **80% de linhas** nos pacotes `controller`, `service/impl`, `cep` e `seguranca`.

## Autenticação e Endpoints

No perfil `local`, usuários de demonstração são criados automaticamente a partir das variáveis `DEMO_ADMIN_*` e `DEMO_USER_*` (nunca ativos em `prod`). Em perfis publicados (`prod`), a subida falha se `JWT_SECRET` estiver ausente ou igual à chave de desenvolvimento.

1. **Obter token JWT:**

```bash
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"nome":"admin","senha":"admin123"}'
```

2. **Chamar endpoint protegido:**

```bash
curl -X POST http://localhost:8080/clientes \
  -H "Authorization: Bearer SEU_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"nome":"Lucas","cep":"01001-000"}'
```

| Método | Rota | Permissão | Resposta de sucesso |
| --- | --- | --- | --- |
| `POST` | `/auth/login` | Pública | `200` (`accessToken`, `expiresIn`) |
| `GET` | `/clientes?page=0&size=10&sort=nome,asc` | `USER` ou `ADMIN` | `200` (`PagedResponse`) |
| `GET` | `/clientes/{id}` | `USER` ou `ADMIN` | `200` (`ClienteResponse`) |
| `POST` | `/clientes` | `ADMIN` | `201` + `Location` |
| `PUT` | `/clientes/{id}` | `ADMIN` | `200` (`ClienteResponse`) |
| `DELETE` | `/clientes/{id}` | `ADMIN` | `204` (sem corpo) |
| `GET` | `/actuator/health` | Pública | `200` (`UP`) |
| `GET` | `/actuator/metrics/**` | `ADMIN` | `200` (`cep.provedor.chamadas`, `cep.cache.atendimentos`) |

Erros seguem o formato **RFC 9457 (`application/problem+json`)** (`400`, `401`, `403`, `404`, `502`, `500`). Exemplos completos prontos para executar estão versionados em [docs/api.http](docs/api.http).

## Publicação em host de contêiner

O `Dockerfile` multi-stage roda com usuário sem privilégio (`app`) e `-XX:MaxRAMPercentage=75.0`. Para publicar em qualquer host compatível com Docker (Render, Railway, Fly.io, etc.), forneça:

- `SPRING_PROFILES_ACTIVE=prod`
- `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD`
- `JWT_SECRET` (chave forte exclusiva de produção com no mínimo 32 bytes)

## Atribuição

Projeto derivado do laboratório *"Explorando Padrões de Projetos na Prática com Java"* da Digital Innovation One (`digitalinnovationone/lab-padroes-projeto-spring`).
