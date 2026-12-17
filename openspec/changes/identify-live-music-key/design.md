# Design

## Context

O repositório ainda não contém aplicativo nem stack Android. A mudança anterior `establish-ddd-source-structure` propõe a raiz `src/` e os limites DDD. Consulte [proposal.md](proposal.md) e [specs/live-key-detection/spec.md](specs/live-key-detection/spec.md) para motivação e comportamento esperado.

## Goals / Non-Goals

**Goals:**
- Dar suporte a uma sessão única de análise que funcione para estudo e acompanhamento musical ao vivo.
- Exibir uma hipótese rapidamente, mas deixar explícita a diferença entre estimativa preliminar e estável.
- Capturar e analisar áudio localmente apenas enquanto a pessoa iniciou e mantém a sessão em primeiro plano.
- Separar regras da análise, ciclo de vida Android e apresentação segundo a arquitetura DDD proposta.

**Non-Goals:**
- Reconhecer o nome da música, acordes, partitura ou letra.
- Capturar áudio interno de outros aplicativos ou manter escuta em segundo plano.
- Gravar, exportar ou transmitir áudio.
- Expor um modo de estudo e outro modo de palco como fluxos separados.

## Decisions

### App Android nativo com Kotlin e uma tela Compose

O app será um projeto Android nativo. A apresentação usará uma única tela: controle de iniciar/parar, indicador de escuta, candidato de tonalidade em destaque, modo maior/menor e estado de confiança. A mesma tela atende quem estuda a música e quem precisa olhar rapidamente para o resultado enquanto acompanha um cantor.

Da imagem de referência, extraio: fundo cinza-claro suave; superfícies quase brancas com cantos amplos e arredondados; bastante espaço livre; texto preto sem serifa; um número principal grande como foco; traços e gráficos finos em laranja; e controles simples. Para o app musical, a nota tonal ocupa o lugar do grande valor numérico, o estado de escuta e a confiança ficam como apoio, uma faixa cromática/waveform laranja mostra que o áudio continua sendo analisado e o controle principal de escuta fica fácil de tocar. O glassmorphism será discreto — uma superfície leitosa translúcida e leve profundidade — sem pilhas de painéis dentro de painéis. O contraste do texto precisa continuar alto sobre a superfície.

Alternativa considerada: criar modos distintos de estudo e performance. Isso duplica controles e estados sem necessidade; uma tela única já pode ser consultada continuamente e priorizar leitura rápida.

### Organizar o app sob `src/` por responsabilidade DDD

O módulo Android ficará sob `src/app/`, com o código Kotlin em `src/app/src/main/kotlin/<namespace>/livekeydetection/` separado nos pacotes `domain`, `application`, `infrastructure` e `presentation`. O domínio representa estimativas, confiança e estabilidade sem depender do Android. A aplicação coordena sessão, fluxo de áudio e atualizações; infraestrutura contém captura Android e motor de análise; apresentação contém UI e permissões. Esse formato preserva a raiz `src/` solicitada e segue a mudança DDD do projeto.

Alternativa considerada: concentrar todo o código no módulo `app` sem separação por responsabilidade. Para um app que cruza áudio nativo, permissões, estimativa musical e UI, isso acoplaria regras da análise ao ciclo de vida Android e dificultaria trocar o motor.

### Capturar apenas com sessão visível e explícita

