# Spec Delta

## Purpose

Controla acesso à API com autenticação por usuário/senha (BCrypt), emissão e validação de JWT HS256, autorização por papel (`USER`, `ADMIN`), respostas `401`/`403` em `application/problem+json` e proteção de segredo por ambiente.

## ADDED Requirements

### Requirement: Persistência e unicidade de usuário

O banco SHALL armazenar usuários na tabela `usuario` (migração `V3`) com `nome` único, `senha_hash` obrigatório, `papel` restrito a `USER` ou `ADMIN` e `criado_em`.

#### Scenario: Nome único e papel obrigatório

- **WHEN** é persistido usuário com `nome` duplicado ou `papel` nulo
- **THEN** o banco SHALL rejeitar a operação com violação de integridade

### Requirement: Login e hash de senha

`POST /auth/login` SHALL validar credenciais com `PasswordEncoder` (BCrypt), responder `200` com JWT assinado (papéis e validade) e responder `401` idêntico para usuário inexistente ou senha incorreta, sem jamais expor senha ou hash.

#### Scenario: Login válido e erro uniforme

- **WHEN** `POST /auth/login` recebe credenciais válidas, ou recebe usuário inexistente / senha errada
- **THEN** credenciais válidas SHALL retornar `200` com `accessToken` e `expiresIn`, e usuário inexistente ou senha errada SHALL retornar `401` com a mesma mensagem em `application/problem+json`

### Requirement: Autorização por rota e tratamento 401/403

O `SecurityFilterChain` SHALL liberar `/auth/login`, OpenAPI/Swagger e `/actuator/health`, exigir autenticação em `GET /clientes/**`, exigir `ROLE_ADMIN` em `POST`/`PUT`/`DELETE /clientes/**` e responder `401`/`403` em `application/problem+json`.

#### Scenario: Acesso sem token, com papel USER e com papel ADMIN

- **WHEN** são feitas requisições sem token, com token `USER` e com token `ADMIN`
- **THEN** leitura sem token SHALL retornar `401`, escrita com `USER` SHALL retornar `403`, leitura com `USER` SHALL retornar `200` e escrita com `ADMIN` SHALL ser autorizada

### Requirement: Validação de token e higiene de segredos

A API SHALL rejeitar com `401` tokens expirados, com assinatura adulterada ou assinados com outra chave, SHALL ocultar senha e token dos logs, SHALL isolar carga demo no perfil `local` e SHALL falhar na subida fora de `local`/`test` quando a chave for padrão ou ausente.

#### Scenario: Token expirado, adulterado, chave errada e recusa de chave dev em prod

- **WHEN** chega token expirado, adulterado ou assinado com outra chave, ou a validação de segredo roda em perfil `prod` com a chave de desenvolvimento
- **THEN** os tokens inválidos SHALL receber `401` em `application/problem+json` e a inicialização em `prod` com chave padrão SHALL falhar com `IllegalStateException`
