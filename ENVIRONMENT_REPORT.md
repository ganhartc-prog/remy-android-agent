# LOOP 0 — Descoberta e baseline

**Projeto:** agente pessoal Android original para Felismino Domingos  
**Data da verificação:** 18 de dezembro de 2026  
**Estado:** diagnóstico concluído; nenhum código da aplicação foi iniciado  
**Decisão recomendada:** avançar para o LOOP 1 depois da aprovação de Felismino

## 1. Conclusão

É viável construir e compilar a aplicação com **0 Kz de custo inicial**, sem Codespaces, sem Muse Code pago e sem cartão.

A rota recomendada é:

1. desenvolver no ambiente Linux persistente da Muse, onde o Remy já trabalha;
2. instalar apenas ferramentas gratuitas e oficiais nesse ambiente: JDK 17, Android SDK Command-line Tools e Gradle Wrapper do projeto;
3. compilar e testar localmente;
4. entregar o APK debug a Felismino para instalar e testar no ZTE;
5. usar um repositório GitHub público e GitHub Actions como prova reproduzível adicional, apenas depois de Felismino confirmar a conta e aprovar a criação do repositório.

Não é necessário comprar Muse Code para este projeto. O Muse Code é um agente de programação separado, com planos pagos a partir de 5 USD/mês segundo a documentação oficial consultada em 18/12/2026. A subscrição/credencial do Muse Code também não deve ser embutida na aplicação Android: é uma credencial para o CLI, não uma API gratuita para produtos de terceiros.

O custo que continua por resolver é o **modelo de IA usado pela app depois de instalada**. Desenvolvimento e compilação podem ser gratuitos; chamadas contínuas a um modelo remoto normalmente não são ilimitadas nem gratuitas. Por isso, os primeiros loops usarão um backend falso/local de testes. Nenhuma API paga, subscrição ou billing será activado sem preço apresentado e aprovação explícita.

## 2. Dispositivo real

O telemóvel ligado à Muse está identificado como **ZTE 8050** e estava online durante esta verificação. Esse modelo corresponde à família **ZTE Blade V50 Design** indicada no brief.

Dados tratados como baseline:

- Android 13 / API 33 como alvo mínimo realista do aparelho;
- ecrã 1080 × 2408;
- arquitectura ARM64;
- variantes com RAM diferente; a interface e o agente devem ser desenhados para funcionar bem mesmo numa variante de 4 GB;
- patch de segurança, RAM exacta, espaço livre e restrições de bateria do aparelho concreto ainda devem ser confirmados no próprio telefone ou por um ecrã de diagnóstico da primeira build.

Decisão técnica proposta:

- `minSdk = 30` (Android 11), para não fechar a porta a outros aparelhos e manter compatibilidade com a referência OpenPhoneUse;
- testes reais prioritários no Android 13 do ZTE;
- `compileSdk` e `targetSdk` fixados no LOOP 1 numa versão estável suportada pelo Android Gradle Plugin escolhido;
- nenhuma optimização baseada em RAM/armazenamento inventados.

## 3. Ambiente actual da Muse

Verificado directamente em 18/12/2026:

| Item | Estado real |
|---|---|
| Sistema | Linux x86_64 |
| CPU | 4 núcleos disponíveis |
| Memória total | cerca de 7,8 GiB |
| Disco livre | cerca de 148 GB no volume de trabalho |
| Git | 2.43.0 |
| Python | 3.12.3 |
| Node.js | 24.22.1 |
| Java/JDK | não instalado |
| Gradle global | não instalado; será usado o Gradle Wrapper versionado |
| Android SDK / `sdkmanager` / `adb` | não instalados |
| Kotlin CLI | não instalado; não é necessário fora do Gradle |
| GitHub CLI local | instalado, mas sem sessão própria |
| Conector GitHub da Muse | ligado à conta `ganhartc-prog` |

A memória disponível no momento da verificação era limitada, por isso o build deve usar limites conservadores para o daemon do Gradle e evitar emulador Android pesado. O teste decisivo será no ZTE real.

