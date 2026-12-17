# Spec Delta

## Purpose

Identifica gravações próximas ao aparelho por serviço online acessado diretamente pelo APK e apresenta uma tonalidade de referência quando disponível. Se o reconhecimento ou consulta tonal não for possível, mantém a estimativa contínua atual.

## ADDED Requirements

### Requirement: Identificar gravação no APK

Durante uma sessão explícita de escuta, o app SHALL gerar uma assinatura de áudio no dispositivo e poderá consultar um catálogo online diretamente pelo SDK Android, sem backend próprio. SHALL NOT enviar nem persistir amostras PCM.

#### Scenario: Gravação reconhecida
- **GIVEN** a escuta está ativa e há internet e token válido
- **WHEN** ShazamKit retorna uma correspondência confiável
- **THEN** o app associa a sessão a título, artista e metadados disponíveis da gravação
- **AND** Essentia continua atualizando a estimativa local

#### Scenario: Serviço online indisponível
- **GIVEN** a pessoa iniciou a escuta
- **WHEN** não há internet, token válido ou correspondência confiável
- **THEN** o app mantém a sessão e apresenta a estimativa tonal local

### Requirement: Consultar e apresentar tom de referência

Quando uma gravação for identificada, o app SHALL consultar diretamente do APK uma fonte online de tonalidade compatível com cliente móvel e validar título, artista e versão. Um tom curado e verificado para a mesma gravação SHALL prevalecer sobre estimativas locais e consultas online conflitantes.

#### Scenario: Referência online compatível
- **GIVEN** a faixa foi identificada e uma API acessível diretamente pelo APK retorna um tom para identidade compatível
- **WHEN** o resultado é validado
- **THEN** o app mostra título, artista, tonalidade, modo e fonte
- **AND** mantém a estimativa local atualizada em segundo plano

#### Scenario: API requer segredo privado
- **GIVEN** o provedor de tonalidade exige segredo confidencial não destinado a cliente distribuído
- **WHEN** a consulta seria feita pelo APK
- **THEN** o app não embute nem transmite esse segredo
- **AND** mantém a estimativa local sem criar ou depender de backend próprio

#### Scenario: Blackbird tem referência curada
- **GIVEN** a gravação identificada é “Blackbird” de Alter Bridge, versão original
- **WHEN** a referência curada para essa gravação é consultada
- **THEN** o app apresenta Fá♯ menor, mesmo que Essentia ou fonte online conflitante estime Dó♯ menor

#### Scenario: Nenhuma referência tonal confiável
- **GIVEN** a gravação é reconhecida, mas não há tom compatível/validado
- **WHEN** a consulta termina
- **THEN** o app apresenta a estimativa local como resultado principal e indica que não há referência tonal disponível

### Requirement: Uma sessão contínua com fallback local

Identificação e análise tonal SHALL ocorrer na mesma tela e sessão, sem modo separado. A identificação SHALL ser opcional à continuidade do analisador local.

#### Scenario: Faixa não reconhecida
- **GIVEN** a escuta permanece ativa
- **WHEN** o catálogo online não reconhece a música
- **THEN** o app segue apresentando candidatos da análise local

#### Scenario: Falha online durante a sessão
- **GIVEN** o app está capturando e analisando áudio
- **WHEN** rede, token ou API falha
- **THEN** a captura e a estimativa tonal local continuam sem reiniciar a escuta

### Requirement: Informar o uso de rede e proteger o áudio

O app SHALL informar que identificação online está ativa e SHALL NOT enviar ou persistir áudio PCM. Chamadas diretas não SHALL incluir segredos privados de servidor no APK.

#### Scenario: Identificação online ativa
- **GIVEN** a pessoa iniciou a escuta com acesso à internet habilitado
- **WHEN** o reconhecimento é tentado
- **THEN** a interface indica a identificação online e o app envia somente os dados derivados e metadados estritamente necessários
