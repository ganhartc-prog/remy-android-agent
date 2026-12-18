# FEATURE_PARITY_MATRIX — Remy Agente vs OpenPhoneUse (2026-12-18)

Fase 2 do Master Prompt. Classificações: IMPLEMENTED / PARTIALLY / NOT IMPLEMENTED / BLOCKED / NOT APPLICABLE. Complexidade: S/M/L. Prioridade: P0 (núcleo) → P3 (opcional). Nenhum código alterado nesta fase.

## A. Controlo do telemóvel
| Funcionalidade | OpenPhoneUse | Remy actual | Ficheiros | Em falta | Dependências | Segurança | Compl. | Testes | Prio | Estado |
|---|---|---|---|---|---|---|---|---|---|---|
| AccessibilityService | Sim | Sim, activação manual | accessibility/ | — | Nenhuma | Senhas excluídas | — | ZTE | — | IMPLEMENTED |
| Leitura da árvore | Sim | Textos visíveis (máx. 80) | RemyAccessibilityService.kt | Estrutura/roles/bounds | Nenhuma | Não ler senhas | S | Unit+ZTE | P1 | PARTIALLY |
| Screenshot + análise | Sim (marcado) | Não | — | Captura via acessibilidade + envio ao modelo multimodal | Nenhuma (API 30+) | Ecrãs protegidos; privacidade da imagem | M | ZTE | P1 | NOT IMPLEMENTED |
| Elementos numerados | Sim | Não | — | Numerar nós accionáveis | Nenhuma | — | M | Unit | P1 | NOT IMPLEMENTED |
| Tap | Por texto/coords | Por texto exacto | RemyAccessibilityService.kt | Tap por coordenadas/elemento | Nenhuma | Aprovação por acção | S | ZTE | P1 | PARTIALLY |
| Escrever texto | Sim | Campo focado | idem | Focar campo alvo | Nenhuma | Nunca senhas/OTP | S | ZTE | P1 | PARTIALLY |
| Scroll / swipe / long-press | Sim | Não | — | Gestos via dispatchGesture | Nenhuma | Aprovação | M | ZTE | P0 | NOT IMPLEMENTED |
| Back / Home / Recents | Sim | Não | — | performGlobalAction | Nenhuma | Aprovação | S | ZTE | P0 | NOT IMPLEMENTED |
| Abrir apps instaladas | Qualquer | Mapa de 9 apps | tools/RemyTools.kt | Descoberta via PackageManager + queries | Nenhuma | Aprovação; lista visível | S | Unit+ZTE | P0 | PARTIALLY |
| Acções em lote | Sim | Não (1 aprovação/acção) | — | Plano aprovado em bloco | Nenhuma | Aprovação do plano inteiro | M | Unit+ZTE | P2 | NOT IMPLEMENTED |
| Deep links | Sim | YouTube + URLs | RemyTools.kt | Catálogo maior | Nenhuma | Só http/https e esquemas seguros | S | ZTE | P2 | PARTIALLY |
| Validação ao vivo do alvo | Sim | Não | — | Re-ler árvore antes de agir | Nenhuma | Evita tocar no alvo errado | M | Unit | P1 | NOT IMPLEMENTED |
| Detecção de mudança de ecrã | Sim | Não | — | Eventos de janela | Nenhuma | Sem recolha em fundo | M | ZTE | P2 | NOT IMPLEMENTED |
| Verificação pós-acção | Sim | Não | — | Re-ler e confirmar resultado | Nenhuma | — | M | ZTE | P1 | NOT IMPLEMENTED |

