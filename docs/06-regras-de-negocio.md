# 06 — Regras de Negócio

## 1. Regras Fundamentais da Mecânica (`RN001`–`RN016`)

| Código | Regra |
| :--- | :--- |
| **RN001** | Todo tabuleiro deve conter uma quantidade par de cartas, formada por exatamente 2 cópias por `CardDefinition`. |
| **RN002** | Em uma jogada, o jogador pode manter no máximo 2 cartas em estado de verificação simultaneamente. |
| **RN003** | Toques em cartas já reveladas como par encontrado ou na carta já aberta no primeiro clique da jogada atual devem ser ignorados. |
| **RN004** | Cada tentativa de par (quando a 2ª carta é virada) contabiliza exatamente `1` movimento. |
| **RN005** | Cartas que não formam par devem permanecer visíveis por um breve intervalo antes de retornar ao estado fechado, bloqueando novas viradas durante essa animação. |
| **RN006** | A partida só é considerada concluída quando `matchedPairs == totalPairs`. |
| **RN007** | A precisão é calculada pela relação entre pares totais e movimentos realizados: `accuracy = (totalPairs.toDouble() / moves.coerceAtLeast(1)) * 100.0`, limitada a `100.0%`. |
| **RN008** | Reiniciar uma partida gera um novo embaralhamento, zera movimentos, pares e cronômetro. |
| **RN009** | Abandonar uma partida em andamento encerra a sessão atual sem gravá-la no histórico de partidas concluídas. |

> *Nota:* Os códigos `RN010`–`RN016` permanecem reservados para validações complementares de dificuldade e estado da interface definidos na concepção inicial.

---

## 2. Regras Adicionadas e Atualizadas na Revisão (`RN017`–`RN024`)

| Código | Regra Oficial | Detalhamento Técnico |
| :--- | :--- | :--- |
| **RN017** | Cada partida deverá estar associada a um tema de cartas. | O identificador (`deckId`) e o nome (`deckName`) do tema integram o estado da partida e o `GameResult`. |
| **RN018** | Um tema não poderá conter identificadores de cartas duplicados como se fossem conteúdos diferentes. | Cada `CardDefinition` dentro de um `CardDeck` deve possuir `id` único, validado por testes automatizados. |
| **RN019** | O conjunto de cartas deverá conter pares completos suficientes para a dificuldade escolhida. | `deck.cardCount >= difficulty.totalPairs`. Caso contrário, a combinação deve ser impedida antes de iniciar. |
| **RN020** | O cronômetro continuará contabilizando tempo em segundo plano. | Minimizar o app, alternar de app ou bloquear a tela não suspende a contagem; o cálculo usa diferença entre instantes temporais. |
| **RN021** | Uma pausa manual deverá suspender a contagem. | Somente o acionamento explícito do botão de pausa suspende o avanço do tempo; o tempo pausado não é somado ao `elapsedTime`. |
| **RN022** | O histórico deverá registrar o tema, a dificuldade, os movimentos, o tempo e a conclusão. | Registro gravado apenas ao término válido da partida. |
| **RN023** | Partidas concluídas deverão permanecer disponíveis no histórico. | Dados persistem entre reinicializações do app e atualizações de versão, salvo exclusão explícita pelo usuário. |
| **RN024** | Estatísticas gerais deverão considerar somente os registros válidos definidos pelo sistema. | Registros inconsistentes (ex.: `totalPairs <= 0` ou `moves <= 0`) são descartados ou sanitizados no cálculo estatístico. |

---

## 3. Distinção Oficial de Estados Temporais

Para evitar ambiguidade em estatísticas futuras e testes:

| Situação | Comportamento do Cronômetro | Entra no `elapsedTime` da partida? |
| :--- | :--- | :--- |
| Jogando normalmente (primeiro plano) | Conta normalmente | **Sim** |
| App minimizado / outro app aberto | Continua contando (`RN020`) | **Sim** |
| Tela do dispositivo bloqueada | Continua contando (`RN020`) | **Sim** |
| Pausa manual acionada (`RF043`) | Congelado (`RN021`) | **Não** |
| Partida concluída / reiniciada / abandonada | Interrompido | N/A |
