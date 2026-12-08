# Spec Delta

## MODIFIED Requirements

### Requirement: Listagem de clientes

A API SHALL expor `GET /clientes` com paginação e ordenação por parâmetros (`page`, `size`, `sort`), usando padrão `page=0`, `size=10` e ordenação por `nome`, limitando `size` entre `1` e `100` e retornando `PagedResponse` com `content`, `page`, `size`, `totalElements` e `totalPages`, sem expor entidades JPA ou campos internos de endereço.

#### Scenario: Listagem com clientes cadastrados

- **WHEN** é enviado `GET /clientes` com paginação padrão e existem clientes persistidos
- **THEN** a resposta SHALL ser `200` com `PagedResponse` contendo os `ClienteResponse` ordenados por `nome` e os metadados de página

#### Scenario: Listagem sem clientes

- **WHEN** é enviado `GET /clientes` e não há clientes persistidos
- **THEN** a resposta SHALL ser `200` com `content` vazio e `totalElements` igual a `0`

#### Scenario: Parâmetro de paginação inválido

- **WHEN** é enviado `GET /clientes?page=-1`, `GET /clientes?size=0` ou `GET /clientes?size=101`
- **THEN** a resposta SHALL ser `400` no formato `application/problem+json`, sem consultar o serviço

### Requirement: Consulta de cliente por identificador

A API SHALL expor `GET /clientes/{id}` retornando `ClienteResponse` com `EnderecoResponse` vinculado (omitindo `ibge`, `gia`, `ddd` e `siafi`), e SHALL responder `404` quando o identificador não existir na base.

#### Scenario: Cliente existente

- **WHEN** o identificador informado existe na base
- **THEN** a resposta SHALL ser `200` com `id`, `nome` e `endereco` no formato de resposta próprio

#### Scenario: Cliente inexistente

- **WHEN** o identificador informado não existe na base
- **THEN** a resposta SHALL ser `404` no formato `application/problem+json`

### Requirement: Criação de cliente com endereço por CEP

A API SHALL expor `POST /clientes` recebendo `ClienteRequest` (`nome` e `cep`), resolvendo o endereço, persistindo o cliente e respondendo `201` com o cabeçalho `Location` e `ClienteResponse` no corpo. Nenhum cliente SHALL ser persistido quando a resolução do endereço falhar.

#### Scenario: Criação com CEP ainda não persistido

- **WHEN** é enviado `POST /clientes` com `nome` e `cep` válidos e desconhecido na base
- **THEN** o endereço SHALL ser consultado no provedor externo, persistido com CEP normalizado de 8 dígitos e vinculado ao cliente, respondendo `201` com `Location`

#### Scenario: Criação com CEP já persistido

- **WHEN** é enviado `POST /clientes` com um CEP que já existe na base
- **THEN** o endereço existente SHALL ser reaproveitado sem nova chamada ao provedor externo, respondendo `201` com `Location`

#### Scenario: Criação sem endereço no corpo

- **WHEN** o corpo enviado não contém o CEP
- **THEN** a API SHALL responder `400` no formato `application/problem+json` antes de acessar o banco ou o provedor externo

### Requirement: Atualização de cliente

A API SHALL expor `PUT /clientes/{id}` recebendo `ClienteRequest`, atualizando o cliente existente pelo identificador da URL e respondendo `200` com `ClienteResponse`, e SHALL responder `404` quando o identificador não existir.

#### Scenario: Atualização de cliente existente

- **WHEN** o identificador da URL existe na base e o corpo é válido
- **THEN** o cliente SHALL ser atualizado preservando o identificador da URL e a resposta SHALL ser `200`

#### Scenario: Atualização de cliente inexistente

- **WHEN** o identificador da URL não existe na base
- **THEN** a resposta SHALL ser `404` no formato `application/problem+json` e nenhum cliente SHALL ser criado

### Requirement: Remoção de cliente

A API SHALL expor `DELETE /clientes/{id}` removendo o cliente do identificador informado e respondendo `204` sem corpo, e SHALL responder `404` quando o identificador não existir.

#### Scenario: Remoção de cliente existente

- **WHEN** o identificador informado existe na base
- **THEN** o cliente SHALL ser removido e a resposta SHALL ser `204` sem corpo

#### Scenario: Remoção de cliente inexistente

- **WHEN** o identificador informado não existe na base
- **THEN** a resposta SHALL ser `404` no formato `application/problem+json`
