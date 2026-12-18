# Loop Log

## LOOP 0 — Descoberta e baseline

- Estado: diagnóstico concluído; aguarda aprovação para o LOOP 1
- Objectivo: confirmar dispositivo, ficheiros, ambiente, GitHub, custos e rota gratuita
- Ficheiros criados: `ENVIRONMENT_REPORT.md`, `PROJECT_RULES.md`, `ARCHITECTURE.md`, `SECURITY.md`, `DECISIONS.md`, `LOOP_LOG.md`, cópia do brief
- Testes executados: inspecção estática do APK/ZIP; verificação do ambiente Linux; leitura da conta GitHub ligada; consulta de documentação oficial Meta/GitHub/Android e do repositório OpenPhoneUse
- Resultado real: rota local gratuita viável; JDK/Android SDK ainda por instalar; nenhum código da app iniciado; nenhum repositório criado; nenhum custo activado
- Erros: nenhum erro bloqueante; `gh` local sem sessão, mas o conector GitHub da Muse está ligado
- Riscos: custo futuro do modelo remoto; proveniência do OpenPhoneUse; permissões/acessibilidade; bateria/restrições do ZTE
- Decisões recomendadas: Remy Agente, `ao.felismino.remy`, `minSdk 30`, build local primeiro e CI público só após confirmar a conta
- Próximo passo: aprovação de Felismino para o LOOP 1 — esqueleto Android e primeira prova de build/APK
- Aprovação do utilizador: pendente

## LOOP 1 — Esqueleto Android

- Estado: APK debug construído e verificado localmente; repositório GitHub aguarda aprovação do cartão de permissão da Muse
- Aprovação do utilizador: aprovada em 2026-12-18, incluindo nome Remy Agente, conta `ganhartc-prog` e repositório público
- Objectivo: instalar toolchain gratuita, criar app Kotlin/Jetpack Compose, correr testes/lint/build e entregar APK para o ZTE
- Implementado: `ao.felismino.remy`, `minSdk 30`, `targetSdk 36`, `compileSdk 37`, ecrã inicial, Definições, tema próprio, ícone adaptativo com camada monocromática, workflow GitHub Actions
- Permissões: nenhuma permissão especial; apenas a permissão interna gerada pelo AndroidX para receivers dinâmicos
- Modelo/custo: nenhum modelo ligado, nenhuma chave, subscrição ou billing
- Testes: 4 testes unitários executados com JUnit — OK. A tarefa Gradle `testDebugUnitTest` falhou neste ambiente por comunicação do processo de testes, não por falha dos testes; deve ser confirmada no GitHub Actions
- Lint: 0 erros, 5 avisos (versões mais recentes disponíveis, targetSdk deliberado e qualificador do ícone adaptativo)
- Build: `lintDebug assembleDebug` — BUILD SUCCESSFUL
- APK: `app/build/outputs/apk/debug/app-debug.apk`, 29 MB, versão `0.1.0-loop1`
- SHA-256: `eb63820f79c3991ac59ac99cfb5955b9911897a8c0606e582fe9ad1b90b73063`
- Assinatura: debug, verificada com `apksigner`
- Próximo passo: aprovar o cartão de criação do repositório público, publicar o código, confirmar Actions e testar a instalação no ZTE; depois pedir aprovação para o LOOP 2

### Publicação e CI — 2026-12-18

- Repositório público criado: https://github.com/ganhartc-prog/remy-android-agent
- Código do LOOP 1 publicado em `main` (commit de snapshot `8b3dec0ef696aaff9649e24af39dc2d0371def1f`, mais workflow e Gradle Wrapper).
- GitHub Actions run 4: **success** — `testDebugUnitTest`, `lintDebug` e `assembleDebug` passaram; artefacto `remy-agente-debug` publicado.
- Run: https://github.com/ganhartc-prog/remy-android-agent/actions/runs/50245726321
- Pendente: instalação/teste no ZTE pelo utilizador e aprovação do LOOP 2.

