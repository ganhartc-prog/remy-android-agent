# Remy Agente

Agente pessoal Android nativo e original, construído por loops aprovados para Felismino Domingos e optimizado primeiro para o ZTE Blade V50 Design / ZTE 8050.

## Estado

**LOOP 18 — aprovações completas, guarda de visão, TTS e alinhamento (`1.8.0-loop18`, `versionCode 22`)**

- Kotlin + Jetpack Compose + Material 3;
- ecrã Início, Conversas, Memória e Definições;
- conversas, notas, memória, lembretes, rotinas diárias e registo completo de acções em SQLite local;
- identidade visual própria;
- provedores gratuitos configuráveis pelo utilizador (Gemini, Groq ou OpenRouter) com chave cifrada via Android Keystore (`ver_ecra` disponível apenas com o provedor Gemini activo);
- sem chave configurada, o chat continua local e honesto;
- voz: ditado (`RecognizerIntent`) e leitura em voz alta (`TextToSpeech` partilhado com ciclo de vida/shutdown);
- 30 ferramentas (ferramentas externas, mensagens, lembretes, rotinas, acessibilidade e visão atrás de aprovação explícita no ecrã);
- bolha flutuante opcional (`OverlayService`);
- nenhuma subscrição ou billing activado pela app;
- testes unitários, lint e APK debug por GitHub Actions.

## Permissões declaradas no manifesto

- `INTERNET` — chamadas HTTPS para o provedor de modelo configurado pelo utilizador;
- `POST_NOTIFICATIONS` — notificações locais de lembretes e rotinas diárias;
- `RECEIVE_BOOT_COMPLETED` — reagendar lembretes e rotinas após reiniciar o telemóvel;
- `SYSTEM_ALERT_WINDOW` — opcional e por consentimento, para a bolha flutuante (botão rápido `R`);
- `BIND_ACCESSIBILITY_SERVICE` — serviço opcional activado manualmente pelo utilizador nas definições do Android, com `canRetrieveWindowContent="true"` e `canTakeScreenshot="true"` (leitura, gestos, toque, escrita e captura de ecrã, sempre com aprovação por acção e nunca em campos de senha).

## Requisitos de build

- JDK 17;
- Android SDK Platform 37;
- Android SDK Build-Tools 36.0.0;
- Gradle Wrapper incluído no repositório.

## Comandos

```bash
./gradlew testDebugUnitTest lintDebug assembleDebug
```

APK debug gerado em:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Princípios

- orçamento inicial de 0 Kz;
- nenhuma chave no código, Git, logs ou APK;
- permissões mínimas, pedidas apenas quando a funcionalidade as exige;
- conteúdo externo tratado como dado não confiável;
- acções sensíveis com aprovação específica;
- pagamentos, transferências, palavras-passe e códigos OTP nunca automatizados;
- histórico transparente e paragem imediata quando existirem acções do agente.

## Documentação

- `ENVIRONMENT_REPORT.md` — diagnóstico do LOOP 0;
- `PROJECT_RULES.md` — regras do projeto;
- `ARCHITECTURE.md` — arquitectura prevista;
- `SECURITY.md` — modelo de segurança;
- `DECISIONS.md` — decisões e pontos por decidir;
- `LOOP_LOG.md` — evidência e estado de cada loop;
- `EXISTING_APP_AUDIT.md` — auditoria da app existente;
- `FEATURE_PARITY_MATRIX.md` — matriz de paridade com OpenPhoneUse;
- `AUDIT_LOOP10.md` — auditoria do LOOP 10;
- `LOOP_ENGINEERING_BRIEF.md` — brief original.

## Direitos

Copyright © 2026 Felismino Domingos. Todos os direitos reservados, salvo licenças de componentes de terceiros incluídos pelas dependências.
