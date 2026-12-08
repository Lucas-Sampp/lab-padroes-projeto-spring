# Design

## Context

- Antes deste bloco, `ClienteServiceImpl` chamava `ViaCepService` (OpenFeign) e `EnderecoRepository` diretamente, sem fallback, cache, timeout ou proteção contra indisponibilidade.
- Cada provedor brasileiro de CEP usa estrutura JSON e convenção de erro próprias (`ViaCEP` retorna HTTP 200 com `{"erro": true}`; `BrasilAPI` e `AwesomeAPI` retornam HTTP 404 quando não encontram).

## Goals / Non-Goals

**Goals:**

- Desacoplar o domínio dos formatos e clientes HTTP de terceiros.
- Permitir troca e reordenação de provedores via `application.yml`.
- Evitar chamadas repetidas com cache limitado por TTL e tamanho.
- Isolar provedores lentos/instáveis por timeout, retry e Circuit Breaker individuais.
- Tornar cada padrão GoF identificável no código e em `docs/PADROES.md`.

**Non-Goals:**

- Segurança JWT e métricas/Actuator (fases seguintes).
- Persistência de campos específicos de um único provedor (ex.: geolocalização).

## Decisions

**D1 — Strategy `ProvedorCep` + Adapters com `RestClient` nativo.**
Substitui `ViaCepService` (OpenFeign) por adapters baseados no `RestClient` nativo do Spring Boot 4 (`SimpleClientHttpRequestFactory` com `connectTimeout` e `readTimeout` por provedor). *Alternativa descartada:* manter OpenFeign apenas para ViaCEP e misturar clientes diferentes para BrasilAPI/AwesomeAPI.

**D2 — Erros tipados distinguindo ausência (`404`) de falha (`502`).**
`CepNaoEncontradoException` significa que o provedor respondeu definitivamente que o CEP não existe (não dispara retry nem abre circuito). `ProvedorCepException` significa falha de rede, timeout ou erro 5xx/inesperado (dispara retry e conta para o Circuit Breaker). *Alternativa descartada:* tratar toda exceção como falha genérica de gateway.

**D3 — Decorator `ProvedorCepResiliente` por provedor (Resilience4j programático).**
Cada provedor da cadeia recebe sua própria instância de `Retry` e `CircuitBreaker` via Resilience4j programático, evitando problemas de proxy AOP em chamadas internas. *Alternativa descartada:* laços manuais com `Thread.sleep` ou `@Retry` acoplado por anotação.

**D4 — Chain of Responsibility (`CadeiaProvedoresCep`) + Decorator de Cache (`ProvedorCepComCache`) via `ProvedorCepFactory`.**
A fábrica lê `CepProperties` (`cep.*` do `application.yml`), valida os nomes configurados, envolve cada adapter com resiliência, monta a cadeia na ordem configurada e decora a cadeia com Caffeine (`expireAfterWrite` + `maximumSize` + `Ticker` injetável para testes determinísticos). *Alternativa descartada:* `@Cacheable` na fachada, que esconde o padrão Decorator e dificulta testes determinísticos de expiração.

**D5 — Facade `ResolvedorEndereco` isolando `ClienteServiceImpl`.**
`ClienteServiceImpl` passa a depender apenas de `ClienteRepository`, `ResolvedorEndereco` e `ClienteMapper`, sem imports HTTP ou de cache. *Alternativa descartada:* manter a lógica de cache/cadeia dentro de `ClienteServiceImpl`.