## LOOP 2 — Chat local persistente

- Estado: construído, publicado e CI verde; instalação/teste no ZTE pendente do utilizador
- Aprovação: Felismino aprovou em 2026-12-18
- Implementado: separador Conversas; criar, listar, abrir e apagar conversa (com confirmação); enviar mensagens; título automático da primeira mensagem; persistência local em SQLite (sem dependências novas, sem rede, sem permissões); resposta local honesta a indicar que o modelo entra no LOOP 3
- Versão: `0.2.0-loop2` (versionCode 2)
- Testes: 8 testes unitários OK (JUnit local); lint 0 erros
- APK debug SHA-256: `25d09083f5059081cc8bcf0ea7e7be0c5692643faac0b43a2dfcaba4dc671aa5`
- GitHub: commit de snapshot `f5343b74e5c5cbd5997058772f182bdc6aba32fb`; Actions run 5 success — https://github.com/ganhartc-prog/remy-android-agent/actions/runs/50247263540
- Próximo passo: teste no ZTE (criar conversa, enviar, fechar e reabrir a app, confirmar persistência) e aprovação do LOOP 3

## LOOP 3 — motor de modelo gratuito (2026-12-18)

- Hipótese: o Remy passa a responder com um modelo real sem custo, usando a chave gratuita do próprio utilizador.
- Rota: Gemini API, nível gratuito, modelo por defeito `gemini-3.5-flash-lite` (editável nas Definições). Sem cartão, sem billing activado pela app.
- Chave: introduzida pelo utilizador na app, cifrada com AES-GCM via Android Keystore, apagável; nunca no código, Git, logs ou APK. Viaja só no cabeçalho `x-goog-api-key` por HTTPS.
- Cliente mínimo com HttpURLConnection + org.json, sem SDK nem dependências novas. Histórico: últimas 20 mensagens. System prompt em português angolano, honesto sobre limites actuais.
- Erros tratados com mensagens accionáveis: chave recusada, modelo não encontrado, limite gratuito (429), sem internet.
- Sem chave: chat continua local e honesto (comportamento do LOOP 2).
- Nova permissão: apenas INTERNET (normal). Nenhuma permissão especial.
- Privacidade declarada na app: no nível gratuito a Google pode usar o conteúdo para melhorar os produtos.
- Versão 0.3.0-loop3 (versionCode 3).
- Evidência local: lint 0 erros; 11 testes unitários OK; APK debug SHA-256 `dec6fd6e4547a8f3077bf083480d07df837ed2c8d0b14f8b31e376b3b1c5d986`.
- Confirmado no ZTE pelo Felismino em 2026-12-18: instalou, ligou a chave e o modelo respondeu. LOOP 4 aprovado.

## LOOP 4 — ferramentas e loop de agente (2026-12-18)

- Hipótese: o modelo passa a agir no telemóvel com ferramentas locais seguras, sem custo nem permissões novas.
- Ferramentas: `data_hora_atual`, `calcular` (parser aritmético próprio, sem eval), `guardar_nota`, `listar_notas` (SQLite, migração v2), `info_aparelho` (modelo, Android, bateria).
- Loop de agente: function calling do Gemini, máximo 5 rondas, resultados devolvidos como functionResponse; erros de ferramenta voltam ao modelo como dado.
- Nenhuma ferramenta envia, publica, apaga ou paga. Acções de risco continuam para loops seguintes com aprovação explícita.
- Versão 0.4.0-loop4 (versionCode 4).
- Evidência local: lint 0 erros; 15 testes unitários OK; APK debug SHA-256 `1209b12deb80d7ad1af71f7238eee54ce0e56f4279299c291ec53e198312dd82`.
- Confirmado no ZTE pelo Felismino em 2026-12-18: ferramentas OK. LOOP 5 aprovado.

## LOOP 5 — memória editável (2026-12-18)

