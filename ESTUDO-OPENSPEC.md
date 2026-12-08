# Estudo de OpenSpec — do zero, na prática

Objetivo: aprender spec-driven development (SDD) usando a ferramenta do jeito certo — comandos de
barra no agy, especificação antes do código. Este doc é o roteiro da sessão, não um manual.

Regra que vale para tudo: **a spec vem antes do código**, e nada entra em `openspec/specs/` sem ter
nascido de uma mudança.

---

## 1. Como eu e o agy trabalhamos juntos

Com o openspec iniciado indicando o agy como ferramenta, cada etapa do fluxo vira um **comando de
barra** dentro do agy. Não escrevo pedido do zero: digito `/` e escolho na lista (ou digito o nome).

| Comando no agy | Etapa do fluxo |
| --- | --- |
| `/openspec-explore` | pensar antes de decidir: o que o código tem hoje, opções, dúvidas (não escreve código) |
| `/openspec-propose` | criar a mudança e gerar os artefatos de planejamento de uma vez |
| `/openspec-new` | criar só o esqueleto da mudança (perfil expandido) |
| `/openspec-continue` | escrever o próximo artefato, um por vez (perfil expandido) |
| `/openspec-update-change` | revisar os artefatos e manter coerência entre eles |
| `/openspec-apply-change` | implementar as tasks, marcando o `tasks.md` |
| `/openspec-verify` | conferir a implementação contra os artefatos (perfil expandido) |
| `/openspec-sync-specs` | fundir o delta em `specs/` sem arquivar |
| `/openspec-archive-change` | arquivar a mudança concluída |

O texto que vem depois do comando é o meu pedido, e é aí que entra o contexto:
`/openspec-propose criar cadastro de usuário com nome, e-mail e CEP`.

Como isso funciona por baixo, e por que importa:

- Cada comando é uma skill que o openspec instalou (`openspec-propose`, `openspec-apply-change`, ...).
  A skill carrega a instrução completa do workflow e roda o CLI do openspec por conta própria —
  ela é declarada com permissão só para isso (`allowed-tools: Bash(openspec:*)`). Usar o comando de
  barra é melhor do que texto solto porque a instrução vem inteira, do jeito que a ferramenta espera.
- O agy também dispara a skill sozinho quando o pedido bate com a descrição dela. Mencionar o comando
  é o jeito de garantir.
- Para aprender o que está acontecendo: "me mostra a instrução que você recebeu e explica o que cada
  bloco pede". Por baixo é `openspec instructions <artefato> --change <nome>`.
- Abrir o agy dentro da pasta do projeto (na primeira vez ele pergunta se confio na pasta — aceitar).
- `!` no começo da linha roda comando de terminal sem sair da conversa; `/clear` entre etapas evita
  misturar contexto.
- Comando não aparecendo na lista? `/skills reload` no agy, ou reabrir a sessão: as skills são lidas
  do disco quando ela sobe.

## 2. Antes de começar

```bash
openspec --version      # nesta máquina: 2.1.0 (se não existir: npm install -g @fission-ai/openspec@latest)
openspec init --tools antigravity-cli --language pt-BR --no-animation
openspec doctor
```

- `--tools antigravity-cli` é o que instala os comandos `/openspec-*` no agy. Sem essa flag o init
  abre o seletor interativo de ferramenta, e sem nenhum `--tools` não existe comando de barra.
- `--language pt-BR` faz o `config.yaml` mandar escrever os artefatos em português.
- Escopo das skills: sem `--scope`, elas vão para a máquina (`~/.gemini/config/skills/`) e o
  repositório fica só com `openspec/`. Com `--scope project` viram `.agents/skills/` versionado, que
  aparece no diff do repositório.
- Depois do init, reabrir o agy (ou `/skills reload`) para os comandos aparecerem.

Para aprender, vale habilitar o perfil expandido — ele acrescenta `openspec-new`, `openspec-continue`,
`openspec-ff`, `openspec-verify`, `openspec-bulk-archive` e `openspec-onboard` (mesmo padrão de nome,
logo `/openspec-new`, `/openspec-verify`, ...):

