# Spec Delta

## Purpose

Torna saúde, correlação de requisições e métricas da resolução de CEP observáveis em execução sem expor dados sensíveis.

## ADDED Requirements

### Requirement: Endpoint de saúde público e métricas protegidas

`/actuator/health` SHALL responder sem autenticação, enquanto outros endpoints de gestão como `/actuator/metrics` SHALL exigir papel `ADMIN`.

#### Scenario: Acesso público ao health e restrito às métricas

- **WHEN** `/actuator/health` é chamado sem token e `/actuator/metrics` é chamado sem token ou com `USER`
- **THEN** `/actuator/health` SHALL responder `200` e `/actuator/metrics` SHALL negar acesso (`401`/`403`)

### Requirement: Log estruturado com identificador de correlação

A aplicação SHALL emitir log estruturado em console com `correlationId` via `MDC`, reaproveitando `X-Correlation-Id` da requisição quando enviado ou gerando um novo, sem registrar senhas ou tokens.

#### Scenario: Propagação do identificador de correlação

- **WHEN** uma requisição chega com ou sem o cabeçalho `X-Correlation-Id`
- **THEN** a resposta SHALL retornar `X-Correlation-Id` e o `MDC` durante a execução SHALL conter esse identificador

### Requirement: Métricas de resolução de CEP

O sistema SHALL registrar contadores Micrometer para chamadas/falhas por provedor (`cep.provedor.chamadas`) e acertos/faltas de cache (`cep.cache.atendimentos`).

#### Scenario: Contabilização de provedor e cache

- **WHEN** resoluções de CEP passam pela cadeia e pelo cache
- **THEN** `cep.provedor.chamadas` e `cep.cache.atendimentos` SHALL refletir os acertos de cache e resultados por provedor
