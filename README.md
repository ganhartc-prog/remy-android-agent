# Remy Agente

Agente pessoal Android nativo e original, construído por loops aprovados para Felismino Domingos e optimizado primeiro para o ZTE Blade V50 Design / ZTE 8050.

## Estado

**LOOP 6 — aprovações e registo de acções**

- Kotlin + Jetpack Compose + Material 3;
- ecrã inicial, Conversas e Definições;
- conversas e mensagens guardadas localmente em SQLite, separadas por assunto, com apagar conversa;
- identidade visual própria;
- nenhuma permissão especial;
- motor Gemini gratuito (`gemini-3.5-flash-lite` por defeito) com a chave do utilizador cifrada via Android Keystore;
- sem chave configurada, o chat continua local e honesto;
- nenhuma subscrição ou billing activado pela app;
- testes unitários, lint e APK debug por GitHub Actions.

Memória editável entra no LOOP 5. Memória, ferramentas, aprovações, rotinas e controlo consentido do telefone entram em loops posteriores, sempre com testes e aprovação.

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
- `LOOP_ENGINEERING_BRIEF.md` — brief original.

## Direitos

Copyright © 2026 Felismino Domingos. Todos os direitos reservados, salvo licenças de componentes de terceiros incluídos pelas dependências.
