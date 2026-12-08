# consulta-cep Specification

## Purpose

Resolve um CEP em endereço usando um provedor externo e evita consultas repetidas, reaproveitando o endereço já persistido quando o mesmo CEP é informado novamente. Esta spec descreve o comportamento do projeto base antes das mudanças em `openspec/changes/`.

## Requirements

### Requirement: Consulta de CEP em provedor externo

O sistema SHALL consultar o provedor externo de CEP e mapear a resposta para o endereço persistido, com CEP, logradouro, complemento, bairro, localidade, UF, IBGE, GIA, DDD e SIAFI.

#### Scenario: CEP válido e existente no provedor

- **WHEN** o CEP informado existe no provedor externo
- **THEN** o endereço retornado SHALL ser mapeado e persistido com o CEP como chave

#### Scenario: CEP inexistente no provedor

- **WHEN** o CEP não existe no provedor externo
- **THEN** o provedor responde `200` com o campo de erro e o sistema SHALL persistir um endereço sem dados, porque o campo de erro não é verificado no projeto base

#### Scenario: CEP malformado

- **WHEN** o CEP informado não tem 8 dígitos
- **THEN** o provedor responde com erro de requisição e a API SHALL responder `500`, porque não há validação antes da chamada no projeto base

#### Scenario: Provedor indisponível

- **WHEN** o provedor externo está fora do ar ou excede o tempo de resposta
- **THEN** a API SHALL responder `500`, porque a falha de integração não é tratada no projeto base

### Requirement: Reaproveitamento de endereço já persistido

O sistema SHALL verificar se o CEP já existe na base antes de consultar o provedor externo, e SHALL vincular o endereço existente ao novo cliente quando o CEP já estiver persistido.

#### Scenario: CEP já persistido por cadastro anterior

- **WHEN** o CEP informado já existe na base
- **THEN** nenhuma chamada SHALL ser feita ao provedor externo e o endereço existente SHALL ser vinculado ao cliente
