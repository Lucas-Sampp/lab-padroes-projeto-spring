# cadastro-cliente Specification

## Purpose

Mantém o cadastro de clientes da API REST: listar, consultar, criar, atualizar e remover clientes, vinculando cada um a um endereço resolvido a partir do CEP informado no momento do cadastro. Esta spec descreve o comportamento do projeto base antes das mudanças em `openspec/changes/`.

## Requirements

### Requirement: Listagem de clientes

A API SHALL expor `GET /clientes` retornando todos os clientes cadastrados em uma única resposta, cada um com identificador, nome e o endereço vinculado.

#### Scenario: Listagem com clientes cadastrados

- **WHEN** é enviado `GET /clientes` e existem clientes persistidos
- **THEN** a resposta SHALL ser `200` com a lista completa de clientes

#### Scenario: Listagem sem clientes

- **WHEN** é enviado `GET /clientes` e não há clientes persistidos
- **THEN** a resposta SHALL ser `200` com uma lista vazia

### Requirement: Consulta de cliente por identificador

A API SHALL expor `GET /clientes/{id}` retornando o cliente do identificador informado, com o endereço vinculado.

#### Scenario: Cliente existente

- **WHEN** o identificador informado existe na base
- **THEN** a resposta SHALL ser `200` com os dados do cliente

#### Scenario: Cliente inexistente

- **WHEN** o identificador informado não existe na base
- **THEN** a API SHALL responder `500`, porque a ausência do registro não é tratada no projeto base

### Requirement: Criação de cliente com endereço por CEP

A API SHALL expor `POST /clientes` recebendo nome e CEP, resolvendo o endereço e salvando o cliente vinculado ao endereço novo ou já existente.

#### Scenario: Criação com CEP ainda não persistido

- **WHEN** é enviado `POST /clientes` com nome e CEP desconhecido na base
- **THEN** o endereço SHALL ser consultado no provedor externo, persistido e vinculado ao cliente, que SHALL ser gravado

#### Scenario: Criação com CEP já persistido

- **WHEN** é enviado `POST /clientes` com um CEP que já existe na base
- **THEN** o endereço existente SHALL ser reaproveitado, sem nova consulta ao provedor externo

#### Scenario: Criação sem endereço no corpo

- **WHEN** o corpo enviado não contém o endereço ou o CEP
- **THEN** a API SHALL responder `500`, porque o acesso ao CEP do endereço ocorre sem verificação no projeto base

### Requirement: Atualização de cliente

A API SHALL expor `PUT /clientes/{id}` persistindo o cliente informado apenas quando o identificador da URL existir na base.

#### Scenario: Atualização de cliente existente

- **WHEN** o identificador da URL existe na base
- **THEN** o cliente SHALL ser persistido com os dados enviados e a resposta SHALL ser `200`

#### Scenario: Atualização de cliente inexistente

- **WHEN** o identificador da URL não existe na base
- **THEN** a resposta SHALL ser `200` sem alterar nada, porque a ausência é ignorada no projeto base

### Requirement: Remoção de cliente

A API SHALL expor `DELETE /clientes/{id}` removendo o cliente do identificador informado.

#### Scenario: Remoção de cliente existente

- **WHEN** o identificador informado existe na base
- **THEN** o cliente SHALL ser removido e a resposta SHALL ser `200` sem corpo

#### Scenario: Remoção de cliente inexistente

- **WHEN** o identificador informado não existe na base
- **THEN** a resposta SHALL ser `200` sem corpo, sem indicar que nada foi removido
