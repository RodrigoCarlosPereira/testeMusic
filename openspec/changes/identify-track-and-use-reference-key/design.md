# Design

## Contexto

O app captura PCM e estima tonalidade continuamente em `AndroidAudioCapture` / `RollingAudioKeyAnalyzer`, com Essentia/JNI. Não há permissão de rede nem backend. A decisão do usuário é manter toda a distribuição no APK, sem serviço próprio, permitindo chamadas online a APIs existentes.

## Decisões

### Reconhecimento online com ShazamKit Android

Integrar o SDK oficial ShazamKit para Android. O SDK cria a assinatura no dispositivo e consulta o catálogo Shazam online para encontrar gravações conhecidas. O reconhecimento precisa de internet e credencial/token de desenvolvedor Apple Music; o token de desenvolvedor tem validade limitada (máximo de seis meses), então a renovação precisa ser documentada. A credencial incluída no APK pode ser extraída; nunca incluir a chave privada usada para assinar tokens. A integração deve suportar falha de token/limite sem interromper Essentia.

ShazamKit foi escolhido sobre ACRCloud direto porque não exige colocar um segredo de assinatura ACRCloud no APK. ACRCloud aceita fingerprints, mas seu fluxo de autenticação requer access key/secret ([documentação](https://docs.acrcloud.com/reference/identification-api/identification-api)). AudD envia clipe de áudio, o que não atende à regra de manter áudio bruto no aparelho ([documentação](https://docs.audd.io/)). AcoustID/Chromaprint é aberto, mas orientado a gravações originais completas e menos adequado ao som ambiente ruidoso de palco ([FAQ](https://acoustid.org/faq)).

### Consultar tonalidade sem backend

Após identificar título e artista, consultar diretamente a API GetSongBPM/GetSongKEY ([documentação](https://getsongkey.com/api)). O provedor declara a API gratuita, requer cadastro/chave e exige link para GetSongBPM no app ou na página da loja; publica limite de 3.000 chamadas por hora. ShazamKit não retorna tom musical. A integração deve encapsular o provedor, validar título/artista/versão e normalizar tom e modo. Não presumir que qualquer chave retornada é correta: o catálogo curado por gravação tem precedência e inclui Blackbird (Alter Bridge) em Fá♯ menor, conforme definido pelo usuário.

A chave da API tonal distribuída no APK é recuperável por engenharia reversa; assumir que pode ser copiada e usada por terceiros. Não embutir chave privada ou administrativa. Respeitar a atribuição e a cota publicada; em caso de abuso, limite ou revogação, manter o fallback local. Nunca criar proxy/backend como solução implícita.

### Uma sessão, dois resultados

Essentia começa a estimar assim que a pessoa inicia a escuta. Em paralelo, ShazamKit tenta identificar periodicamente; ao obter identidade estável, a camada tonal consulta a fonte configurada. Uma referência validada passa ao destaque principal e a análise local continua em segundo plano. Ausência de rede, faixa ou referência tonal mantém a estimativa local sem reiniciar a captura.

### Privacidade e interação

Declarar `INTERNET` e informar na interface que identificação online está ativa. Enviar apenas as assinaturas geradas pelo SDK e metadados indispensáveis à consulta tonal; o buffer PCM não sai do aparelho e não é persistido. Não iniciar gravação sem ação explícita.

## Riscos e respostas

- Ruído/trecho curto pode impedir reconhecimento: continuar exibindo o tom local.
- Correspondência pode indicar versão diferente: validar metadados e preferir referências curadas por gravação.
- A chave API tonal pode ser extraída e usada por terceiros: limitar consultas, respeitar as condições do provedor e manter fallback local.
- Tokens expiram e APIs mudam: isolar adaptadores, tratar erros e manter o app funcional offline.
- Bases divergem: exibir fonte do tom e priorizar referência verificada.

## Migração

Adicionar integração Android e permissão de internet; manter análise local inalterada como caminho de fallback. Configurar token público/restrito conforme documentação do provedor sem adicionar chave privada ao APK/repositório. Validar em aparelho com internet e em modo avião.

## Questões em aberto

Nenhuma decisão pendente sobre a fonte de tonalidade: usar GetSongBPM/GetSongKEY diretamente, com a atribuição exigida. A chave deve ser fornecida na configuração de build sem adicionar segredos ao repositório. Não há backend próprio nesta proposta.
