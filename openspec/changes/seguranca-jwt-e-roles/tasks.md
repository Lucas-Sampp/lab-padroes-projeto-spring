# Tasks

## 1. Modelo, V3 e usuários demo

- [x] 1.1 Adicionar `spring-boot-starter-security`, `spring-boot-starter-oauth2-resource-server` e `spring-boot-starter-security-test` no `pom.xml`
- [x] 1.2 Criar `V3__criar_tabela_usuario.sql` e pacote `usuario/` (`Papel`, `Usuario`, `UsuarioRepository`, `DemoUsersInitializer` restrito a `@Profile("local")`)
- [x] 1.3 Verificação: `UsuarioRepositoryTest` (`@DataJpaTest`) cobrindo nome único e papel obrigatório

## 2. Hash de senha, JWT e login

- [x] 2.1 Criar `SecurityProperties`, `JwtSecretValidator` (recusa chave dev fora de `local`/`test`), `TokenService`, `AutenticacaoService` e `AuthController` (`POST /auth/login`)
- [x] 2.2 Garantir resposta `401` idêntica para usuário inexistente e senha errada e zero logs com senha/token
- [x] 2.3 Verificação: emissão e validação de token e erro idêntico no login

## 3. SecurityFilterChain, 401/403 e OpenAPI

- [x] 3.1 Configurar `SecurityFilterChain` stateless (CSRF desabilitado com comentário), rotas abertas, leitura autenticada (`USER`/`ADMIN`) e escrita `ADMIN`
- [x] 3.2 Configurar `AuthenticationEntryPoint` (`401`) e `AccessDeniedHandler` (`403`) em `application/problem+json` e `OpenApiConfig` (Bearer JWT Authorize)
- [x] 3.3 Atualizar `application-local.yml`, `application-prod.yml`, `application-test.yml` e `.env.example` sem segredos reais
- [x] 3.4 Verificação: `ClienteRestControllerTest` + `SecurityIntegrationTest` (`48` testes verdes), `rg`/`git grep` e `openspec validate --all --strict`
