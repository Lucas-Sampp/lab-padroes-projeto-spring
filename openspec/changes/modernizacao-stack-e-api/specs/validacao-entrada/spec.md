# Spec Delta

## Purpose

Garante que `ClienteRequest` normalize apenas formatação esperada e rejeite entradas inválidas antes de qualquer acesso ao banco ou chamada ao provedor externo.

## ADDED Requirements

### Requirement: Nome do cliente obrigatório e limitado

O `ClienteRequest` SHALL exigir `nome` não vazio (`@NotBlank`), aplicar `strip()` nas bordas e limitar o tamanho entre 2 e 100 caracteres.

#### Scenario: Nome ausente ou em branco

- **WHEN** `nome` é nulo ou contém apenas espaços
- **THEN** a API SHALL responder `400` indicando o campo `nome`

#### Scenario: Nome fora do intervalo permitido

- **WHEN** `nome` possui menos de 2 ou mais de 100 caracteres após `strip()`
- **THEN** a API SHALL responder `400` indicando o campo `nome`

### Requirement: CEP obrigatório e normalizado seletivamente

O `ClienteRequest` SHALL exigir `cep` não vazio (`@NotBlank`), remover apenas espaços nas bordas e hífen (`strip().replace("-", "")`) no construtor compacto e exigir exatamente 8 dígitos numéricos (`\\d{8}`).

#### Scenario: CEP com hífen e espaços nas bordas

- **WHEN** é enviado `cep` no formato `" 01001-000 "`
- **THEN** o construtor compacto SHALL normalizar para `"01001000"` e aceitar a requisição

#### Scenario: CEP com letras ou tamanho incorreto

- **WHEN** é enviado `cep` com letras (ex.: `"01001-00a"`) ou quantidade diferente de 8 dígitos (ex.: `"123"`)
- **THEN** o construtor compacto MUST NOT apagar as letras e a validação SHALL responder `400` sem chamar o serviço