A camada Android solicitará `RECORD_AUDIO` no momento de iniciar uma análise e usará `AudioRecord` enquanto a tela do app estiver em primeiro plano. Ao parar, sair do app ou perder a capacidade de capturar áudio, a sessão fecha e libera o microfone. O app não declara um serviço de captura em segundo plano. A plataforma exige permissão de microfone e restringe a captura em segundo plano; a tela visível e a ação explícita mantêm o ciclo de vida simples e claro para músicos. Consulte [Android: compartilhamento de entrada de áudio](https://developer.android.com/media/platform/sharing-audio-input) e [Android: captura de mídia](https://developer.android.com/media/platform/mediarecorder).

Alternativa considerada: serviço em primeiro plano para escuta fora da tela. Isso amplia permissões e notificações, não é necessário para os dois usos solicitados e aumenta o risco de captura sem visibilidade imediata.

### Usar Essentia no dispositivo com janela móvel de análise

O motor usará Essentia em build leve para Android, ligado ao app por uma pequena ponte JNI. A captura fornecerá blocos PCM ao pipeline tonal de HPCP/Key. A aplicação mantém em memória uma janela móvel curta de perfis cromáticos e recalcula a tonalidade em intervalos de um segundo; o histórico da sessão não cresce sem limite. O candidato inicial é marcado como preliminar até o indicador de força/confiança ficar estável. A documentação descreve o algoritmo `KeyExtractor` e o modo streaming, incluindo entrada por ring buffer, além da compilação leve para Android ([KeyExtractor](https://essentia.upf.edu/reference/std_KeyExtractor.html), [modo em tempo real](https://essentia.upf.edu/FAQ.html), [build Android](https://essentia.upf.edu/installing.html)).

Alternativa considerada: `libKeyFinder`. É uma biblioteca C++ de tonalidade com licença GPL-3.0 ou posterior, mas seu uso padrão é mais alinhado a analisar áudio completo; a implementação por janela móvel exigiria trabalho adicional para este fluxo ([documentação](https://mixxxdj.github.io/libkeyfinder/)). TarsosDSP oferece processamento e detecção de pitch em Java/Android, mas não fornece por si só a análise de tonalidade polifônica necessária aqui ([repositório](https://github.com/JorenSix/TarsosDSP)).

**Premissa de licença:** Essentia é AGPLv3 e também possui alternativa proprietária sob consulta. Esta proposta assume que o aplicativo será distribuído como software livre sob licença compatível com AGPLv3. Se a distribuição precisar ser proprietária, o motor deverá ser substituído ou licenciado comercialmente. Consulte a [licença e documentação do Essentia](https://essentia.upf.edu/documentation.html).

### Distinguir hipótese rápida de resultado estável

O estimador mantém uma janela rolante de áudio/perfis recentes e compara a evidência tonal com perfis de tonalidade. Ao detectar três classes de nota distintas, pode exibir o melhor candidato em até dois segundos; a confiança e a estabilidade são mostradas separadamente para que uma frase curta cantada não pareça uma confirmação absoluta. Atualizações posteriores substituem o candidato se a evidência mudar. O app não tenta inferir uma tonalidade conclusiva a partir de uma única nota.

Alternativa considerada: esperar a música inteira para mostrar um tom definitivo. Isso não atende a necessidade de acompanhar alguém que acabou de começar a cantar.

## Risks / Trade-offs

- [Uma melodia curta pode caber em várias tonalidades] → Mostrar candidato preliminar e confiança baixa até haver mais evidência harmônica ou melódica.
- [Ruído, distância e reverberação podem degradar a análise] → Usar janelas móveis e indicador de sinal insuficiente; medir latência e estabilidade com gravações controladas e testes em aparelhos reais.
- [Integração C++/JNI aumenta o custo de build e suporte a ABIs] → Manter a ponte JNI pequena, fixar as arquiteturas suportadas e automatizar a validação do build Android.
- [AGPLv3 impõe condições à distribuição do app] → Preservar avisos de licença e manter o app sob licença compatível; rever o motor antes de qualquer distribuição proprietária.
- [Essentia acumula PCP no modo `Key` streaming] → Manter o buffer deslizante na camada da aplicação e invocar a análise em cada janela atual, evitando um acumulador que represente a sessão inteira.
- [Microfone pode ser ocupado por chamada ou outro app] → Tratar interrupção do `AudioRecord`, atualizar o estado visível e não manter uma tonalidade antiga como resultado atual.

## Migration Plan

1. Aplicar primeiro a mudança `establish-ddd-source-structure` para estabelecer a raiz `src/`.
2. Criar o esqueleto Android e a separação DDD descrita acima.
3. Implementar e avaliar o pipeline local em áudio polifônico e em voz cantada, incluindo medições de tempo até a primeira hipótese e atualização contínua.
4. Integrar permissões, estado de captura e tela única; validar captura em dispositivos Android reais.

Não há dados persistidos ou serviço remoto para migrar. Reverter consiste em remover o módulo Android e os arquivos da ponte nativa.
