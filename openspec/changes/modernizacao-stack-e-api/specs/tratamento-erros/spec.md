# Spec Delta

## Purpose

Define um contrato único de resposta de erro no padrão RFC 9457 (`ProblemDetail` / `application/problem+json`) para todas as falhas da API.

## ADDED Requirements

### Requirement: Contrato de erro padronizado em ProblemDetail

Toda resposta de erro tratada por `ApiExceptionHandler` SHALL usar `application/problem+json` contendo `type`, `title`, `status` e `detail`, incluindo `errors` (`field`, `message`) nas falhas de validação `@Valid`.

#### Scenario: Erro de validação de entrada

- **WHEN** a requisição falha na validação de `ClienteRequest`
- **THEN** a resposta SHALL ser `400` com `application/problem+json`, `status: 400` e a lista `errors` com os campos inválidos

#### Scenario: Recurso ou CEP ausente

- **WHEN** é lançada `ResourceNotFoundException` ou `CepNaoEncontradoException`
- **THEN** a resposta SHALL ser `404` com `application/problem+json` e `detail` descritivo

#### Scenario: Parâmetro de paginação ou corpo inválido

- **WHEN** é lançada `InvalidPaginationException`, `HttpMessageNotReadableException` ou `MethodArgumentTypeMismatchException`
- **THEN** a resposta SHALL ser `400` com `application/problem+json`

#### Scenario: Falha no provedor de CEP

- **WHEN** é lançada `ProvedorCepException`
- **THEN** a resposta SHALL ser `502` com `application/problem+json` e `title` `"Falha no provedor de CEP"`

### Requirement: Erro interno sem vazamento de detalhes

Exceções não previstas (`Exception`) SHALL ser registradas no log do servidor e responder `500` em `application/problem+json` com mensagem genérica, sem expor consulta SQL, nome de classe interna ou rastreio de pilha.

#### Scenario: Exceção inesperada durante requisição

- **WHEN** o serviço lança uma exceção inesperada contendo detalhe interno (ex.: instrução SQL)
- **THEN** a resposta SHALL ser `500` com `detail` `"Ocorreu um erro inesperado. Tente novamente mais tarde."` sem vazar a mensagem interna
