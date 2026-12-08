# Proposal

## Why

O projeto base veio em Spring Boot 2.5.4 com Java 11, devolvia entidades JPA diretamente no JSON, não validava entradas, misturava repositórios dentro de `model/`, usava injeção por campo com `@Autowired` e respondia erros genéricos `500` sem paginação. Esta mudança moderniza a stack e estabelece um contrato REST previsível para servir de base estável às próximas fases.

## What Changes

- **BREAKING** Subir para Spring Boot `4.1.3`, Java `21`, `jakarta.*`, Spring Cloud `2025.1.5` e `springdoc-openapi-starter-webmvc-ui` `3.2.1`.
- **BREAKING** `POST /clientes` passa a responder `201` com `Location`, `DELETE /clientes/{id}` passa a responder `204`, e `GET /clientes` passa a retornar o envelope paginado `PagedResponse` (`page`, `size`, `sort`).
- Separar `repository/`, `dto/`, `mapper/` e `exception/`, substituindo a exposição das entidades JPA por `ClienteRequest`, `ClienteResponse`, `EnderecoResponse` e `ClienteMapper`.
- Validar a entrada (`nome` de 2 a 100 caracteres e `cep` de 8 dígitos normalizado) antes de acessar o banco ou o ViaCEP.
- Padronizar erros em `application/problem+json` (RFC 9457) via `ApiExceptionHandler` e `ProblemDetail` (`400`, `404`, `502`, `500`).
- Trocar injeção por campo (`@Autowired`) por injeção por construtor com campos `final`.

## Capabilities

### New Capabilities

- `validacao-entrada`: regras de normalização e validação do `ClienteRequest` antes de qualquer persistência ou chamada externa.
- `tratamento-erros`: contrato único de erro da API em `application/problem+json` (`ProblemDetail`).

### Modified Capabilities

- `cadastro-cliente`: separação por DTOs sem entidade na resposta, paginação com `PagedResponse` e códigos HTTP semânticos (`201`, `204`, `404`).
- `consulta-cep`: normalização do CEP para 8 dígitos na persistência/consulta e tradução de CEP ausente (`404`) ou falha do provedor (`502`).

## Impact

- `pom.xml`: atualização para Spring Boot `4.1.3`, Java `21`, `spring-boot-starter-webmvc`, `spring-boot-starter-validation`, `spring-boot-starter-webmvc-test` e `springdoc` `3.2.1`.
- Pacotes `model`, `repository`, `dto`, `mapper`, `exception`, `service`, `service.impl` e `controller`.
- Suíte de testes unitários, `@WebMvcTest` e integração H2 (`18` testes).
- **Fora de escopo:** PostgreSQL/Flyway, múltiplos provedores de CEP com cache/resiliência, autenticação/autorização JWT e pipeline Docker/CI (ficam nas fases seguintes).
