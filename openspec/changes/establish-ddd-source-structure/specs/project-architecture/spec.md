# Spec Delta

## Purpose

Define uma estrutura de código-fonte baseada em módulos de domínio e limites explícitos entre camadas, para que o projeto possa crescer sem acoplar regras de negócio a tecnologias externas.

## ADDED Requirements

### Requirement: Código da aplicação reside em `src/`
O projeto SHALL manter o código-fonte da aplicação sob o diretório raiz `src/`.

#### Scenario: Novo código da aplicação
- **WHEN** um componente da aplicação é criado
- **THEN** seus arquivos ficam dentro de `src/`

### Requirement: Módulos são organizados por contexto de domínio
O projeto SHALL agrupar o código por módulo de domínio, com as camadas `Domain`, `Application`, `Infrastructure` e `Presentation` separadas quando o módulo precisar de cada responsabilidade.

#### Scenario: Um novo contexto de negócio é introduzido
- **WHEN** um novo módulo de domínio é adicionado
- **THEN** seu código fica em um diretório próprio sob `src/` e suas responsabilidades de domínio, aplicação, infraestrutura e apresentação não são misturadas

### Requirement: Dependências seguem para o núcleo do domínio
As regras do domínio SHALL permanecer independentes de frameworks, bancos de dados, interfaces e serviços externos; detalhes externos SHALL depender de contratos definidos em camadas internas.

#### Scenario: Uma integração externa é adicionada
- **WHEN** o sistema conecta um módulo de domínio a um serviço ou tecnologia externa
- **THEN** a dependência externa é isolada na infraestrutura e não torna o domínio dependente dela

### Requirement: Código compartilhado tem justificativa de domínio
O projeto SHALL manter conceitos de domínio dentro do módulo que os possui e SHALL criar um módulo compartilhado somente quando houver um conceito realmente compartilhado entre contextos.

#### Scenario: Um conceito parece útil para vários módulos
- **WHEN** um conceito é considerado para compartilhamento
- **THEN** ele permanece no módulo proprietário até que os contextos e a linguagem comum confirmem que é compartilhado
