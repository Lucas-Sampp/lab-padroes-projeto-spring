# Design

## Context

- Base original: Spring Boot 2.5.4, Java 11, `javax.persistence`, H2 em memória, `CrudRepository` e OpenFeign para ViaCEP, com repositórios dentro de `model/` e `@Autowired` em atributos.
- Os padrões do laboratório original — **Singleton** (`@Service`, `@Component`), **Strategy** (`ClienteService`) e **Facade** (`ClienteRestController`) — precisam permanecer identificáveis no código.

## Goals / Non-Goals

**Goals:**

- Stack suportada e compilando com `jakarta.*` em Java 21.
- Contrato REST estável usando apenas DTOs na borda externa (`dto/` + `mapper/`).
- Paginação previsível e proteção contra parâmetros inválidos (`page=-1`, `size=0`, `size > 100`).
- Contrato único de erros em `application/problem+json` sem vazar detalhes internos.

**Non-Goals:**

- Persistência em PostgreSQL e migrações Flyway (fase seguinte).
- Estratégias múltiplas de CEP, cache e circuit breaker (fase seguinte).
- Segurança JWT/roles e containerização (fases seguintes).

## Decisions

**D1 — Spring Boot 4.1.3 com Java 21 e starters modularizados.**
Adota `spring-boot-starter-webmvc` e `spring-boot-starter-webmvc-test` (`@WebMvcTest` + `@MockitoBean`), `springdoc-openapi-starter-webmvc-ui` `3.2.1` e `Spring Cloud 2025.1.5`. Java 21 foi escolhido por estar instalado e suportado diretamente pela linha 4.1. *Alternativa descartada:* manter Spring Boot 2.5.4 (sem `ProblemDetail` nativo e fora de suporte) ou tentar Java 25 sem JDK 25 instalado localmente.

**D2 — DTOs em `record` com `ClienteMapper` manual (`@Component`).**
`ClienteRequest`, `ClienteResponse`, `EnderecoResponse` e `PagedResponse<T>` são `record`s imutáveis; `ClienteMapper` faz o mapeamento explícito e omite campos internos do ViaCEP (`ibge`, `gia`, `ddd`, `siafi`). *Alternativa descartada:* MapStruct (complexidade desnecessária para 3 DTOs).

**D3 — Normalização seletiva do CEP no construtor compacto do `ClienteRequest`.**
`nome` usa `strip()` e `cep` usa `strip().replace("-", "")`. Optou-se por remover apenas hífen e espaços das bordas em vez de `replaceAll("\\D", "")` para que CEPs com letras (ex.: `"01001-00a"`) continuem falhando no `@Pattern(regexp = "\\d{8}")` com `400`. *Alternativa descartada:* apagar todo não-dígito (`\\D`), que mascarava entradas inválidas.

**D4 — `PagedResponse<T>` no lugar de `Page<T>` direto e validação explícita no controller.**
`PagedResponse` expõe somente `content`, `page`, `size`, `totalElements` e `totalPages`, evitando serialização instável do `PageImpl`. No controller, `page` e `size` são lidos e validados explicitamente (`page >= 0` e `1 <= size <= 100`), pois o `PageableHandlerMethodArgumentResolver` do Spring Data converte `page=-1` em `0` silenciosamente por padrão. *Alternativa descartada:* expor `Page<ClienteResponse>` diretamente.

**D5 — Exceções de domínio em `exception/` + `ApiExceptionHandler` com `ProblemDetail` (RFC 9457).**
`ClienteServiceImpl` encapsula `FeignException` em `ProvedorCepException` (`502`) e lança `ResourceNotFoundException` / `CepNaoEncontradoException` (`404`). `ApiExceptionHandler` centraliza `400`, `404`, `502` e `500` em `application/problem+json`. *Alternativa descartada:* retornar `ResponseStatusException` espalhada nos serviços ou criar classe de erro customizada fora do padrão RFC 9457.

**D6 — Injeção por construtor com campos `final`.**
Aplicada em `ClienteRestController` e `ClienteServiceImpl`, eliminando `@Autowired` em atributos e facilitando testes unitários sem reflexão. *Alternativa descartada:* manter `@Autowired` em campos.
