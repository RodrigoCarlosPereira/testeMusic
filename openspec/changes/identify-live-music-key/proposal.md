# Proposal

## Why

Um único fluxo de análise contínua atende tanto músicos em estudo quanto músicos ao vivo que precisam acompanhar alguém que começou a cantar. O app apresenta hipóteses rapidamente e sinaliza quando ainda não há contexto musical suficiente para confirmar a tonalidade, sem separar os usos em modos diferentes.

## What Changes

- Criar um app Android nativo para iniciar e encerrar uma sessão de análise pelo microfone.
- Estimar tom e modo musical continuamente a partir do áudio ambiente e atualizar o resultado durante a sessão.
- Mostrar o estado da captura, a tonalidade estimada, sua confiança e quando a estimativa ainda for preliminar.
- Manter uma única tela de resultado, legível para consulta rápida durante uma performance e útil para acompanhar a análise durante o estudo, com estética glassmorphism baseada na imagem de referência.
- Processar áudio no dispositivo, sem gravar amostras nem enviá-las pela rede.
- Tratar permissões, ausência de sinal musical e interrupções do microfone com mensagens claras.

## Capabilities

### New Capabilities
- `live-key-detection`: Captura de áudio iniciada pelo usuário e identificação contínua da tonalidade musical em tempo real.

### Modified Capabilities
- Nenhuma.

## Impact

- Novo aplicativo Android nativo e código sob `src/`, seguindo a mudança arquitetural DDD já proposta para o projeto.
- Uso do microfone do dispositivo, permissão `RECORD_AUDIO` e processamento de sinal local.
- Avaliação de Essentia em modo leve/streaming como mecanismo de análise; dependência AGPLv3 com suporte parcial a Android.
- Nenhum endpoint de rede ou serviço de gravação.
