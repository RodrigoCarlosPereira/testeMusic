# Proposta: identificar música e usar tom de referência

## Problema

A análise tonal local pode oscilar ou divergir do tom conhecido da gravação. Uma identificação confiável da música permite mostrar um tom de referência catalogado, mantendo a análise em tempo real como alternativa quando a música ou seu tom não forem encontrados.

## Mudança

- Identificar gravações conhecidas durante a escuta usando ShazamKit para Android, com geração local de assinatura e consulta ao catálogo online da Apple.
- Consultar a API gratuita GetSongBPM/GetSongKEY usando os metadados da faixa reconhecida; validar artista e versão e incluir o link obrigatório ao serviço no app ou na página da loja.
- Executar as consultas diretamente do APK, sem backend próprio, e manter Essentia ativo como fallback contínuo.
- Nunca enviar nem persistir áudio PCM. Informar que o recurso de identificação requer internet e envia uma assinatura derivada e metadados mínimos a provedores externos.
- Incluir referência curada para “Blackbird”, Alter Bridge, em Fá♯ menor.

## Fora de escopo

- Identificar qualquer música sem conexão ou fora do catálogo do serviço.
- Reconhecer covers, cantarolar ou identificar uma faixa sem correspondência confiável.
- Instalar, hospedar ou operar servidor, gateway ou aplicativo auxiliar.

## Impacto

O app passa a declarar acesso à internet e integra SDK/API de reconhecimento e tonalidade. A API GetSongBPM declara uso gratuito, exige chave e atribuição e limita chamadas a 3.000 por hora. A chave distribuída no APK pode ser extraída; não incluir chaves privadas e tratar limites/expiração com fallback local. ShazamKit identifica a gravação, mas não fornece tonalidade; a consulta tonal é separada. O app continua útil sem rede.
