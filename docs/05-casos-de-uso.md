# 05 — Casos de Uso e Fluxo de Navegação

## 1. Fluxo Geral de Navegação

```mermaid
flowchart TD
    Launch(["Abrir aplicativo"]) --> Home["HomeScreen (Menu principal)"]

    Home --> Diff["DifficultyScreen (Selecionar dificuldade)"]
    Home --> Hist["HistoryScreen (Histórico)"]
    Home --> Stats["StatisticsScreen (Estatísticas)"]
    Home --> Ach["AchievementsScreen (Conquistas - v1.2)"]
    Home --> Set["SettingsScreen (Configurações)"]

    Diff --> Deck["DeckSelectionScreen (Selecionar tema)"]
    Deck --> Game["GameScreen (Preparar tabuleiro e jogar)"]

    Game --> Pause["PauseDialog (Pausa manual)"]
    Pause --> Game
    Pause --> Home

    Game --> Check{"Partida concluída?"}
    Check -- "Não" --> Game
    Check -- "Sim" --> Result["ResultScreen (Resultado)"]

    Result --> Save["Salvar histórico e atualizar estatísticas/recordes"]
    Result --> Game
    Result --> Home

    Hist --> Details["GameDetailsScreen (Detalhes da partida)"]
```

---

## 2. Mapa de Telas Previstas

| Tela | Responsabilidade | Versão Alvo |
| :--- | :--- | :--- |
| `HomeScreen` | Menu principal com acesso rápido a nova partida e módulos | `1.0.0` |
| `DifficultyScreen` | Escolha da dificuldade (quantidade de pares / grade) | `1.0.0` |
| `DeckSelectionScreen` | Escolha do tema de cartas antes de iniciar | `1.0.0` |
| `GameScreen` | Tabuleiro interativo, HUD (tempo, movimentos, tema), reiniciar/abandonar | `1.0.0` |
| `PauseDialog` | Sobreposição de pausa manual que suspende o cronômetro | `1.0.0` |
| `ResultScreen` | Resumo da partida concluída, precisão e ações pós-jogo | `1.0.0` |
| `HistoryScreen` | Lista de partidas concluídas com filtros por tema e dificuldade | `1.1.0` |
| `GameDetailsScreen` | Detalhamento completo de uma partida registrada | `1.1.0` |
| `StatisticsScreen` | Indicadores agregados e recordes | `1.1.0` |
| `AchievementsScreen` | Lista de conquistas desbloqueadas e bloqueadas | `1.2.0` |
| `SettingsScreen` | Tema visual (claro/escuro/automático), som e limpeza de dados | `1.1.0` |

---

## 3. Casos de Uso Principais

### UC01 — Iniciar Nova Partida com Tema e Dificuldade
- **Ator:** Jogador
- **Pré-condição:** Aplicativo aberto na `HomeScreen`.
- **Fluxo Principal:**
  1. Jogador seleciona **Nova Partida**.
  2. Sistema exibe `DifficultyScreen` com os níveis disponíveis.
  3. Jogador seleciona uma dificuldade.
  4. Sistema exibe `DeckSelectionScreen` com os temas disponíveis e quantidade de cartas.
  5. Jogador seleciona um tema (ex.: *Animais*).
  6. Sistema valida que o tema possui pares suficientes (`RN019`), embaralha as cartas e abre `GameScreen` iniciando o cronômetro.

### UC02 — Jogar Turno e Concluir Partida
- **Ator:** Jogador
- **Fluxo Principal:**
  1. Jogador toca em uma primeira carta fechada; a carta é revelada com animação.
  2. Jogador toca em uma segunda carta fechada; movimento é incrementado (`+1`).
  3. Se os IDs de conteúdo coincidirem (`cardDefinitionId`), ambas permanecem abertas como par encontrado.
  4. Caso contrário, após breve intervalo visual, ambas voltam ao estado fechado.
  5. Ao encontrar o último par, o cronômetro é interrompido, a precisão é calculada e `ResultScreen` é exibida (salvando no histórico na `1.1.0+`).

### UC03 — Minimizar Aplicativo ou Bloquear Tela Durante Partida
- **Ator:** Jogador / Sistema Android
- **Fluxo Principal:**
  1. Partida está em andamento com cronômetro ativo.
  2. Jogador minimiza o app, alterna para outro app ou bloqueia a tela.
  3. Sistema persiste referência temporal (`SystemClock.elapsedRealtime()` / âncora).
  4. Jogador retorna ao aplicativo após `N` segundos/minutos.
  5. Sistema reconcilia o tempo decorrido e exibe o cronômetro atualizado somando o período em segundo plano (`RN020`).

### UC04 — Pausar e Retomar Manualmente
- **Ator:** Jogador
- **Fluxo Principal:**
  1. Durante a partida, jogador toca no botão **Pausar**.
  2. Sistema consolida o tempo acumulado até o momento, suspende a contagem (`RN021`) e exibe `PauseDialog` (ocultando o tabuleiro para evitar visualização indevida).
  3. Jogador toca em **Continuar**.
  4. Sistema renova a referência temporal e retoma o cronômetro exatamente de onde parou.

### UC05 — Consultar e Filtrar Histórico (`1.1.0`)
- **Ator:** Jogador
- **Fluxo Principal:**
  1. Jogador acessa **Histórico** a partir da `HomeScreen`.
  2. Sistema lista partidas concluídas ordenadas da mais recente para a mais antiga.
  3. Jogador aplica filtros por dificuldade e/ou tema.
  4. Jogador toca em um item para abrir `GameDetailsScreen` com todas as métricas da partida.

### UC06 — Consultar Estatísticas e Recordes (`1.1.0`)
- **Ator:** Jogador
- **Fluxo Principal:**
  1. Jogador acessa **Estatísticas**.
  2. Sistema executa `StatisticsCalculator` sobre os resultados válidos salvos no Room.
  3. Sistema exibe médias, melhores tempos/movimentos por dificuldade e tema, tema favorito e precisão média.

### UC07 — Configurar Tema Visual e Efeitos Sonoros (`1.1.0`)
- **Ator:** Jogador
- **Fluxo Principal:**
  1. Jogador acessa **Configurações**.
  2. Jogador alterna preferência de tema (Claro, Escuro ou Automático) ou liga/desliga efeitos sonoros.
  3. Sistema persiste no DataStore e aplica imediatamente na interface e no feedback sonoro.
