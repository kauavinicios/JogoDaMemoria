# 07 — Plano de Testes e Matriz de Rastreabilidade

## 1. Estratégia de Testes

A verificação da qualidade do **Jogo da Memória** combina três níveis complementares:

1. **Testes Unitários (JVM — `app/src/test/`):**
   - `GameEngine` / `GameRules` (embaralhamento, pares, bloqueio de 3ª carta, movimentos, precisão, vitória).
   - `GameTimer` (relógio monotônico injetável, continuidade em segundo plano, pausa manual, retomada, proteção contra delta negativo).
   - `DeckRepository` (integridade dos baralhos, ausência de IDs duplicados, pares suficientes por dificuldade).
   - `StatisticsCalculator` e `AchievementManager`.
2. **Testes Instrumentados / UI (Compose Test + Room In-Memory — `app/src/androidTest/`):**
   - Fluxos de seleção de dificuldade e tema, virada de cartas, pausa, resultado.
   - DAO Room (`GameResultDao`) e migrações sem perda de histórico.
3. **Testes Manuais / Exploratórios de Ciclo de Vida:**
   - Minimizar o app, alternar entre apps, bloquear tela, aguardar longo período, encerramento de processo e reinicialização do aparelho.

---

## 2. Casos de Teste Base (`CT001`–`CT020`)

| ID | Cenário | Resultado Esperado |
| :--- | :--- | :--- |
| **CT001** | Abrir aplicativo | Menu principal exibido corretamente em orientação vertical |
| **CT002** | Selecionar dificuldade fácil/média/difícil | Tabuleiro gerado com a quantidade exata de pares da dificuldade |
| **CT003** | Virar duas cartas iguais | Cartas permanecem reveladas, `matchedPairs` e `moves` incrementam |
| **CT004** | Virar duas cartas diferentes | `moves` incrementa e cartas retornam ao estado fechado após intervalo |
| **CT005** | Tocar em carta já combinada ou na mesma carta | Ação ignorada; movimentos não incrementam |
| **CT006** | Tentar virar 3ª carta durante resolução de erro | Ação bloqueada até finalizar desvirada |
| **CT007** | Encontrar todos os pares | Partida conclui, cronômetro para e `ResultScreen` exibe métricas |
| **CT008** | Reiniciar partida | Novo embaralhamento; movimentos, pares e tempo zerados |
| **CT009** | Abandonar partida | Retorna ao menu sem registrar partida incompleta no histórico |

---

## 3. Casos de Teste da Revisão (`CT021`–`CT040`)

| ID | Teste | Resultado Esperado |
| :--- | :--- | :--- |
| **CT021** | Selecionar tema de animais | Cartas carregadas pertencem ao tema Animais |
| **CT022** | Selecionar tema de alimentos | Cartas carregadas pertencem ao tema Alimentos |
| **CT023** | Trocar de tema | Novo conjunto carregado corretamente antes da partida |
| **CT024** | Verificar pares de cada tema | Todos os baralhos possuem IDs únicos e pares completos suficientes |
| **CT025** | Minimizar aplicativo durante partida | Tempo continua contando com precisão ao retornar |
| **CT026** | Bloquear tela durante partida | Tempo continua contando durante o bloqueio |
| **CT027** | Retornar ao aplicativo após segundo plano | Cronômetro reconciliado e exibindo tempo atualizado |
| **CT028** | Pausar manualmente | Tempo deixa de avançar e diálogo de pausa aparece |
| **CT029** | Retomar partida | Tempo volta a avançar a partir do valor congelado |
| **CT030** | Consultar histórico | Partidas concluídas exibidas com tema, dificuldade e métricas |
| **CT031** | Filtrar histórico por dificuldade | Apenas resultados da dificuldade selecionada são exibidos |
| **CT032** | Filtrar histórico por tema | Apenas resultados do tema selecionado são exibidos |
| **CT033** | Consultar recordes | Melhor tempo e menores movimentos apresentados corretamente |
| **CT034** | Consultar estatísticas | Médias, totais e precisão média calculados corretamente |
| **CT035** | Desbloquear conquista (`1.2.0`) | Critério de conquista avaliado e desbloqueio registrado |
| **CT036** | Consultar sequência de vitórias (`1.2.0`) | Sequência atual e máxima calculadas corretamente |
| **CT037** | Alterar tema visual | Interface atualiza entre Claro, Escuro e Automático |
| **CT038** | Desativar efeitos sonoros | Nenhum efeito sonoro é reproduzido durante o jogo |
| **CT039** | Jogar no modo temporizado (`1.3.0`) | Limite de tempo respeitado e encerramento por tempo esgotado |
| **CT040** | Alterar dificuldade personalizada (`1.2.0`) | Tabuleiro corresponde à quantidade configurada |

---

## 4. Cenários de Borda Obrigatórios

- Encerramento inesperado do processo pelo sistema durante uma partida.
- Reinicialização do aparelho com partida ativa persistida.
- Alteração manual da data e hora do sistema durante a partida.
- Retorno ao jogo depois de várias horas em segundo plano.
- Histórico vazio (estado vazio amigável em `HistoryScreen` e `StatisticsScreen`).
- Validação de ausência/falha de recurso de imagem em um conjunto.
- Atualização futura do aplicativo (migração Room) sem perda do histórico.

---

## 5. Matriz de Rastreabilidade (Requisitos × Regras × Testes)

| Requisito / Regra | Casos de Teste Associados | Versão Alvo |
| :--- | :--- | :--- |
| `RF001`, `RF002`, `RF003`, `RF018` | `CT001`, `CT002` | `1.0.0` |
| `RF004`–`RF009`, `RF011`, `RF012` | `CT003`, `CT004`, `CT005`, `CT006`, `CT007` | `1.0.0` |
| `RF013`, `RF014` | `CT008`, `CT009` | `1.0.0` |
| `RF025`–`RF028`, `RN017`–`RN019` | `CT021`, `CT022`, `CT023`, `CT024` | `1.0.0` |
| `RF010/RNF008`, `RF043`, `RN020`, `RN021` | `CT025`, `CT026`, `CT027`, `CT028`, `CT029` + Cenários de borda | `1.0.0` |
| `RF016`, `RF017`, `RF029`–`RF033`, `RN022`, `RN023` | `CT030`, `CT031`, `CT032` | `1.1.0` |
| `RF034`–`RF036`, `RN024` | `CT033`, `CT034` | `1.1.0` |
| `RF041`, `RF042` | `CT037`, `CT038` | `1.1.0` |
| `RF037`, `RF038`, `RF040`, `RF044` | `CT035`, `CT036`, `CT040` | `1.2.0` |
| `RF039` | `CT039` | `1.3.0` |