```bash
openspec config profile     # escolher o perfil expandido
openspec update             # aplicar: instala as skills novas
```

O `config.yaml` que nasce no init tem três blocos: `schema` (`spec-driven`), `context` (idioma e
regras gerais do projeto, injetadas nas instruções) e `rules` (regras por artefato). É o primeiro
arquivo que vale ler e ajustar à mão.

## 3. O que a ferramenta cria e como se lê

```
openspec/
├── config.yaml                          # regras da casa
├── specs/<capacidade>/spec.md           # comportamento atual (verdade do sistema)
└── changes/<mudanca>/                   # uma pasta por mudança
    ├── proposal.md                      # por quê e o que muda
    ├── specs/<capacidade>/spec.md       # delta: o que conta como pronto
    ├── design.md                        # decisões técnicas (só quando precisa)
    └── tasks.md                         # checklist, o único lugar que guarda progresso
```

- **spec** = verdade atual. **change** = proposta de mudar; o que ela carrega é um **delta** que só
  chega em `specs/` quando eu mando sincronizar ou arquivar.
- Requisito descreve comportamento, não tarefa, e usa `SHALL` (mantido em inglês), com cenários:

```markdown
### Requirement: CEP obrigatório e normalizado

O cadastro SHALL exigir o CEP e SHALL normalizá-lo para 8 dígitos antes de persistir.

#### Scenario: CEP com hífen

- **WHEN** o CEP enviado tem o formato `00000-000`
- **THEN** o hífen SHALL ser removido e os 8 dígitos usados na consulta
```

- Tipos de delta: `## ADDED Requirements` (novo), `## MODIFIED Requirements` (muda de texto, escrito
  por inteiro e não como diff) e `## REMOVED Requirements` (deixa de existir).
- Cenário que não dá para verificar em teste automatizado não serve.

## 4. O caminho certo, etapa por etapa

Uma conversa por etapa: termino, confiro e só então sigo. Em cada uma, o comando vem primeiro.

### 4.1 Baseline — o comportamento de hoje

Primeiro entender, depois escrever:

```
/openspec-explore
> o que o cadastro de cliente faz hoje, o que está quebrado e o que eu deveria registrar como comportamento atual
```

Depois, a baseline também entra como mudança (é a regra da casa: spec nasce de mudança):

```
/openspec-propose documentar-baseline-do-cadastro: só descrever o comportamento atual de
cadastro-cliente e consulta-cep, com os defeitos de hoje (500 genérico, entidade exposta no JSON,
sem validação e sem paginação). Sem tocar em código.
```

Com os artefatos revisados, o delta vira spec viva:

```
/openspec-sync-specs      # funde o delta em openspec/specs/ sem arquivar
```

Confiro no terminal: `openspec list --specs` e `openspec validate --all --strict`. Leitura minha:
cada requisito bate com o código que existe? Validação limpa garante estrutura, não verdade.

### 4.2 A primeira mudança de verdade

Quem está aprendendo vai bem com um artefato por vez (perfil expandido). O fluxo vira: criar o
esqueleto, ver o que a ferramenta pede, escrever o próximo artefato, repetir.

```
/openspec-new modernizacao-stack-e-api
/openspec-continue
> Spring Boot 4.1.x e Java 25, DTOs no lugar da entidade, validação de entrada, erro padrão
> application/problem+json e paginação. Marque como BREAKING o que muda o contrato dos endpoints.
```

`/openspec-continue` mostra o que está pronto para ser escrito, seguindo as dependências
(`proposal → specs → design → tasks`), e escreve um por vez. Repito até fechar os quatro.

Atalho quando eu já sei o que quero: `/openspec-propose <escopo>` faz tudo de uma vez.

Em qualquer momento, no terminal:

```bash
openspec status --change modernizacao-stack-e-api    # o que já existe e o que falta
openspec show modernizacao-stack-e-api               # ler tudo na ordem
openspec validate --all --strict
```

### 4.3 Revisar antes de aplicar

Nada de código antes disso. Ordem de leitura:

