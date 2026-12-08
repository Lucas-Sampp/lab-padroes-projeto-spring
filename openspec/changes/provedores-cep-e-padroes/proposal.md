# Proposal

## Why

Hoje a consulta de CEP depende de um único cliente HTTP (`ViaCepService`), sem fallback, sem cache e sem proteção contra lentidão ou queda. Este bloco aplica os padrões de projeto (Strategy, Adapter, Factory, Chain of Responsibility, Decorator e Facade) para tornar a resolução de CEP resiliente e desacoplada de `ClienteServiceImpl`.

## What Changes

- Definir a Strategy `ProvedorCep` (`cep/`) com identificação do provedor e exceções tipadas (`CepNaoEncontradoException` vs `ProvedorCepException`).
- Criar Adapters por provedor em `cep/provedores/` (`ViaCepProvedor`, `BrasilApiProvedor` e `AwesomeApiProvedor`) usando `RestClient`.
- Criar `ProvedorCepFactory` lendo ordem, timeouts, retries, circuit breaker e cache de `application.yml` (`CepProperties`).
- Implementar `CadeiaProvedoresCep` (Chain of Responsibility) parando no primeiro sucesso (`404` quando todos indicam ausência, `502` em falhas).
- Envolver a cadeia com Decorator de cache `ProvedorCepComCache` (Caffeine com TTL e tamanho máximo).
- Aplicar timeout HTTP, retry e Circuit Breaker (Resilience4j) por provedor em `ProvedorCepResiliente`.
- Criar a Facade `ResolvedorEndereco` (`cep/`) e fazer `ClienteServiceImpl` depender apenas dela (removendo cliente HTTP e `EnderecoRepository` do serviço de cliente).
- Documentar o mapa completo de padrões em `docs/PADROES.md`.

## Capabilities

### New Capabilities

Nenhuma: evolui a capacidade `consulta-cep` com múltiplos provedores, cache e resiliência.

### Modified Capabilities

- `consulta-cep`: múltiplos provedores ordenados por configuração, cadeia com fallback, cache com expiração/limite e timeout + retry + circuit breaker por provedor.

## Impact

- `pom.xml`: adição de `caffeine`, `resilience4j-circuitbreaker` e `resilience4j-retry`; remoção de `spring-cloud-starter-openfeign` / `ViaCepService`.
- Novos pacotes `cep/` e `cep/provedores/`, configuração em `application.yml` e `application-test.yml`.
- `ClienteServiceImpl`, testes existentes e novos testes unitários/simulados sem rede real.
- Documentação `docs/PADROES.md`.
- **Fora de escopo:** autenticação JWT/roles e observabilidade/Docker de produção.
