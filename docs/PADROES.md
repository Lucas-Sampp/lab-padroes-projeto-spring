# Padrões de Projeto no Repositório

Este projeto preserva os três padrões clássicos explorados no laboratório original da DIO (**Singleton**, **Strategy/Repository** e **Facade**) e aplica padrões estruturais e comportamentais adicionais para resolver múltiplos provedores de CEP com cache e resiliência.

## Mapa de padrões

| Padrão | Classe(s) no projeto | Motivo |
| --- | --- | --- |
| **Singleton** | `ClienteServiceImpl`, `ClienteMapper`, `ResolvedorEndereco`, `ProvedorCepFactory`, `ApiExceptionHandler`, bean `ProvedorCep` | Componentes gerenciados em instância única pelo container Spring (`@Service`, `@Component`, `@Configuration`, `@RestControllerAdvice`), com dependências imutáveis (`final`) injetadas via construtor. |
| **Strategy** | `ClienteService` / `ClienteServiceImpl`; `ProvedorCep` | Define contratos intercambiáveis para o domínio de clientes e para a consulta de CEP, permitindo trocar ou combinar implementações sem alterar o consumidor. |
| **Repository** | `ClienteRepository`, `EnderecoRepository` (`JpaRepository`) | Abstrai o acesso ao PostgreSQL (e H2 em testes), fornecendo CRUD, paginação e ordenação sem SQL acoplado ao serviço. |
| **Facade** | `ClienteRestController`, `ResolvedorEndereco` | `ClienteRestController` expõe uma interface HTTP simples sobre os casos de uso de clientes; `ResolvedorEndereco` oculta de `ClienteServiceImpl` o banco de endereços, o cache, a cadeia de provedores e as falhas de integração. |
| **Adapter** | `ViaCepProvedor`, `BrasilApiProvedor`, `AwesomeApiProvedor` | Traduz o JSON e o comportamento de erro específico de cada API externa (ex.: `{"erro": true}` no ViaCEP vs HTTP `404` na BrasilAPI/AwesomeAPI) para o modelo único `Endereco`. |
| **Factory** | `ProvedorCepFactory`, `CepConfiguration` | Centraliza a leitura de `CepProperties` (`application.yml`), instancia os adapters na ordem configurada, aplica timeout/retry/circuit breaker e compõe a cadeia com cache. |
| **Chain of Responsibility** | `CadeiaProvedoresCep` | Percorre os provedores na ordem configurada e interrompe na primeira resposta válida, encaminhando para o próximo em caso de ausência ou falha. |
| **Decorator** | `ProvedorCepComCache`, `ProvedorCepResiliente` | `ProvedorCepComCache` acrescenta cache Caffeine (TTL e tamanho máximo) sobre `ProvedorCep` sem alterar provedores; `ProvedorCepResiliente` adiciona `Retry` e `CircuitBreaker` por provedor de forma transparente. |
| **DTO / Mapper** | `ClienteRequest`, `ClienteResponse`, `EnderecoResponse`, `PagedResponse`, `ClienteMapper` | Impede que entidades JPA vazem no contrato HTTP e centraliza normalização e conversão de entrada/saída. |

## Fluxo de resolução de CEP

```text
ClienteRestController
  └─▶ ClienteServiceImpl
        └─▶ ResolvedorEndereco (Facade)
              ├─ 1. EnderecoRepository (PostgreSQL / H2)
              └─ 2. ProvedorCepComCache (Decorator / Caffeine)
                      └─▶ CadeiaProvedoresCep (Chain of Responsibility)
                            ├─ ProvedorCepResiliente (ViaCepProvedor)
                            ├─ ProvedorCepResiliente (BrasilApiProvedor)
                            └─ ProvedorCepResiliente (AwesomeApiProvedor)
```
