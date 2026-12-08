# Tasks

## 1. Reorganização de pacotes e stack

- [x] 1.1 Mover `ClienteRepository` e `EnderecoRepository` para `one.digitalinnovation.gof.repository` e atualizar `pom.xml` para Spring Boot `4.1.3`, Java `21`, Spring Cloud `2025.1.5` e `springdoc` `3.2.1`
- [x] 1.2 Migrar `javax.persistence.*` e `javax.validation.*` para `jakarta.*` em entidades, DTOs, controller e testes
- [x] 1.3 Verificação: `mvn -f pom.xml clean test` compilando e passando com Java 21

## 2. DTOs, mapeamento e injeção por construtor

- [x] 2.1 Criar `ClienteRequest` (`dto/`), `ClienteResponse`, `EnderecoResponse` e `PagedResponse<T>` como `record`
- [x] 2.2 Criar `ClienteMapper` (`mapper/`) com conversão explícita sem expor `ibge`, `gia`, `ddd` e `siafi`
- [x] 2.3 Trocar `@Autowired` de campo por construtor com `final` em `ClienteRestController` e `ClienteServiceImpl`
- [x] 2.4 Verificação: `ClienteMapperTest`, `ClienteRestControllerTest` (ausência de campos da entidade) e busca de zero `@Autowired` em `src/main`

## 3. Validação de entrada e contrato de erro

- [x] 3.1 Normalizar `nome` e `cep` em `ClienteRequest` preservando não-dígitos inválidos para falhar no `@Pattern(regexp = "\\d{8}")`
- [x] 3.2 Criar `ResourceNotFoundException`, `CepNaoEncontradoException`, `ProvedorCepException` e `InvalidPaginationException` em `exception/`
- [x] 3.3 Criar `ApiExceptionHandler` (`@RestControllerAdvice`) respondendo `ProblemDetail` (`application/problem+json`) para `400`, `404`, `502` e `500` sem vazar detalhes internos
- [x] 3.4 Verificação: `ClienteRequestTest` e cenários `400`/`404`/`502`/`500` em `ClienteRestControllerTest`

## 4. Paginação e códigos de resposta REST

- [x] 4.1 Trocar `CrudRepository` por `JpaRepository` em `ClienteRepository` e `EnderecoRepository`
- [x] 4.2 Implementar `buscarTodos(Pageable)` em `ClienteService` / `ClienteServiceImpl` devolvendo `PagedResponse<ClienteResponse>`
- [x] 4.3 Configurar `GET /clientes` com `page=0`, `size=10`, `sort=nome` padrão e erro `400` para `page < 0`, `size < 1` ou `size > 100`; responder `201` + `Location` no `POST` e `204` no `DELETE`
- [x] 4.4 Verificação: testes de paginação em `ClienteServiceIntegrationTest` e `ClienteRestControllerTest` (`18` testes verdes)

## 5. Fechamento da documentação

- [x] 5.1 Subir a aplicação (`./mvnw spring-boot:run`) e conferir `/swagger-ui/index.html` com os DTOs e códigos novos
- [x] 5.2 Atualizar o `README.md` com os comandos de execução e o novo contrato de endpoints/erros
