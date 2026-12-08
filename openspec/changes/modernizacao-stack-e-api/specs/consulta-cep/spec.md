# Spec Delta

## MODIFIED Requirements

### Requirement: Consulta de CEP em provedor externo

O sistema SHALL consultar o provedor externo apenas com CEP validado de 8 dígitos, SHALL normalizar o CEP retornado pelo provedor removendo o hífen antes de persistir, SHALL recusar com `404` quando o provedor retornar CEP nulo e SHALL traduzir falhas de comunicação (`FeignException`) em `502` sem persistir cliente ou endereço incompleto.

#### Scenario: CEP válido e existente no provedor

- **WHEN** o CEP informado tem 8 dígitos e existe no provedor externo
- **THEN** o endereço retornado SHALL ter o hífen do CEP removido e SHALL ser persistido com a chave de 8 dígitos

#### Scenario: CEP inexistente no provedor

- **WHEN** o provedor retorna um objeto sem CEP (`cep == null`)
- **THEN** o sistema SHALL lançar `CepNaoEncontradoException`, responder `404` e nenhum cliente ou endereço SHALL ser persistido

#### Scenario: CEP malformado

- **WHEN** o CEP informado não tem 8 dígitos numéricos
- **THEN** a validação SHALL responder `400` antes de qualquer chamada ao provedor externo

#### Scenario: Provedor indisponível

- **WHEN** ocorre falha de comunicação ou erro HTTP do provedor (`FeignException`)
- **THEN** o sistema SHALL lançar `ProvedorCepException`, responder `502` no formato `application/problem+json` e nenhum cliente SHALL ser persistido
