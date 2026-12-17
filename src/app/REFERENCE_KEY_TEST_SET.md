# Seleção de faixas de referência para tonalidade

Pasta de origem informada pelo usuário: `D:\musicas 2025\` (98 arquivos MP3). Esta seleção representativa usa gravações identificadas pelos metadados/nomes dos arquivos e combina estilos e tonalidades diferentes. Os arquivos de áudio não são copiados para o repositório.

## Resultados

“Referência publicada” resume fontes públicas para a gravação ou composição indicada. “Estimativa local” é uma análise offline da faixa completa com Essentia.js 0.1.3 (Essentia 2.1-beta6-dev), decodificada para mono, 44,1 kHz. Não é uma medição do binário Android nativo nem uma validação em microfone.

| Arquivo (álbum) | Referência publicada | Estimativa local | Força |
|---|---|---|---:|
| The Beatles — `Let It Be - Remastered 2009.mp3` (Let It Be (Remastered)) | Dó maior ([partitura, tom original C](https://amateurmusic.org/info/wp-content/uploads/songcircle/peace-and-freedom-2025-nov/Let-It-Be.pdf)) | Dó maior | 0,958 |
| Linkin Park — `Numb.mp3` (Meteora) | Fá♯ menor ([Shire Studios](https://sing.shirestudios.studio/how-to-sing/numb-linkin-park)) | Fá♯ menor | 0,853 |
| Creed — `Higher.mp3` (Human Clay) | Ré maior ([GTR Institute](https://gtr.institute/songs/creed/higher)) | Ré maior | 0,949 |
| Creed — `With Arms Wide Open.mp3` (Human Clay) | Dó maior ([GTR Institute](https://gtr.institute/songs/creed/with-arms-wide-open)) | Dó maior | 0,908 |
| Angra — `Carry On.mp3` (Angels Cry) | Sol♯ menor em análise da gravação ([Chordify](https://chordify.net/chords/angra-songs/carry-on-chords)); há fonte divergente que indica Ré♭ menor ([SongData](https://songdata.io/track/6aOZrQetoTW7XnFBjsnyXF/Carry-On-by-ANGRA)) | Lá♭ menor (equivalente enarmônico de Sol♯ menor) | 0,919 |
| Green Day — `Basket Case.mp3` (Dookie) | Mi♭ maior ([GTR Institute](https://gtr.institute/songs/green-day/basket-case)) | Mi♭ maior | 0,921 |
| Green Day — `When I Come Around.mp3` (Dookie) | Fá♯ maior ([GTR Institute](https://gtr.institute/songs/green-day/when-i-come-around)); também grafado Sol♭ maior, enarmônico equivalente | Fá♯ maior | 0,897 |
| RADWIMPS — `Sparkle - Original Version.mp3` (Human Bloom) | Si maior ([SongData, versão original](https://songdata.io/track/1HNvADmPBGAExeyIHkcJtd/Sparkle-Original-Version-by-RADWIMPS)) | Si maior | 0,888 |
| Aimyon — `Marigold.mp3` (Momentary Sixth Sense) | Ré maior ([KhmerChords](https://www.khmerchords.com/en/aimyon-/marigold/piano); cifra em Dó com capo 2 soa em Ré) | Ré maior | 0,933 |
| Spitz — `チェリー.mp3` (“Cherry”, Indigo Chiheisen) | Dó maior ([artigo acadêmico no J-STAGE](https://www.jstage.jst.go.jp/article/jjomep/5/1/5_66/_pdf/-char/ja)) | Dó maior | 0,920 |

## Como interpretar

- A estimativa local corresponde à análise do arquivo inteiro. Em áudio ao vivo, introduções, mudanças harmônicas, ruído e instrumentação podem produzir candidatos diferentes ou instáveis.
- A força é a saída do estimador, não uma probabilidade calibrada de acerto.
- Sol♯ menor e Lá♭ menor nomeiam a mesma altura/escala em temperamento igual. Quando fontes discordam sobre “Carry On”, a comparação deve considerar que algumas páginas identificam trechos, arranjos ou versões diferentes; confirme a edição exata antes de usá-la como gabarito rígido.
- Para a bateria de testes, as outras nove faixas são referências mais diretas. Mantenha “Carry On” como caso de divergência/robustez até uma conferência musical independente da gravação específica.
- Os parâmetros do ensaio foram: perfil `bgate`, janela de 4096 amostras, hop de 4096, HPCP 12 bins, 25–3500 Hz, afinação 440 Hz, amostragem 44,1 kHz e análise integral de cada arquivo.

## Uso na validação Android

Em teste ao vivo no Samsung SM-S931B, “Higher” foi identificada corretamente como Ré maior. Em teste adicional, “Don’t Stop Dancing”, do Creed, apareceu como Sol maior; o usuário confirmou que a tonalidade estava correta. A captura do reteste mais recente mostrava Sol maior preliminar, consenso de 56% e força tonal de 79%.

“With Arms Wide Open” alternou entre Dó, Sol e Ré, e uma captura mostrou Sol maior com força tonal de 77%. Os resultados seguiam acordes/trechos locais e a trava de três repetições não bastou.

Para investigar, rodei Essentia.js em janelas de 8 segundos da gravação completa de “With Arms Wide Open”, deslocadas a cada 2 segundos. As previsões locais alternaram entre Dó maior, Sol maior, Lá menor e outras tonalidades. Uma agregação ponderada das últimas 10 previsões deu Dó maior como candidato predominante na maior parte da gravação (98 janelas contra 21 de Lá menor e 13 de Sol maior). Isso motivou a mudança para consenso temporal ponderado entre até 12 previsões recentes; o app só troca o candidato se o novo reunir pelo menos 60% do peso após seis previsões. O primeiro candidato ainda aparece como preliminar.

A interface agora chama o valor do `KeyExtractor` de “força tonal”. A documentação do Essentia o descreve como força/correlação do perfil de tonalidade, não como probabilidade de acerto ([Key](https://essentia.upf.edu/reference/std_Key.html), [KeyExtractor](https://essentia.upf.edu/reference/std_KeyExtractor.html)). A tela também mostra o consenso temporal separadamente. O build atualizado foi instalado para novo teste ao vivo; ainda não há resultado do reteste.

Teste adicional reportado pelo usuário: “Afterlife”, do Avenged Sevenfold, foi identificada corretamente na versão com consenso. A análise offline da faixa completa (`Afterlife.mp3`, 352,4 s) também retorna Ré menor, força 0,933 no perfil `bgate`; uma referência de cifras para a gravação lista Ré menor ([GTR Institute](https://gtr.institute/songs/avenged-sevenfold/afterlife)).

No reteste de “With Arms Wide Open”, o usuário informou que Dó maior ficou correto na maior parte do tempo, mas a hipótese ainda passava para Sol principalmente no refrão. Uma captura mostrou Dó maior preliminar com 44% de consenso mesmo após a agregação ampliada. Para evitar que um trecho de refrão domine a decisão, a janela usa até 60 análises (aproximadamente um minuto), com troca de tonalidade exigindo 70% de consenso após preencher o histórico. O primeiro candidato aparece imediatamente como preliminar; a seleção inicial se fixa após 12 análises. O consenso agora agrupa tonalidades relativas (por exemplo, Dó maior e Lá menor), pois compartilham a mesma coleção de notas. Após essa alteração, o usuário trocou para “Don’t Stop Dancing”; o app apresentou Sol maior e o usuário confirmou o resultado como correto.

Este documento registra pesquisa e análise offline exploratória e observações iniciais de validação Android. A validação completa ainda requer retestar “With Arms Wide Open”, percorrer a situação de acompanhamento de voz cantada e medir latência, taxa de atualização e comportamento em ambiente ruidoso. A análise de janelas e a simulação de consenso foram feitas com Essentia.js; elas orientaram a alteração, mas não substituem o reteste do pipeline nativo no aparelho.