## B. Motor de agente
| Funcionalidade | OpenPhoneUse | Remy actual | Ficheiros | Em falta | Dependências | Segurança | Compl. | Testes | Prio | Estado |
|---|---|---|---|---|---|---|---|---|---|---|
| AgentRunner/Loop | Classes próprias | Loop dentro do GeminiClient (5 rondas) | model/GeminiClient.kt | Separar runner com estado | Nenhuma | Limites mantidos | M | Unit | P1 | PARTIALLY |
| ModelBackend/Providers | OpenAI, Anthropic, Gemini, Grok, Groq, OpenRouter, Ollama | Só Gemini | model/ | Abstracção + provedores gratuitos (Groq/OpenRouter/Ollama local) | Nenhuma (HTTP) | Chaves no Keystore; custos 0 | L | Unit+ZTE | P1 | PARTIALLY |
| ToolModule/Registry/Executor | Sim | Registo único em RemyTools | tools/ | Módulos por domínio | Nenhuma | Validação de schema | M | Unit | P2 | PARTIALLY |
| Validação de tool calls | Sim | require() por ferramenta | RemyTools.kt | Schema genérico | Nenhuma | Rejeitar args inválidos | S | Unit | P1 | PARTIALLY |
| Streaming | Sim | Não | — | SSE do Gemini | Nenhuma | — | M | ZTE | P2 | NOT IMPLEMENTED |
| Multi-step | Sim | Até 5 rondas | GeminiClient.kt | Planos longos com checkpoints | Nenhuma | Aprovações mantidas | M | ZTE | P1 | PARTIALLY |
| Cancelamento de tarefa | Sim | Não (fechar app) | — | Botão parar + flag no loop | Nenhuma | Paragem de emergência | S | ZTE | P0 | NOT IMPLEMENTED |
| Limites de execução | Sim | 5 rondas, timeout aprovação | GeminiClient/ChatScreen | Limite de tempo/acções configurável | Nenhuma | — | S | Unit | P1 | PARTIALLY |
| Gestão de planos | Sim | Não | — | Plano visível antes de executar | Nenhuma | Aprovação do plano | M | ZTE | P2 | NOT IMPLEMENTED |
| Tarefas delegadas | Sim | Não | — | Sub-agentes | Modelo | Custo/limites free tier | L | — | P3 | NOT IMPLEMENTED |

## C. Ferramentas do aparelho
| Funcionalidade | OpenPhoneUse | Remy actual | Em falta | Dependências/Permissões | Segurança | Compl. | Prio | Estado |
|---|---|---|---|---|---|---|---|---|
| Info do aparelho | Sim | Modelo/Android/bateria | Armazenamento, rede | Nenhuma | — | S | P3 | PARTIALLY |
| Notificações (ler) | Listener | Não | NotificationListenerService | Acesso especial manual | Privacidade alta; opt-in | M | P2 | NOT IMPLEMENTED |
| Alarmes | Sim | Lembretes (notificação) | AlarmClock intent | Nenhuma | Aprovação | S | P2 | PARTIALLY |
| Calendário | Ler/escrever | Não | Provider ou intent | READ/WRITE_CALENDAR | Aprovação; dados pessoais | M | P1 | NOT IMPLEMENTED |
| Lembretes | Sim | Sim + reagendar no boot | Recorrência | — | — | S | — | IMPLEMENTED |
| Localização | Sim | Não | Fused/manual LocationManager | ACCESS_FINE_LOCATION | Opt-in, só a pedido | M | P2 | NOT IMPLEMENTED |
| Direcções | Sim | Abrir Maps por URL | Deep link geo: | Nenhuma | Aprovação | S | P3 | PARTIALLY |
| Fotos | Sim | Não | Photo Picker | Nenhuma (picker) | Só o escolhido | M | P2 | NOT IMPLEMENTED |
| Ficheiros | Sim | Não | SAF picker + leitura texto | Nenhuma (SAF) | Só o escolhido; conteúdo = dados | M | P1 | NOT IMPLEMENTED |
| Contactos | Via ecrã | Não | Contact picker intent | Nenhuma (picker) | Só o escolhido | S | P2 | NOT IMPLEMENTED |
| Chamadas/mensagens | Via apps do sistema | Partilhar texto | Intents tel:/sms:/WhatsApp com texto pré-preenchido | Nenhuma | Nunca enviar sem confirmação exacta | S | P1 | PARTIALLY |

## D. Memória
| Funcionalidade | Remy actual | Em falta | Compl. | Prio | Estado |
|---|---|---|---|---|---|
| Conversas persistentes | SQLite, lista, apagar | Pesquisa em conversas | S | P2 | PARTIALLY |
| Memória longa | Editável, injectada no prompt | — | — | — | IMPLEMENTED |
| Pesquisa de memória | Não | FTS5 no SQLite | S | P2 | NOT IMPLEMENTED |
| Editar/apagar memória | Sim (UI) | — | — | — | IMPLEMENTED |
| Resumos de conversa | Não | Resumo pelo modelo ao arquivar | M | P3 | NOT IMPLEMENTED |
| Recuperação de contexto | Últimas 20 msgs + memórias | Selecção relevante | M | P2 | PARTIALLY |
| Aprovação de memória | Não (modelo guarda directo) | Confirmar antes de guardar | S | P1 | NOT IMPLEMENTED |

