# Tasks

## 1. Contrato, configuração e fábrica

- [x] 1.1 Definir `ProvedorCep` em `cep/` com `nome()` e `consultar(String cep)`
- [x] 1.2 Configurar `CepProperties` (`cep.*`) em `application.yml`
- [x] 1.3 Implementar `ProvedorCepFactory` lendo ordem, timeouts, retries, circuit breaker e cache
- [x] 1.4 Verificação: `ProvedorCepFactoryTest` validando ordem configurada e rejeição de provedor desconhecido

## 2. Adapters por provedor

- [x] 2.1 Implementar `ViaCepProvedor`, `BrasilApiProvedor` e `AwesomeApiProvedor` em `cep/provedores/` usando `RestClient` e `HttpProvedorSupport`
- [x] 2.2 Verificação: `ProvedoresCepAdapterTest` com `MockRestServiceServer` cobrindo sucesso, `{"erro": true}` / `404` e erro HTTP 5xx

## 3. Cadeia, cache e resiliência

- [x] 3.1 Implementar `CadeiaProvedoresCep` (Chain of Responsibility) e validar os 5 cenários em `CadeiaProvedoresCepTest`
- [x] 3.2 Implementar `ProvedorCepComCache` (Decorator com Caffeine TTL + maxSize) e validar acerto e expiração em `ProvedorCepComCacheTest`
- [x] 3.3 Implementar `ProvedorCepResiliente` (timeout HTTP + Retry + CircuitBreaker por provedor) e validar timeout, retry e circuito aberto em `ProvedorCepResilienteTest`

## 4. Facade e documentação

- [x] 4.1 Criar `ResolvedorEndereco` em `cep/` e refatorar `ClienteServiceImpl` para depender apenas dela (sem HTTP/cache)
- [x] 4.2 Remover `ViaCepService` e dependência não usada de OpenFeign
- [x] 4.3 Escrever `docs/PADROES.md` alinhado às classes reais do projeto
- [x] 4.4 Verificação: `mvn clean test` verde sem rede real (`39` testes) e `openspec validate --all --strict` limpo
