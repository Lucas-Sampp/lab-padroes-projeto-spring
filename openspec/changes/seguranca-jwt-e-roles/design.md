# Design

## Context

- O projeto usa Spring Boot 4.1.3 (Spring Security 7), Flyway (`V1`/`V2`), `ProblemDetail` (`application/problem+json`) e perfis `local`/`test`.
- A API é stateless e servida para clientes REST e Swagger UI.

## Goals / Non-Goals

**Goals:**

- Autenticação por usuário e senha com hash BCrypt e emissão de JWT HS256.
- Separação clara de permissões: leitura (`USER` ou `ADMIN`) vs escrita (`ADMIN`).
- Erros de segurança padronizados em `application/problem+json` sem revelar detalhes da falha.
- Falha rápida na inicialização caso perfil publicado use chave de desenvolvimento ou esteja sem `JWT_SECRET`.

**Non-Goals:**

- OAuth2/OIDC externo, login social, troca de senha ou revogação de tokens.

## Decisions

**D1 — JWT simétrico (HS256) com `NimbusJwtEncoder` / `NimbusJwtDecoder` nativos do Spring Security.**
Evita biblioteca externa avulsa e mantém emissão e validação integradas ao `oauth2ResourceServer().jwt()`. *Alternativa descartada:* JJWT manual ou RS256 com par de chaves para um único serviço.

**D2 — API stateless com CSRF desabilitado e motivo documentado.**
Sem cookies nem sessão (`SessionCreationPolicy.STATELESS`); CSRF permanece desabilitado com comentário explícito no `SecurityConfig`.

**D3 — Erro idêntico para usuário inexistente e senha incorreta (`401`) e `ProblemDetail` em `401`/`403`.**
`AuthenticationEntryPoint` e `AccessDeniedHandler` escrevem `ProblemDetail` (`application/problem+json`) sem revelar se o token expirou, tem assinatura adulterada ou chave errada.

**D4 — Segredo por variável de ambiente (`JWT_SECRET`) e demos isolados no perfil `local`.**
`JwtSecretValidator` valida na subida que perfis fora de `local`/`test` não iniciam sem `JWT_SECRET` válido (>= 32 bytes) nem com a chave padrão de desenvolvimento. `DemoUsersInitializer` tem `@Profile("local")` e não executa em `prod` nem `test`.