1. `proposal.md` — é o problema certo, no tamanho certo?
2. `specs/` — eu aceitaria esses requisitos como "pronto"?
3. `tasks.md` — cobrem as specs, uma tarefa por sessão de trabalho, com a verificação ao lado da
   implementação?

Corrijo no arquivo (é markdown) ou peço `/openspec-update-change`
("o design ignorou o cache; ajuste e mantenha os artefatos coerentes"). Vale registrar em voz alta o
que eu decidi e o que ficou fora — isso depois vira o texto do commit.

### 4.4 Aplicar

```
/openspec-apply-change
```

Ele identifica a mudança ativa (com mais de uma, pergunta qual), trabalha as tasks na ordem, marca o
`tasks.md` conforme fecha e roda os testes. Deu errado no meio? Corrijo spec/tasks e peço apply de
novo — ele retoma da primeira task aberta.

### 4.5 Verificar e arquivar

```
/openspec-verify        # confere a implementação contra os artefatos (perfil expandido)
/openspec-archive-change
```

Antes de arquivar, no terminal: `./mvnw verify` e `openspec validate --all --strict`. Depois:
`openspec list --specs` confirma que a spec viva foi atualizada. Se eu quiser só fundir o delta e
manter a mudança aberta, é `/openspec-sync-specs` em vez de arquivar.

### As próximas mudanças, na ordem

| # | Mudança | Objetivo |
| --- | --- | --- |
| 1 | `modernizacao-stack-e-api` | stack suportada, DTOs, validação, erro padrão e paginação |
| 2 | `persistencia-postgres-flyway` | Postgres em contêiner com migrações; H2 só em teste |
| 3 | `provedores-cep-e-padroes` | vários provedores de CEP (Strategy/Adapter/Factory), cache e queda controlada |
| 4 | `seguranca-jwt-e-roles` | autenticação por token e autorização por papel |
| 5 | `qualidade-testes-ci-deploy` | testes em três níveis, pipeline, imagem Docker e log/métrica |

Cada uma depende da anterior. Fora de escopo por enquanto: renomear o pacote base e o `artifactId`
(a atribuição ao laboratório de origem fica), permissão fina por endpoint e host de demonstração.

## 5. No terminal, só para conferir

| Comando | Quando eu uso |
| --- | --- |
| `openspec list` / `openspec list --specs` | onde eu parei: mudanças ativas / capacidades |
| `openspec show <mudanca>` | ler proposta, specs e tasks de uma mudança |
| `openspec status --change <mudanca>` | qual artefato falta escrever |
| `openspec validate --all --strict` | antes de aplicar e antes de arquivar |
| `openspec instructions <artefato> --change <nome>` | ver a instrução que o agy recebeu por baixo |
| `openspec doctor` | quando algo parece não ser encontrado |
| `openspec update` | aplicar mudança de perfil / atualizar skills |

Qualquer dúvida de sintaxe: `openspec <comando> --help`. Duas pegadinhas que já me custaram tempo:
`status` exige `--change <nome>` (não aceita nome solto) e `list` sozinho lista mudanças, não specs.

## 6. Combinados que eu não abro mão

- Spec antes do código; um artefato por vez; um assunto por mudança.
- Comando de barra antes de texto solto: a instrução vem completa e no formato que a ferramenta espera.
- Progresso vive só nos checkboxes de `tasks.md`.
- `openspec validate --all --strict` verde antes de aplicar e antes de arquivar.
- Nenhum segredo em arquivo versionado.
- Texto em pt-BR; em inglês só as palavras estruturais (`## ADDED Requirements`, `### Requirement`,
  `SHALL`, `WHEN`/`THEN`).

## 7. Onde eu estou agora

- Branch de estudo: `estudo/openspec-sdd-do-zero`, com a estrutura antiga removida.
- Cópia da estrutura antiga e o ROADMAP anterior:
  `../lab-padroes-projeto-spring.openspec-backup-20261119/` (fora do repositório).
- Próximo comando, meu: `openspec init --tools antigravity-cli --language pt-BR --no-animation`.