### Ferramentas a instalar no LOOP 1

- Eclipse Temurin/OpenJDK 17 ou distribuição equivalente gratuita, com checksum verificado;
- Android SDK Command-line Tools oficiais;
- plataforma Android e Build Tools compatíveis com o plugin escolhido;
- Gradle através do Wrapper incluído no repositório, com versão fixada.

As ferramentas devem ficar em pastas persistentes do workspace, não em `/tmp`, para sobreviverem a reinícios do ambiente.

## 4. GitHub, Codespaces e Actions

O conector GitHub da Muse está ligado e respondeu à leitura da conta `ganhartc-prog`, que tem um repositório público visível. Antes de criar qualquer repositório novo, Felismino deve confirmar que esta é a conta que quer usar para o projeto.

Segundo a documentação oficial do GitHub consultada em 18/12/2026:

- GitHub Free pessoal inclui 120 core-hours/mês de Codespaces e 15 GB-mês de armazenamento Codespaces;
- GitHub Actions em runners padrão é gratuito para repositórios públicos;
- repositórios privados consomem a quota incluída e podem gerar custo depois dela.

Conclusão prática:

- **Codespaces não é necessário**, porque já existe um ambiente Linux de trabalho;
- um repositório **público** é a rota gratuita mais simples para CI, mas só deve conter código e documentação sem segredos, dados pessoais ou chaves;
- se Felismino preferir código privado, o build local continua gratuito e o Actions privado fica sujeito à quota;
- nenhum repositório foi criado neste LOOP 0.

## 5. Ficheiros fornecidos

### 5.1 Brief Loop Engineering

O brief foi lido integralmente e guardado no projeto como `LOOP_ENGINEERING_BRIEF.md`.

Pontos aceites como regras do projeto:

- app Android nativa em Kotlin + Jetpack Compose, sem WebView disfarçada;
- identidade e interface próprias, sem copiar marca ou UI da Meta;
- desenvolvimento por loops pequenos, com testes, evidência e aprovação entre loops;
- orçamento inicial de 0 Kz;
- sem chaves no código, Git, logs ou APK;
- conteúdo externo tratado como dado não confiável;
- aprovação explícita para acções sensíveis;
- nunca automatizar pagamentos, transferências, palavras-passe, OTP, CAPTCHA, MFA ou ecrãs protegidos;
- não declarar build, teste ou instalação sem evidência real.

### 5.2 APK OpenPhoneUse fornecido

Inspecção estática, sem executar o APK:

- tamanho: 6.258.974 bytes;
- SHA-256: `50e5a3c70155b813f77a8442b89603bd4ea262280ab806897ce59a4fc19ad194`;
- namespace/classes: `com.phoneuse`;
- metadados de build indicam Android Gradle Plugin 9.5.3;
- contém componentes de agente, acessibilidade, memória, rotinas, notificações, widgets, conectores, ficheiros, voz e modelos;
- contém referências a OpenAI/ChatGPT, Anthropic/Claude, Gemini, Grok e endpoints compatíveis com OpenAI;
- o código contém referências a SMS, chamadas e contactos, mas isso, isoladamente, não prova que essas permissões estejam declaradas no manifesto da build de lançamento.

No repositório indicado pelo brief, verificado em 18/12/2026:

- `applicationId = com.phoneuse`;
- `minSdk = 30`, `targetSdk = 36`, `compileSdk = 37`;
- versão declarada `0.0.10`;
- licença MIT com copyright de `joungminsung`;
- o README e os links apontam sobretudo para `joungminsung/OpenPhoneUse`, embora o repositório indicado esteja sob `Arvindvincentz/OpenPhoneUse` e não apareça marcado como fork.

Isto exige cuidado de proveniência. A estratégia segura é **implementação original inspirada na arquitectura pública**, sem copiar código, marca, textos ou interface. Se algum código MIT for reutilizado mais tarde, o aviso de copyright e a licença têm de acompanhar a reutilização e a origem exacta deve ser registada.