- Hipótese: o Remy lembra factos e preferências entre conversas, sempre visíveis, editáveis e apagáveis pelo Felismino.
- Tabela `memories` (migração SQLite v3), ecrã Memória com adicionar/editar/apagar (confirmação), ferramentas `guardar_memoria` e `listar_memorias`.
- Memórias injectadas no system prompt de cada pedido; nunca senhas/códigos/dados de pagamento (regra na descrição da ferramenta).
- Apagar memória é acção do utilizador na UI; o modelo não tem ferramenta de apagar.
- Versão 0.5.0-loop5 (versionCode 5).
- Evidência local: lint 0 erros; 15 testes unitários OK; APK debug SHA-256 a registar na entrega.
- Confirmado no ZTE pelo Felismino em 2026-12-18: memória OK. LOOP 6 aprovado.

## LOOP 6 — segurança de acções e aprovações (2026-12-18)

- Hipótese: o Remy pode agir fora da app apenas com aprovação explícita no ecrã, decisão registada.
- Ferramentas com aprovação: `abrir_ligacao` (só http/https), `abrir_app` (lista conhecida de apps), `partilhar_texto` (folha de partilha; nunca envia sozinho).
- Diálogo Aprovar/Recusar bloqueia a ferramenta até decisão (timeout 120 s = recusa). Registo em `action_log` (SQLite v4), visível nas Definições.
- Recusa volta ao modelo como resultado; instruído a não insistir.
- Versão 0.6.0-loop6 (versionCode 6). Lint 0 erros; 15 testes OK.
- Confirmado no ZTE pelo Felismino em 2026-12-18 após correcção 0.6.1: abriu com aprovação. LOOP 7 aprovado.

### Correcção LOOP 6 (0.6.1) — 2026-12-18

- Teste no ZTE: o modelo respondeu em texto que não conseguia abrir WhatsApp/YouTube em vez de chamar `abrir_app`. Causa: system prompt antigo (LOOP 4) dizia que não controlava apps.
- Correcção: system prompt lista as ferramentas de aprovação e ordena chamar a ferramenta; descrição de `abrir_app` reforçada. Versão 0.6.1-loop6 (versionCode 7).

## LOOP 7 — acessibilidade consentida (2026-12-18)

- Hipótese: com activação manual do Felismino, o Remy lê o ecrã, toca e escreve — sempre com aprovação por acção.
- `RemyAccessibilityService`: leitura a pedido (sem recolha em fundo), campos de senha excluídos da leitura/toque/escrita.
- Ferramentas com aprovação: `ler_ecra`, `tocar_texto`, `escrever_texto`. Cartão nas Definições com estado e botão para as definições do Android.
- A app nunca activa o serviço sozinha; sem activação, as ferramentas devolvem erro accionável.
- Versão 0.7.0-loop7 (versionCode 8). Lint 0 erros; 15 testes OK.
- Pendente: activação e teste no ZTE; aprovação do LOOP 8 (rotinas/lembretes).

### Correcção LOOP 7 (0.7.1) — WhatsApp Business

- Teste no ZTE: «abrir o WhatsApp Business» falhou; só existia o WhatsApp normal no mapa de apps.
- Adicionados alias `whatsapp business` -> `com.whatsapp.w4b` e `<queries>` no manifesto para visibilidade de pacotes. Versão 0.7.1-loop7 (versionCode 9).

## LOOP 8 — lembretes (0.8.0-loop8)

- Tabela reminders (SQLite v5), AlarmManager inexacto, notificação local, reagendamento após reinício, ferramentas criar_lembrete (aprovação) e listar_lembretes. Permissões POST_NOTIFICATIONS e RECEIVE_BOOT_COMPLETED.

## LOOP 9 a LOOP 17 (resumo reconstruído a partir do histórico Git)

> Nota: as entradas abaixo reflectem os commits existentes no repositório; não foram inventados hashes SHA-256 nem resultados de teste que não estavam registados neste ficheiro.

