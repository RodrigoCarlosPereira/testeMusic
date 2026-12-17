# Proposal

## Why

O projeto está vazio e precisa de uma estrutura inicial que permita evoluir com Domain-Driven Design sem misturar regras de negócio com detalhes técnicos. Definir agora a organização de `src/` e suas dependências cria uma base revisável em OpenSpec antes de qualquer implementação.

## What Changes

- Definir `src/` como raiz do código da aplicação.
- Definir uma organização por módulos de domínio, com camadas `Domain`, `Application`, `Infrastructure` e `Presentation` quando aplicáveis.
- Registrar limites de dependência entre as camadas e a orientação para evitar um módulo compartilhado prematuro.
- Manter linguagem, framework, banco de dados e contextos de negócio em aberto até serem especificados.

## Capabilities

### New Capabilities
- `project-architecture`: Regras estruturais para a organização do código-fonte e os limites arquiteturais DDD.

### Modified Capabilities
- Nenhuma.

## Impact

- Diretório planejado: `src/`.
- Código da aplicação ainda inexistente; esta mudança estabelece os requisitos que orientarão sua criação.
- Sem APIs, dependências ou tecnologias escolhidas nesta etapa.
