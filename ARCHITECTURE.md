# Arquitectura

## Princípio
Um núcleo pequeno e testável antes de qualquer controlo do telefone: interface, persistência local, motor de agente, ferramentas validadas, memória e aprovações.

## Módulos previstos
- `app`: arranque, navegação e tema.
- `core`: base de dados, rede, segurança, permissões e registo.
- `data`: repositórios locais/remotos.
- `domain`: modelos e casos de uso.
- `ai`: `AgentRunner`, `AgentLoop`, `ModelBackend`, router e parser de ferramentas.
- `tools`: registo, executor e módulos de ferramentas por família.
- `accessibility`: serviço, leitura da árvore, controlador de gestos e filtro de segurança.
- `memory`: repositório e política de memória.
- `routines`: WorkManager/AlarmManager e histórico.
- `approvals`: classificação de risco, cartões e expiração.
- `ui`: chat, memória, rotinas, actividade e definições.

Não criar todos os módulos de uma vez; cada loop adiciona apenas o necessário.

## Fluxo do agente
Pedido → validar sessão/permissões → contexto mínimo e memória autorizada → estado do ecrã só se necessário → modelo → validar chamada de ferramenta → classificar risco → aprovação quando exigida → executar → verificar resultado real → devolver resultado ao modelo ou responder.

Limites obrigatórios: passos, tempo, tamanho de contexto, cancelamento imediato e repetição controlada.

## Ferramentas
Cada ferramenta declara nome estável, descrição, esquema JSON, permissões, risco, execução tipada e testes. O modelo só invoca ferramentas registadas.

## Memória
Local, categorizada, com origem/data/estado de aprovação. Consultável, editável, exportável e apagável. Nunca guardar credenciais ou segredos.
