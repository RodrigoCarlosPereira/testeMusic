# Spec Delta

## Purpose

Permitir que a pessoa descubra a tonalidade e o modo de uma música próxima ao celular por meio de análise contínua do microfone, com controle explícito da escuta e processamento local.

## ADDED Requirements

### Requirement: Escuta iniciada e encerrada pela pessoa
O app SHALL capturar áudio pelo microfone somente depois de uma ação explícita para iniciar a análise e SHALL encerrar a captura quando a pessoa parar a sessão ou sair do app.

#### Scenario: Iniciar uma sessão com permissão concedida
- **GIVEN** a pessoa concedeu permissão de microfone
- **WHEN** ela inicia a análise
- **THEN** o app começa a capturar o áudio ambiente e indica visualmente que está escutando

#### Scenario: Encerrar uma sessão
- **GIVEN** o app está escutando
- **WHEN** a pessoa encerra a análise ou sai do app
- **THEN** o app interrompe a captura e libera o microfone

#### Scenario: Permissão negada
- **GIVEN** a permissão de microfone não foi concedida
- **WHEN** a pessoa tenta iniciar a análise
- **THEN** o app não captura áudio e explica como conceder a permissão

### Requirement: Tonalidade atualizada continuamente
Durante uma sessão ativa com música audível, o app SHALL estimar continuamente a nota tônica e o modo maior ou menor a partir de uma janela móvel do áudio, atualizar o resultado pelo menos uma vez por segundo e apresentar um primeiro candidato em até dois segundos depois de identificar ao menos três classes de nota distintas.

#### Scenario: Música permanece audível
- **GIVEN** uma sessão ativa recebe música em volume suficiente para análise
- **WHEN** novos blocos de áudio são capturados
- **THEN** o app recalcula e atualiza o candidato de tonalidade e modo ao menos uma vez por segundo sem exigir que a pessoa pare ou envie uma gravação

#### Scenario: Pessoa começa a cantar uma música
- **GIVEN** a sessão está ativa antes do início do canto
- **WHEN** o áudio contém ao menos três classes de nota distintas
- **THEN** o app apresenta um candidato em até dois segundos e indica se ainda é preliminar ou se já está estável

#### Scenario: Música muda durante a sessão
- **GIVEN** o app apresenta uma estimativa enquanto continua escutando
- **WHEN** a tonalidade predominante do áudio muda e a nova estimativa se torna estável
- **THEN** o resultado exibido acompanha a nova estimativa durante a mesma sessão

#### Scenario: Acorde local não substitui imediatamente a hipótese atual
- **GIVEN** o app já apresenta um candidato de tonalidade
- **WHEN** janelas consecutivas sugerem tonalidades diferentes em uma progressão harmônica
- **THEN** o app agrega evidências de até um minuto de análises e mantém o candidato até que uma alternativa reúna consenso dominante
- **AND** marca como preliminar uma estimativa sem histórico suficiente ou consenso dominante
- **AND** combina evidências das tonalidades maior e menor relativas, que compartilham a mesma coleção de notas

### Requirement: Resultado comunica qualidade da estimativa
O app SHALL apresentar a tonalidade e o modo estimados junto da força tonal do perfil e do consenso temporal entre análises recentes, quando houver histórico suficiente. SHALL distinguir um candidato preliminar de uma estimativa estável e SHALL NOT apresentar a força do perfil como probabilidade de acerto.

#### Scenario: Estimativa com consenso temporal
- **GIVEN** o áudio contém sinal musical suficiente e análises recentes concordam
- **WHEN** a análise produz uma tonalidade
- **THEN** o app mostra a nota tônica, o modo maior ou menor, o consenso temporal e a força tonal do perfil

#### Scenario: Silêncio ou sinal insuficiente
- **GIVEN** uma sessão está ativa
- **WHEN** há silêncio, fala, ruído ou música insuficiente para determinar a tonalidade
- **THEN** o app mostra que está analisando ou que ainda não há uma estimativa confiável

### Requirement: Áudio permanece no dispositivo
O app SHALL processar o áudio capturado no dispositivo e SHALL NOT gravar amostras de áudio em armazenamento persistente nem enviá-las pela rede.

#### Scenario: Processamento durante uma sessão
- **GIVEN** o app está analisando áudio ambiente
- **WHEN** blocos de áudio são usados para calcular a tonalidade
- **THEN** os blocos permanecem apenas em memória durante o processamento e não são persistidos nem transmitidos

### Requirement: Interrupções de captura são informadas
O app SHALL informar quando não puder continuar recebendo áudio do microfone e SHALL parar de atualizar a estimativa até a captura ser retomada.

#### Scenario: Outra atividade interrompe o microfone
- **GIVEN** uma sessão de análise está ativa
- **WHEN** uma chamada, permissão revogada ou outra atividade do sistema interrompe a entrada de áudio
- **THEN** o app informa a interrupção e não exibe estimativas novas como se a análise continuasse

### Requirement: Resultado pode ser consultado durante uma performance
O app SHALL manter o candidato de tonalidade em destaque e o estado da análise legíveis de relance na mesma tela durante a sessão.

#### Scenario: Músico consulta o tom enquanto acompanha alguém
- **GIVEN** a sessão de análise está ativa durante uma performance
- **WHEN** o músico olha para a tela
- **THEN** a nota candidata e seu estado de confiança podem ser identificados rapidamente sem navegar para outra tela

### Requirement: Interface segue a referência visual glassmorphism
A tela única SHALL usar fundo neutro claro, um painel principal translúcido com cantos arredondados, tipografia escura de alto contraste e laranja como acento para captura e visualização do sinal.

#### Scenario: Sessão de análise em andamento
- **GIVEN** a tela mostra uma sessão de análise ativa
- **WHEN** a pessoa consulta o resultado
- **THEN** a tonalidade permanece como elemento visual dominante, com estado ao vivo e uma visualização simples do sinal em segundo plano, sem cartões aninhados competindo com o resultado

#### Scenario: Legibilidade em consulta rápida
- **GIVEN** a tela está sendo usada durante uma performance
- **WHEN** o resultado é exibido sobre o painel translúcido
- **THEN** texto, nota musical e controle de escuta mantêm contraste e tamanho suficientes para leitura imediata
