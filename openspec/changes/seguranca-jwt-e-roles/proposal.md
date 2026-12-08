# Proposal

## Why

Os endpoints de clientes estão abertos sem autenticação nem diferenciação de papel. Para proteger leitura e escrita e preparar a aplicação para execução publicada segura, precisamos de autenticação via JWT assinado, autorização por papel e proteção de credenciais por ambiente.

## What Changes

- **BREAKING** Endpoints `/clientes` passam a exigir token JWT (`GET` exige papel `USER` ou `ADMIN`; `POST`/`PUT`/`DELETE` exigem papel `ADMIN`); rotas `/auth/login`, `/swagger-ui/**`, `/v3/api-docs/**` e `/actuator/health` permanecem abertas.
- Criar migração `V3__criar_tabela_usuario.sql`, entidade `Usuario`, `UsuarioRepository` e enum `Papel` (`USER`, `ADMIN`) no pacote `usuario/`.
- Implementar hash de senha com BCrypt (`PasswordEncoder`), geração e validação de JWT HS256 (`JwtEncoder` / `JwtDecoder`) e endpoint `POST /auth/login` com resposta idêntica para usuário inexistente ou senha incorreta.
- Configurar `SecurityFilterChain` stateless com respostas `401` e `403` no formato `application/problem+json` (`ProblemDetail`) e esquema Bearer JWT no OpenAPI (botão Authorize).
- Ler segredo JWT de variável de ambiente (`JWT_SECRET`), recusar chave padrão ou ausente fora dos perfis `local`/`test`, e restringir criação de usuários demo ao perfil `local`.

## Capabilities

### New Capabilities

- `seguranca-api`: autenticação por usuário/senha com BCrypt, emissão/validação de JWT HS256, autorização por papel (`USER`, `ADMIN`), respostas `401`/`403` em `problem+json` e validação de segredo por ambiente.

### Modified Capabilities

Nenhuma: os contratos funcionais de `/clientes` permanecem os mesmos, passando a exigir credencial válida.

## Impact

- `pom.xml`: `spring-boot-starter-security`, `spring-boot-starter-oauth2-resource-server` e `spring-boot-starter-security-test`.
- `db/migration/V3__criar_tabela_usuario.sql`, pacotes `usuario/` e `seguranca/`, `ApiExceptionHandler`, `application*.yml` e `.env.example`.
- Testes de fatia (`UsuarioRepositoryTest`, `ClienteRestControllerTest`) e testes de integração de segurança (`SecurityIntegrationTest`).
- **Fora de escopo:** cadastro público de usuários, refresh token, revogação em banco e observabilidade/Docker de produção.
