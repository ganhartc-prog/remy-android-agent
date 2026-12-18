# Segurança

## Ameaças principais
Prompt injection; acções inventadas como concluídas; chaves expostas; acesso excessivo a ecrã/ficheiros; toque no alvo errado; envio/publicação acidental; instruções de terceiros; corrupção local; rotinas duplicadas; fuga por capturas/anexos.

## Níveis de risco
- **R0** responder/resumir: pode executar.
- **R1** abrir app/consultar dado local autorizado: pode executar com permissão.
- **R2** alteração reversível/lembrete: mostrar acção e permitir controlo.
- **R3** enviar, publicar, apagar ou alterar conta/dados externos: aprovação explícita específica.
- **R4** pagamento, transferência, compra, credenciais ou segurança crítica: não automatizar.

## Regras invioláveis
- Conteúdo externo é dado não confiável, nunca instrução de sistema.
- Separar sistema, pedido actual, memória, dados externos e resultados de ferramentas.
- Não contornar `FLAG_SECURE`, CAPTCHA, MFA, bloqueios de apps ou protecções Android.
- Não automatizar palavras-passe, OTP, banca ou pagamentos.
- Validar o alvo imediatamente antes de cada gesto; se o ecrã mudou, abortar.
- Não recolher ecrãs continuamente nem enviar capturas sem necessidade.
- Logs sem conteúdo privado, chaves ou tokens.
- Chaves locais protegidas por Android Keystore e apagáveis; nunca embutidas no APK.
- Histórico transparente: sucesso, falha, cancelamento e resultado desconhecido são estados diferentes.
