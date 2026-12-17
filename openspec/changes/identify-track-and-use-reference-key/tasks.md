# Tarefas

## 1. Reconhecimento Android

- [ ] 1.1 Confirmar compatibilidade do SDK ShazamKit Android com minSdk/targetSdk do app, dependências e fluxo de token Apple Music; registrar restrições de distribuição e cotas.
- [ ] 1.2 Integrar reconhecimento ShazamKit na sessão explícita, gerando assinatura no dispositivo e tratando sem correspondência, timeout, token inválido e falta de rede sem parar Essentia.

## 2. Consulta de tonalidade

- [ ] 2.1 Confirmar que GetSongKEY (ou alternativa compatível) permite chamadas diretas de app Android e definir autenticação, cotas e restrições; não embutir segredo privado nem adicionar backend.
- [ ] 2.2 Implementar adaptador de tonalidade que valide identidade/versão e normalize tom e modo; manter indisponibilidade como fallback local quando credencial/provedor não for compatível com cliente APK.
- [ ] 2.3 Criar catálogo curado com proveniência por gravação e incluir Blackbird (Alter Bridge, original) em Fá♯ menor; fazer a referência exata prevalecer sobre resultado conflitante.

## 3. Sessão e interface

- [ ] 3.1 Manter análise Essentia em tempo real durante identificação e consulta, sem modo separado; exibir título/artista e tom de referência com fonte quando confirmados.
- [ ] 3.2 Mostrar estimativa local quando a faixa não for reconhecida, não houver tom confiável, ou serviço/token/rede falhar.
- [ ] 3.3 Declarar permissão de internet e informar quando a identificação online está ativa e quais dados derivados/metadados são consultados.

## 4. Validação

- [ ] 4.1 Verificar em aparelho conectado reconhecimento de uma faixa conhecida, consulta de tom, correspondência incompatível e fallback local.
- [ ] 4.2 Verificar em modo avião e sem credencial que a análise local continua; inspecionar tráfego para confirmar que áudio PCM não é transmitido nem persistido.
- [ ] 4.3 Validar Blackbird (Alter Bridge) como Fá♯ menor e registrar fonte, latência e comportamento quando a API tonal exigir segredo que não pode ser distribuído no APK.

## Workflow follow-up

- Arquivar a mudança depois da aprovação das especificações, integração compatível com APK e validação no aparelho.
