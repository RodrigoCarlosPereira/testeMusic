# Tasks

## 1. Projeto Android e estrutura DDD

- [x] 1.1 Criar o módulo Android nativo sob `src/app/` e os pacotes DDD para `livekeydetection`; verificar que `./gradlew assembleDebug` produz um APK de depuração.
- [x] 1.2 Configurar o build nativo do Essentia e a ponte JNI no módulo; verificar a compilação para cada ABI Android suportada e documentar as licenças incluídas.

## 2. Captura de áudio

- [x] 2.1 Implementar solicitação contextual de `RECORD_AUDIO` e início/parada explícitos da sessão em primeiro plano; verificar em dispositivo Android que permissão negada bloqueia captura e que parar libera o microfone.
- [x] 2.2 Tratar perda ou interrupção do microfone e encerrar a sessão quando o app sair de primeiro plano; verificar que a tela informa a interrupção e para de atualizar o resultado.

## 3. Estimativa contínua de tonalidade

- [ ] 3.1 Implementar pipeline local de perfis cromáticos e tonalidade sobre janela móvel de áudio; verificar com arquivos de referência abertos que nota tônica, modo maior/menor e sinal insuficiente são diferenciados.
- [ ] 3.2 Atualizar a análise enquanto a captura continua e estabilizar hipóteses com a confiança do motor; medir que um candidato aparece em até dois segundos após três classes de nota distintas e que o resultado atualiza pelo menos uma vez por segundo em dispositivo real.

## 4. Tela e privacidade

- [x] 4.1 Implementar uma única tela glassmorphism baseada na referência: fundo neutro claro, painel translúcido arredondado, tonalidade grande, waveform/croma laranja e controle simples; verificar contraste e leitura rápida no uso de palco.
- [x] 4.2 Confirmar que o áudio fica apenas em memória, sem gravação persistente ou transmissão; verificar manifesto, permissões e caminhos de armazenamento/rede do app.

## 5. Validação integrada

- [ ] 5.1 Percorrer estudo com faixa reproduzida e acompanhamento de voz cantada em um dispositivo real; comparar o resultado com as tonalidades conhecidas e registrar limitações de ruído, duração e confiança antes de distribuir o APK.

## Workflow follow-up

- Antes de aplicar esta mudança, aplicar `establish-ddd-source-structure` para estabelecer e revisar a raiz arquitetural `src/`.
- Arquivar esta mudança depois de implementar e verificar as tarefas.