- **LOOP 9 — voz** (`b525f11`): entrada de voz (`RecognizerIntent`) e leitura em voz alta (`TextToSpeech`) no chat.
- **LOOP 10 — auditoria e 1.0.0** (`11bb1e4`, `65061cb`): auditoria registada em `AUDIT_LOOP10.md`, `EXISTING_APP_AUDIT.md` e `FEATURE_PARITY_MATRIX.md`.
- **LOOP 11 — gestos, voltar/início, qualquer app, parar** (`1be84d7`): `rolar_ecra`, `toque_longo`, `voltar`, `inicio`, pesquisa de apps instaladas e botão Parar.
- **LOOP 12 — elementos numerados e validação ao vivo** (`d70f6c5`): `tocar_elemento` com snapshot e verificação de mudança do ecrã.
- **LOOP 13 — captura e análise visual** (`6f90971`, `a93ae9d`, `bd578c8`, `3738e15`): `ver_ecra` com `canTakeScreenshot="true"` no `accessibility_service_config.xml` e `apps_recentes`.
- **LOOP 14 — Groq e OpenRouter gratuitos** (`97c9f9f`): `OpenAiClient` e selecção de provedor em `ModelSettings`.
- **LOOP 15 — calendário, chamadas, SMS, WhatsApp** (`df67b2f`): `criar_evento`, `ligar`, `preparar_sms` e `preparar_whatsapp`.
- **LOOP 16 — rotinas diárias** (`c21e260`): `criar_rotina`, `listar_rotinas` e `cancelar_rotina`, com reagendamento no boot.
- **LOOP 17 — bolha flutuante** (`2b40aa7`): `OverlayService`, permissão `SYSTEM_ALERT_WINDOW` e cartão na UI (`1.7.0-loop17`, `versionCode 21`).

## LOOP 18 — aprovações completas, guarda de visão, TTS e alinhamento (1.8.0-loop18)

- Estado: implementado localmente (sem commit/push; aguarda verificação do Remy e teste no ZTE).
- Versão: `1.8.0-loop18` (`versionCode 22`). Sem permissões novas nem dependências novas.
- Alterações principais:
  1. `ApprovalFormatter` em `RemyTools.kt`: `preparar_sms` e `preparar_whatsapp` passam a mostrar número + texto completo da mensagem; `criar_rotina` mostra `HH:mm — texto (diária)`; `criar_lembrete` mostra hora/minuto prevista (com data se mudar o dia), minutos relativos e texto; validação movida para antes de `gated(...)`; `action_log` mantém o registo completo sem truncagem; diálogo de aprovação com scroll vertical.
  2. Guarda de provedor em `ver_ecra`: recusa imediatamente com mensagem clara em português quando o provedor activo é Groq ou OpenRouter, antes de ler chave do Keystore, pedir aprovação ou capturar o ecrã.
  3. Ciclo de vida de `TextToSpeech` corrigido em `ChatScreen.kt`: controlador partilhado (`RemyTtsController`) usando `applicationContext`, inicialização preguiçosa, fila de último pedido e `stop()`/`shutdown()` em `DisposableEffect`.
  4. Alinhamento de `README.md`, `LOOP_LOG.md`, `AppInfo.kt`, `RemyApp.kt` (incluindo rótulo/nota de chave conforme o provedor em `ModelSettingsCard`), `ChatScreen.kt` (provedor activo no subtítulo) e `strings.xml` (`accessibility_description`) com o manifesto e o LOOP 17/18.
- Validação local: `./gradlew --no-daemon testDebugUnitTest lintDebug assembleDebug` falhou neste ambiente porque `JAVA_HOME` não está definido e não existe comando `java` no `PATH` (`ERROR: JAVA_HOME is not set and no 'java' command could be found in your PATH.`). A verificação/procura de JDK fora do repositório foi bloqueada por permissão. Compilação, lint e testes unitários ficam pendentes da execução no ambiente do Remy / GitHub Actions.
