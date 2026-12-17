# Tom ao Vivo

Aplicativo Android para músicos que querem descobrir em tempo real a tonalidade da música que está tocando. O app estima o tom localmente a partir do microfone e tem como objetivo complementar essa análise com identificação da gravação e uma tonalidade de referência.

## Estado do projeto

O projeto está em desenvolvimento. As especificações e decisões de produto estão em [`openspec/`](openspec/); o código Android está em [`src/app/`](src/app/).

## Créditos de dados de tonalidade

Quando a integração com a API estiver ativa, os dados de tonalidade serão consultados em [GetSongBPM](https://getsongbpm.com/), conforme a exigência de atribuição do serviço. A disponibilidade pode depender de conexão com a internet e de uma chave de API válida.

## Construção

Requer Android SDK configurado. No Windows, execute `gradlew.bat :app:assembleDebug`.

## Privacidade

A análise tonal atual é feita no dispositivo. A identificação online de músicas está especificada como recurso futuro; consulte as especificações para o comportamento planejado e os dados que poderão ser enviados aos provedores.
