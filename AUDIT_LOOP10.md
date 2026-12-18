# Auditoria LOOP 10 — Remy Agente 1.0.0 (2026-12-18)

## Permissões (3, todas justificadas)
- INTERNET — chamar o modelo Gemini com a chave do utilizador.
- POST_NOTIFICATIONS — lembretes locais (pedida em runtime, recusável).
- RECEIVE_BOOT_COMPLETED — reagendar lembretes após reinício.
- Acessibilidade: serviço opcional, activado só manualmente pelo utilizador; senhas excluídas de leitura/toque/escrita.

## Segredos
- Nenhuma chave no código, Git ou APK (verificado por grep). A chave do utilizador fica cifrada (AES-GCM, Android Keystore), apagável nas Definições, enviada só no cabeçalho HTTPS ao Google.

## Acções com aprovação obrigatória
Abrir ligações/apps, partilhar, pesquisar no YouTube, ler/tocar/escrever no ecrã, criar lembrete. Decisões registadas localmente. Recusa = o modelo não insiste.

## Nunca faz
Pagamentos, transferências, compras, escrever senhas/códigos, enviar mensagens sozinho, contornar FLAG_SECURE/CAPTCHA/MFA.

## Dados
Tudo local (SQLite privada, backup desactivado). Conteúdo externo tratado como dados, nunca instrução.

## Limites honestos
- Modelo gratuito Gemini: limites diários e privacidade do free tier (Google pode usar conteúdo para melhorar produtos).
- Aprovações aparecem dentro da app; cadeias longas entre apps são limitadas.
- APK debug assinado com chave de desenvolvimento; para Play Store seria preciso chave própria e conta de programador (paga) — fora do orçamento actual.

## Evidência
Lint 0 erros, 15 testes unitários OK, Actions verde, testes reais no ZTE 8050 em cada loop (chat, modelo, ferramentas, memória, aprovações, WhatsApp Business, YouTube, lembrete, voz).