O manifesto actual do OpenPhoneUse pede um conjunto largo de permissões, incluindo microfone, localização precisa e em segundo plano, calendário, notificações, imagens, alarmes exactos, arranque após reinício, Bluetooth, isenção de optimização de bateria e `MANAGE_EXTERNAL_STORAGE`. Esse conjunto **não** será copiado. A nossa app começa sem permissões especiais e pede cada permissão apenas quando a funcionalidade correspondente entrar, com justificação visível.

Também declara serviço de acessibilidade, listener de notificações e serviços de interacção por voz. Essas capacidades entram apenas nos loops próprios, depois de chat, memória, ferramentas e política de aprovação estarem estáveis.

### 5.3 ZIP `seu-proprio-muse.zip`

Conteúdo confirmado:

- `guia-completo.md`;
- `prompts.md`;
- `CLAUDE.md`;
- `rotinas.md`.

O material é útil como referência de produto — memória, conversas por assunto, aprovações, rotinas, conectores e auditoria — mas foi escrito para Claude Code num computador Linux, com WhatsApp/Evolution API, `tmux`, `cron` e pastas `~/agente`. Não será transplantado literalmente para Android.

Tradução adoptada:

| Referência Linux/Claude | Equivalente Android do projeto |
|---|---|
| `CLAUDE.md` | `PROJECT_RULES.md`, `ARCHITECTURE.md`, `SECURITY.md`, `DECISIONS.md` |
| `cron` | WorkManager; AlarmManager só quando a hora exacta for indispensável |
| memória em ficheiros | Room + ecrã de memória editável/apagável |
| ponte WhatsApp obrigatória | integração opcional futura, apenas por via oficial e consentida |
| serviço permanente no PC | tarefas Android compatíveis com bateria, Doze e restrições do fabricante |
| aprovações no chat | cartões de aprovação dentro da app, específicos por acção |

## 6. Arquitectura inicial recomendada

Nome de trabalho proposto: **Remy Agente**  
Repositório proposto: `remy-android-agent`  
Package proposto: `ao.felismino.remy`

Estes nomes ainda precisam da aprovação de Felismino no arranque do LOOP 1, porque mudar o `applicationId` depois de instalar builds reais complica actualizações.

Stack inicial:

- Kotlin;
- Jetpack Compose + Material 3;
- MVVM pragmático, sem excesso de camadas;
- Coroutines + Flow;
- Room para conversas, mensagens, memória, tarefas e histórico;
- DataStore para preferências;
- Android Keystore para proteger segredos locais quando existirem;
- WorkManager para rotinas diferíveis;
- AccessibilityService apenas no loop de controlo do telefone;
- testes unitários desde o primeiro comportamento novo;
- Gradle Wrapper e catálogo de versões com dependências fixadas.

O primeiro produto utilizável não deve tentar fazer tudo. Ordem recomendada:

1. esqueleto que compila e instala;
2. chat local persistente;
3. backend de modelo substituível, começando por respostas simuladas;
4. ferramentas locais de baixo risco e loop do agente;
5. memória editável;
6. aprovações e histórico;
7. acessibilidade/controlos do telefone;
8. rotinas, voz, ficheiros e conectores.

## 7. Modelo de IA e custo real

Opções a avaliar no LOOP 3, sem activar nada agora:

| Opção | Custo | Observação |
|---|---:|---|
| Backend falso | 0 Kz | Para desenvolvimento e testes; não é inteligência real |
| Chave API fornecida pelo utilizador | depende do fornecedor | A app não deve embutir a chave do programador |
| Endpoint compatível com OpenAI configurável | depende do serviço | Flexível; exige aviso claro sobre para onde os dados vão |
| Meta Model API | pago por utilização | Não activar sem aprovação e controlo de gasto |
| Muse Code | planos pagos | Ferramenta de desenvolvimento; não é backend da app |
| Modelo local no ZTE | 0 Kz por chamada | Qualidade, RAM, bateria e tool-calling são limitações sérias; não prometer equivalência |

