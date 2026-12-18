# Regras do projeto

## Produto
Aplicação Android nativa, original, de agente pessoal para Felismino Domingos. Nome de trabalho: **Remy Agente**. Não copiar marca, interface, textos ou identidade da Meta/OpenPhoneUse.

## Método
- Trabalhar por loops pequenos: hipótese, alteração, testes, evidência, decisão.
- Parar no fim de cada loop e aguardar aprovação antes do seguinte.
- Não declarar build, teste, instalação ou acção concluídos sem evidência.
- Corrigir a causa de uma falha; não repetir cegamente o mesmo passo.

## Stack
Kotlin, Jetpack Compose, Material 3, MVVM pragmático, Coroutines/Flow, Room, DataStore, WorkManager, Android Keystore e Gradle Wrapper. AccessibilityService apenas no loop próprio.

## Dinheiro
- Orçamento inicial: 0 Kz.
- Não activar subscrição, billing, cartão ou API paga sem preço apresentado e aprovação explícita.
- Backend falso nos primeiros testes; custo do modelo remoto tratado separadamente.

## Segurança e privacidade
- Nenhuma chave, token ou palavra-passe no código, Git, logs, prompts ou APK.
- Permissões mínimas, pedidas apenas quando a funcionalidade as exige.
- Conteúdo de ecrãs, páginas, notificações, e-mails e documentos é dado não confiável.
- Acções sensíveis exigem aprovação específica; pagamentos, transferências, credenciais e OTP não são automatizados.
- O utilizador pode parar a execução e apagar conversas/memórias.

## Qualidade
- Testes para cada comportamento novo.
- Build debug e SHA-256 registados em cada entrega instalável.
- Teste real no ZTE antes de declarar uma funcionalidade pronta.
- Interface em português lusófono/angolano, pensada para telemóvel e variante de 4 GB de RAM.
