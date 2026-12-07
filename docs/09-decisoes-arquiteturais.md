# 09 — Registro de Decisões Arquiteturais (ADRs)

## ADR-001 — Stack Kotlin + Jetpack Compose + Material 3
- **Status:** Aprovado (`DP009`)
- **Contexto:** O projeto visa desenvolvimento nativo Android moderno para uso pessoal e evolução incremental.
- **Decisão:** Adotar Kotlin (`2.2.10`) com Jetpack Compose (Material 3) e fluxo de estado unidirecional via `StateFlow` em `ViewModel`.
- **Consequências:** Menor código boilerplate de UI, suporte direto a animações declarativas (como rotação 3D de cartas) e fácil suporte a temas claro/escuro.

## ADR-002 — Funcionamento 100% Offline com Room e DataStore
- **Status:** Aprovado (`DP008`, `DP010`)
- **Contexto:** Não há necessidade de sincronização em nuvem ou autenticação.
- **Decisão:** Utilizar **Room** para o histórico estruturado de partidas concluídas (`GameResult`) e **Jetpack DataStore** para preferências leves e snapshot de estado temporal.
- **Consequências:** Zero dependência de rede, inicialização rápida e consultas locais filtráveis com segurança de tipos.

## ADR-003 — Cronômetro Contínuo Baseado em Referências Temporais (`elapsedRealtime`)
- **Status:** Aprovado (`DP005`, `RF010/RNF008`)
- **Contexto:** Um contador por `delay(1000)` para quando o aplicativo vai para segundo plano ou o processo é suspenso. Ao mesmo tempo, manter um `ForegroundService` contínuo apenas para contar segundos consumiria bateria sem necessidade.
- **Decisão:** Calcular o tempo decorrido pela diferença entre instantes usando `SystemClock.elapsedRealtime()` em memória e persistir um snapshot de referência para reconciliação após segundo plano, encerramento de processo ou reinicialização do dispositivo. Pausa manual consolida o tempo acumulado e suspende novos acréscimos até a retomada.
- **Consequências:** Contagem exata em background sem serviço persistente; requer testes específicos de reconciliação temporal e tratamento de casos de borda (mudança de relógio e reboot).

## ADR-004 — Baralhos Definidos em Recursos Locais Desacoplados
- **Status:** Aprovado (`DP003`, `RF026`, `RF027`)
- **Contexto:** Os temas de cartas (*Animais*, *Alimentos*, *Natureza*, *Objetos*) são recursos estáticos incluídos no APK e podem crescer nas versões seguintes.
- **Decisão:** Modelar `CardDeck` e `CardDefinition` em catálogo local acessível via `DeckRepository`, referenciando drawables locais sem acoplamento com `GameEngine`.
- **Consequências:** Novos conjuntos de cartas podem ser adicionados sem alterar regras de negócio nem exigir migrações complexas de banco para cartas estáticas.

## ADR-005 — Persistir Apenas Partidas Concluídas no Histórico Definitivo
- **Status:** Aprovado (Seção 4.1 da especificação)
- **Contexto:** Partidas abandonadas ou em andamento não devem poluir estatísticas e recordes.
- **Decisão:** Criar registros definitivos na tabela `game_results` apenas quando a partida é concluída (`RN009`, `RN022`). Eventual recuperação de partida em andamento usa armazenamento auxiliar separado.
- **Consequências:** Simplifica consultas de histórico/estatísticas e elimina a necessidade de filtrar registros incompletos em toda query.

## ADR-006 — Orientação Vertical Fixa (`Portrait`)
- **Status:** Aprovado (`DP004`)
- **Contexto:** Tabuleiros de memória exigem proporção previsível das grades de cartas em telas móveis.
- **Decisão:** Priorizar e travar o layout na orientação vertical, adaptando espaçamentos e tamanhos de carta para diferentes resoluções de tela em retrato.
- **Consequências:** Simplifica o cálculo responsivo da grade de cartas e evita perda de legibilidade em grades maiores.
