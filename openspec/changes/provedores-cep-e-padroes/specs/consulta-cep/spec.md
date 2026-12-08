# Spec Delta

## MODIFIED Requirements

### Requirement: Consulta de CEP em provedor externo

O sistema SHALL consultar os provedores configurados na ordem definida em `cep.provedores` usando adapters próprios, SHALL traduzir a resposta para `Endereco` normalizando o CEP para 8 dígitos e SHALL distinguir ausência de CEP (`404`) de falha de integração (`502`).

#### Scenario: CEP válido e existente no provedor

- **WHEN** o CEP informado existe no primeiro provedor da ordem
- **THEN** o adapter SHALL traduzir a resposta para `Endereco` com CEP de 8 dígitos e a busca SHALL parar no primeiro sucesso

#### Scenario: CEP inexistente no provedor

- **WHEN** um provedor indica CEP inexistente (como `{"erro": true}` no ViaCEP ou HTTP `404` no BrasilAPI/AwesomeAPI)
- **THEN** o adapter SHALL lançar `CepNaoEncontradoException` sem disparar retry nem abrir circuito, e a cadeia SHALL tentar o próximo provedor

#### Scenario: CEP malformado

- **WHEN** o CEP informado não tem 8 dígitos numéricos
- **THEN** a validação SHALL responder `400` antes de qualquer chamada externa

#### Scenario: Provedor indisponível

- **WHEN** ocorre timeout, erro de rede ou HTTP 5xx no provedor
- **THEN** o adapter SHALL lançar `ProvedorCepException` e a cadeia SHALL tentar o próximo provedor configurado

## ADDED Requirements

### Requirement: Cadeia ordenada e montagem por fábrica

O sistema SHALL montar a cadeia via `ProvedorCepFactory` na ordem de `cep.provedores`, parando no primeiro sucesso e respondendo `404` quando todos indicarem ausência ou `502` quando houver falha sem sucesso posterior.

#### Scenario: Fallback bem-sucedido na cadeia

- **WHEN** o primeiro provedor falha ou não encontra o CEP e o segundo encontra
- **THEN** a cadeia SHALL retornar o endereço do segundo provedor sem consultar o terceiro

#### Scenario: Todos os provedores falham ou não encontram

- **WHEN** nenhum provedor retorna endereço
- **THEN** a cadeia SHALL lançar `CepNaoEncontradoException` se todos indicaram ausência, ou `ProvedorCepException` se houve falha

### Requirement: Cache em memória com expiração e limite

`ProvedorCepComCache` SHALL decorar `ProvedorCep` usando Caffeine com TTL (`expireAfterWrite`) e tamanho máximo (`maximumSize`) configuráveis.

#### Scenario: Acerto e expiração de cache

- **WHEN** o mesmo CEP é consultado dentro do TTL e novamente após o vencimento do TTL
- **THEN** a segunda consulta dentro do TTL SHALL vir do cache sem chamar o delegado, e após o TTL SHALL consultar novamente o delegado

### Requirement: Resiliência por provedor (timeout, retry e Circuit Breaker)

Cada provedor SHALL possuir timeouts configurados, retry limitado para `ProvedorCepException` e Circuit Breaker próprio que interrompe chamadas quando o limite de falhas é atingido.

#### Scenario: Timeout e circuito aberto

- **WHEN** um provedor excede o timeout ou acumula falhas acima do limiar configurado
- **THEN** as chamadas seguintes SHALL falhar rapidamente por circuito aberto (`CallNotPermittedException` traduzida em `ProvedorCepException`) permitindo fallback imediato na cadeia