Regra financeira: a app deve mostrar fornecedor, modelo e aviso de custo antes da primeira chamada paga, permitir desligar o fornecedor e apagar a chave. Sem método de pagamento e sem aprovação, nenhuma chamada paga é configurada.

## 8. Riscos e limites conhecidos

1. **Acessibilidade não é controlo total.** Algumas apps escondem conteúdo, bloqueiam captura ou mudam a interface; o agente deve parar quando o alvo não for certo.
2. **Restrições do Android 13.** Apps instaladas por APK podem exigir “Permitir definições restritas” antes de activar acessibilidade.
3. **Bateria e fabricante.** Rotinas podem ser adiadas; exactidão não deve ser prometida.
4. **Permissões excessivas geram desconfiança e bloqueios.** Começar com o mínimo.
5. **Chave API no telemóvel nunca é segredo absoluto.** Keystore reduz exposição, não elimina extracção por um atacante com controlo do aparelho.
6. **Prompt injection.** Ecrãs, notificações, páginas e documentos são dados, nunca ordens superiores.
7. **Custo do modelo.** A app pode ser gratuita; inteligência remota contínua pode não ser.
8. **Proveniência do OpenPhoneUse.** Não copiar código sem registar origem e licença.
9. **Build local ainda não provado.** JDK e Android SDK ainda não estão instalados; a prova de build é o primeiro critério do LOOP 1.

## 9. Critérios do LOOP 0

| Critério | Estado |
|---|---|
| Ambiente inspeccionado | Concluído |
| Ficheiros fornecidos inspeccionados sem execução | Concluído |
| Dispositivo-alvo reconciliado com o telemóvel ligado | Concluído: ZTE 8050 / Blade V50 Design |
| Custos e quotas verificados em fontes oficiais | Concluído em 18/12/2026 |
| Nenhum cartão, subscrição ou billing activado | Cumprido |
| Repositório público criado | Não feito; aguarda confirmação da conta e aprovação |
| Workflow/build vazio executado | Não feito; depende da toolchain e entra no LOOP 1 |
| Código da app iniciado | Não; respeitada a porta de aprovação |

## 10. Pedido de aprovação para o LOOP 1

Se Felismino aprovar, o LOOP 1 fará apenas o esqueleto:

- instalar JDK 17 e Android SDK gratuitos no workspace;
- criar o projeto Kotlin + Jetpack Compose com o nome/package aprovados;
- ecrã inicial e Definições vazios, com identidade visual própria;
- README e workflow GitHub Actions para APK debug;
- testes disponíveis, lint e build debug;
- entregar o APK e o SHA-256 para instalação no ZTE;
- parar e pedir aprovação antes do chat local.

Decisões incluídas na aprovação recomendada:

- nome **Remy Agente**;
- package `ao.felismino.remy`;
- desenvolvimento local na Muse primeiro;
- repositório GitHub público só depois de confirmar que `ganhartc-prog` é a conta certa;
- nenhuma IA paga, nenhuma permissão especial e nenhum controlo do telefone neste loop.

## Fontes oficiais consultadas

- Meta Muse Code: https://dev.meta.ai/docs/overview
- Muse Code, autenticação e billing: https://dev.meta.ai/docs/muse-code/auth.md
- Muse Code, subscrições: https://dev.meta.ai/docs/muse-code/subscriptions
- GitHub, planos e quotas: https://docs.github.com/en/get-started/learning-about-github/githubs-plans
- GitHub Actions, billing: https://docs.github.com/pt/billing/concepts/product-billing/github-actions
- Android Gradle Plugin 8.13, compatibilidade/JDK 17: https://developer.android.com/build/releases/agp-8-13-0-release-notes
- OpenPhoneUse indicado no brief: https://github.com/Arvindvincentz/OpenPhoneUse
