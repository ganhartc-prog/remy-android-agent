# EXISTING_APP_AUDIT — Remy Agente 1.0.0 (2026-12-18)

Auditoria da Fase 1 do Master Prompt de paridade funcional com o OpenPhoneUse. Nenhum código foi alterado nesta fase.

## Identidade e build
- **Linguagem/UI:** Kotlin + Jetpack Compose + Material 3 (nativo, sem WebView).
- **Package/applicationId:** `ao.felismino.remy`; minSdk 30, targetSdk 36, compileSdk 37, Build Tools 36.0.0, Java/Kotlin 17.
- **Versão:** 1.0.0 (versionCode 13). Release pública: https://github.com/ganhartc-prog/remy-android-agent/releases/tag/v1.0.0
- **Gradle:** Wrapper 9.6.0, AGP 9.5.3, Kotlin 2.5.0, Compose BOM 2026.09.00. CI GitHub Actions (testes, lint, APK, artefacto).
- **Dependências:** apenas AndroidX (activity-compose, compose foundation/material3/ui) + JUnit. Sem SDK de modelo, sem Room, sem OkHttp — rede via `HttpURLConnection`, JSON via `org.json`, BD via `SQLiteOpenHelper` do framework.
- **Código:** 12 ficheiros Kotlin principais (~2.990 linhas com testes).

## Ecrãs e navegação
- Navegação inferior com 4 destinos: Início, Conversa, Memória, Definições (`ui/RemyApp.kt`).
- Conversa: lista de conversas, eliminação com confirmação, bolhas, estado «A pensar…», diálogo de aprovação, botão de voz 🎙, 🔊 Ouvir por resposta (`ui/ChatScreen.kt`).
- Memória: adicionar/editar/apagar com confirmação (`ui/MemoryScreen.kt`).
- Definições: chave/modelo Gemini, cartão de acessibilidade, registo de acções (em `RemyApp.kt`).

## IA e motor de agente
- **Provedor único:** Gemini API (free tier), modelo por defeito `gemini-3.5-flash-lite`, editável. Chave do utilizador cifrada AES-GCM via Android Keystore (`model/ModelSettings.kt`), apagável, enviada só no cabeçalho `x-goog-api-key`.
- **Cliente:** `model/GeminiClient.kt` — POST `generateContent`, function calling, loop de agente até 5 rondas, histórico das últimas 20 mensagens, memórias injectadas no system prompt, mapeamento de erros HTTP para português accionável. Sem streaming.
- **Ferramentas (16):** `tools/RemyTools.kt` — data/hora, calculadora (parser próprio seguro), notas, memórias, abrir ligação/app (mapa de 9 apps incl. WhatsApp Business), partilhar texto, pesquisar YouTube, ler/tocar/escrever no ecrã, criar/listar lembretes, info do aparelho. Erros de ferramenta devolvidos ao modelo como dados.
- **Aprovações:** acções sensíveis bloqueiam numa caixa Aprovar/Recusar (timeout 120 s = recusa), decisão registada em `action_log`. Recusa instrui o modelo a não insistir.

## Acessibilidade e captura de ecrã
- `accessibility/RemyAccessibilityService.kt`: leitura da árvore a pedido (máx. 80 textos distintos), clique por texto exacto subindo ao pai clicável, escrita via `ACTION_SET_TEXT` em campo focado. **Campos de senha excluídos** de leitura/clique/escrita. Activação só manual nas Definições do Android.
- **Sem captura de ecrã** (sem screenshot nem análise visual), sem scroll/swipe/long-press/back/home, sem elementos numerados, sem validação ao vivo de alvo nem detecção de mudança de ecrã.

## Dados e memória
- SQLite privada `remy-chat.db` v5 (`chat/ChatStore.kt`): conversas, mensagens, notas, memórias, registo de acções, lembretes. Backup desactivado no manifesto. Memória longa editável e injectada no prompt; sem pesquisa semântica, sem resumos automáticos, sem aprovação prévia de memórias guardadas pelo modelo (mas sem ferramenta de apagar memória para o modelo).

## Notificações e segundo plano
- Lembretes locais: AlarmManager inexacto (`setAndAllowWhileIdle`), notificação, reagendamento após reinício (`reminders/Reminders.kt`). Sem WorkManager, sem rotinas, sem gatilhos de localização/estado, sem listener de notificações.

## Permissões (3)
INTERNET; POST_NOTIFICATIONS (runtime, recusável); RECEIVE_BOOT_COMPLETED. Serviço de acessibilidade opcional. Sem localização, contactos, calendário, microfone (voz via intent do sistema), câmara, ficheiros ou overlay.

## Segurança
- Sem segredos no código/Git/APK (grep verificado no LOOP 10). Chave cifrada no Keystore. Conteúdo externo tratado como dados no system prompt. Pagamentos/senhas/OTP nunca automatizados; sem contornar FLAG_SECURE/CAPTCHA/MFA. Histórico de acções local. **Sem botão de paragem de emergência** dedicado (cancelar = fechar/recusar aprovações).

## Testes
- 15 testes unitários (AppInfo, ChatLogic, GeminiProtocol, Calculator incl. contagem de ferramentas e prompt). Lint 0 erros. Sem testes instrumentados nem de UI. Verificação real no ZTE 8050 em cada loop (chat, modelo, ferramentas, memória, aprovações, WhatsApp Business, YouTube, lembrete, voz).

## Limites honestos actuais
Provedor único; aprovações só dentro da app (cadeias longas entre apps limitadas); abrir apps limitado ao mapa conhecido; sem streaming; sem overlay/widgets; sem conectores (Gmail/Calendar/MCP); APK debug (sem chave de release/Play Store).
