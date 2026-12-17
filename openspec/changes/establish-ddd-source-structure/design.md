# Design

## Context

O repositório foi inicializado sem código, documentação de produto ou escolha de stack. Consulte [proposal.md](proposal.md) para a motivação e [specs/project-architecture/spec.md](specs/project-architecture/spec.md) para os requisitos arquiteturais.

## Goals / Non-Goals

**Goals:**
- Criar uma raiz de código-fonte estável e uma estrutura que facilite encontrar os módulos de domínio.
- Preservar as regras de negócio de dependências externas.
- Permitir que módulos cresçam sem exigir camadas vazias quando uma responsabilidade ainda não existir.

**Non-Goals:**
- Escolher linguagem, framework, banco de dados ou estilo de interface.
- Definir bounded contexts de negócio sem requisitos de produto.
- Criar um módulo compartilhado, serviços ou APIs antes de haver necessidades concretas.

## Decisions

### Organizar por contexto de domínio e depois por camada

Quando os contextos forem conhecidos, cada módulo ficará sob `src/<contexto>/`, com `Domain/`, `Application/`, `Infrastructure/` e `Presentation/` criadas conforme as respectivas responsabilidades aparecerem. Isso mantém coeso o código que muda pelo mesmo motivo e evita concentrar toda a aplicação em pastas globais como `src/Services` ou `src/Models`.

Alternativa considerada: separar toda a aplicação primeiro por camada (`src/Domain`, `src/Application` etc.). Essa estrutura pode dispersar um contexto por vários diretórios e torna mais difícil preservar seus limites; por isso, a organização por módulo precede as camadas.

### Manter o domínio independente de tecnologia

`Domain` contém conceitos e regras de negócio. `Application` coordena casos de uso e depende de abstrações internas. `Infrastructure` implementa integrações e persistência. `Presentation` recebe e apresenta interações externas. Dependências concretas apontam para dentro; o domínio não importa componentes de infraestrutura ou apresentação.

Alternativa considerada: permitir que o domínio importe diretamente bibliotecas de persistência ou interface por conveniência. Essa escolha aumenta o acoplamento e dificulta trocar tecnologias sem alterar regras de negócio.

### Adiar decisões de contexto e compartilhamento

Não serão inventados módulos como `music`, `catalog` ou `users` apenas a partir do nome da pasta do projeto. Um contexto e sua linguagem ubíqua serão definidos quando os requisitos de produto existirem. Conceitos permanecem no módulo proprietário; compartilhamento explícito só será criado quando mais de um contexto realmente compartilhar o mesmo conceito.

Alternativa considerada: criar um `Shared`/`Common` global inicial. Sem domínio conhecido, esse diretório incentiva dependências e abstrações especulativas.

## Risks / Trade-offs

- [Contextos de domínio ainda desconhecidos] → A estrutura define somente a forma dos módulos; a primeira mudança de produto deverá nomear contextos e responsabilidades.
- [Camadas podem parecer mais pesadas em módulos pequenos] → Criar somente as camadas necessárias, conforme os requisitos.
- [Nome `src/` pressupõe uma convenção de diretório comum] → Manter a raiz independente de linguagem; revisar apenas se a stack escolhida exigir outra convenção.

## Migration Plan

1. Criar a raiz `src/` e registrar a orientação arquitetural no repositório.
2. Adicionar módulos e camadas somente quando forem definidos por requisitos aprovados.
3. Não há migração de dados nem rollback técnico; a estrutura inicial pode ser ajustada em uma mudança OpenSpec posterior se a stack exigir.

## Open Questions

- Qual é o objetivo principal do produto e quais são seus primeiros fluxos de negócio? Essa resposta será necessária antes de definir bounded contexts e iniciar a implementação funcional.