## E. Automação
| Funcionalidade | Remy actual | Em falta | Dependências | Compl. | Prio | Estado |
|---|---|---|---|---|---|---|
| Rotinas (criar/agendar/cancelar) | Não | Modelo de rotina + AlarmManager/WorkManager | WorkManager (nova dep.) ou AlarmManager | L | P1 | NOT IMPLEMENTED |
| Gatilho temporal | Lembretes pontuais | Recorrência diária/semanal | Nenhuma | M | P1 | PARTIALLY |
| Gatilho localização | Não | Geofencing | Play Services (evitar) | L | P3 | NOT IMPLEMENTED |
| Gatilho estado do aparelho | Não | Receivers (bateria, rede, carregamento) | Nenhuma | M | P2 | NOT IMPLEMENTED |
| Histórico de execução | Registo de acções | Histórico por rotina | Nenhuma | S | P2 | PARTIALLY |
| Notificações proactivas | Lembretes | Resumos/avisos | Nenhuma | M | P3 | PARTIALLY |

## F. Interface avançada
| Funcionalidade | Remy actual | Em falta | Permissões | Compl. | Prio | Estado |
|---|---|---|---|---|---|---|
| Overlay flutuante | Não | Janela SYSTEM_ALERT_WINDOW + aprovações fora da app | Acesso especial manual | L | P1 | NOT IMPLEMENTED |
| Voz (entrada/saída) | 🎙 intent + 🔊 TTS pt-PT | Conversa por voz contínua | Nenhuma | M | P2 | PARTIALLY |
| Widgets | Não | Glance/AppWidget | Nenhuma | M | P2 | NOT IMPLEMENTED |
| Cartões de resultado | Não | Cards ricos no chat | Nenhuma | M | P3 | NOT IMPLEMENTED |
| Histórico de actividade | Registo nas Definições | Ecrã próprio filtrável | Nenhuma | S | P2 | PARTIALLY |
| Selecção de modelo/provedor | Modelo editável (Gemini) | Lista por provedor | Nenhuma | S | P1 | PARTIALLY |
| Uso/quotas | Não | Contador local de pedidos | Nenhuma | S | P2 | NOT IMPLEMENTED |
| Layouts responsivos | Telefone vertical | Tablet/paisagem | Nenhuma | S | P3 | PARTIALLY |

## G. Conectores
| Funcionalidade | Remy actual | Em falta | Bloqueio | Compl. | Prio | Estado |
|---|---|---|---|---|---|---|
| Google OAuth | Não | Fluxo OAuth próprio | Precisa client ID do utilizador; verificação Google p/ scopes sensíveis | L | P2 | BLOCKED |
| Gmail | Não | API + scopes | Idem; alternativa: intent de email | L | P2 | BLOCKED |
| Google Calendar | Não | API ou provider local | Provider local dispensa OAuth | M | P1 | NOT IMPLEMENTED |
| MCP remoto | Não | Cliente MCP HTTP | Servidor do utilizador; custo 0 possível | L | P3 | NOT IMPLEMENTED |
| Gestão de permissões de conectores | Não | UI ligar/desligar | Depende dos conectores | M | P3 | NOT IMPLEMENTED |

## Ordem de loops proposta (aguarda aprovação por loop)
1. **LOOP 11 (P0):** gestos (scroll/swipe/long-press), Back/Home, abrir qualquer app instalada, botão Parar (emergência).
2. **LOOP 12 (P1):** árvore rica + elementos numerados + validação ao vivo + verificação pós-acção.
3. **LOOP 13 (P1):** screenshot com análise multimodal (opt-in, aprovação por captura).
4. **LOOP 14 (P1):** provedores gratuitos adicionais (Groq/OpenRouter) + selecção de modelo + contador de uso.
5. **LOOP 15 (P1):** calendário local, ficheiros (SAF), chamadas/mensagens por intent com confirmação.
6. **LOOP 16 (P1):** rotinas temporais recorrentes + histórico.
7. **LOOP 17 (P1/P2):** overlay flutuante com aprovações fora da app.
8. **LOOP 18 (P2):** widgets, pesquisa de memória/conversas, streaming.
9. Conectores Google/MCP só com decisão e credenciais do utilizador (BLOCKED até lá).

Regras mantidas em todos os loops: 0 Kz, sem billing, aprovações para acções sensíveis, nunca pagamentos/senhas/OTP, testes+lint+APK+teste no ZTE antes de declarar feito.
