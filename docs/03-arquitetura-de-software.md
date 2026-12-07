# 03 — Arquitetura de Software (SAD)

## 1. Visão Geral Arquitetural

O aplicativo adota uma arquitetura em camadas inspirada em **Clean Architecture pragmática + MVVM (Unidirectional Data Flow)** com Jetpack Compose:

- **Presentation:** Telas Compose (`*Screen`), diálogos e componentes de UI observando `StateFlow` imutáveis expostos pelos `ViewModel`s.
- **Application / ViewModels:** Orquestração de estado de tela, eventos do usuário, efeitos colaterais e integração com ciclo de vida.
- **Domain:** Regras puras do jogo (`GameEngine`, `GameRules`), cálculo temporal (`GameTimer`), cálculo de estatísticas (`StatisticsCalculator`), avaliação de conquistas (`AchievementManager`) e modelos de domínio.
- **Data:** Repositórios (`GameRepository`, `DeckRepository`, `SettingsRepository`), banco Room, preferências DataStore e catálogo local de baralhos/assets.

```mermaid
flowchart TB
    subgraph Presentation["Presentation (Jetpack Compose)"]
        Screens["Home · DeckSelection · Difficulty · Game · Result · History · Statistics · Settings"]
    end

    subgraph App["Application (ViewModels)"]
        GVM["GameViewModel"]
        HVM["HistoryViewModel"]
        SVM["SettingsViewModel"]
    end

    subgraph Domain["Domain (Regras e Modelos)"]
        GE["GameEngine & GameRules"]
        GT["GameTimer"]
        SC["StatisticsCalculator"]
        AM["AchievementManager"]
    end

    subgraph Data["Data (Repositórios e Fontes Locais)"]
        GR["GameRepository"]
        DR["DeckRepository"]
        SR["SettingsRepository"]
        Room[("Room (Histórico)")]
        DS[("DataStore (Preferências / Estado)")]
        Assets[("Recursos Locais (Baralhos)")]
    end

    Screens --> App
    GVM --> GE
    GVM --> GT
    GVM --> DR
    GVM --> GR
    HVM --> GR
    HVM --> SC
    HVM --> AM
    SVM --> SR

    GR --> Room
    DR --> Assets
    SR --> DS
```

---

## 2. Responsabilidades dos Componentes

| Componente | Camada | Responsabilidade |
| :--- | :--- | :--- |
| **DeckRepository** | Data | Disponibilizar os conjuntos de cartas (`CardDeck`) e suas definições (`CardDefinition`) a partir de recursos locais. |
| **GameEngine / GameRules** | Domain | Montar o tabuleiro embaralhado, validar viradas de cartas, checar pares, contar movimentos, calcular precisão e detectar vitória. |
| **GameTimer** | Domain / Core | Calcular o tempo decorrido via `SystemClock.elapsedRealtime()`, gerenciar pausa manual e reconciliar períodos em segundo plano com referência persistida. |
| **GameRepository** | Data | Salvar partidas concluídas, consultar histórico com filtros e manter estado recuperável de partida ativa quando necessário. |
| **StatisticsCalculator** | Domain | Derivar totais, médias, melhores tempos/movimentos, tema/dificuldade favoritos e sequência de vitórias a partir do histórico. |
| **AchievementManager** | Domain (`1.2.0`) | Avaliar critérios de desbloqueio de conquistas com base em eventos de conclusão e estatísticas. |
| **SettingsRepository** | Data | Ler e persistir preferências do usuário (tema visual, efeitos sonoros) via Jetpack DataStore. |

> **Princípio de simplicidade:** Os componentes representam responsabilidades conceituais. Não é obrigatório criar classes artificiais quando uma função ou módulo coeso atender melhor sem fragmentação excessiva.

---

## 3. Estrutura de Pacotes Planejada

```text
com.kaua.memorygame/          # (ou com.kaua.jogodamemoria — confirmar na Etapa 1)
│
├── core/
│   ├── navigation/           # Definição de rotas e NavHost
│   ├── theme/                # Paleta, tipografia, formas e Theme.kt
│   └── util/                 # Utilitários (formatação de tempo, áudio, helpers)
│
├── domain/
│   ├── model/
│   │   ├── Card.kt
│   │   ├── CardDeck.kt
│   │   ├── GameResult.kt
│   │   └── GameDifficulty.kt
│   │
│   ├── game/
│   │   ├── GameEngine.kt
│   │   ├── GameRules.kt
│   │   └── GameTimer.kt
│   │
│   └── statistics/
│       └── StatisticsCalculator.kt
│
├── data/
│   ├── local/
│   │   ├── database/         # AppDatabase, GameResultEntity, GameResultDao
│   │   ├── preferences/      # DataStore (Settings & Timer snapshot)
│   │   └── decks/            # Definições estáticas dos temas de cartas
│   │
│   └── repository/           # Implementações de DeckRepository, GameRepository, SettingsRepository
│
└── feature/
    ├── home/                 # HomeScreen
    ├── deck/                 # DeckSelectionScreen
    ├── game/                 # DifficultyScreen, GameScreen, PauseDialog, GameViewModel
    ├── result/               # ResultScreen
    ├── history/              # HistoryScreen, GameDetailsScreen, HistoryViewModel
    ├── statistics/           # StatisticsScreen
    ├── achievements/         # AchievementsScreen (v1.2.0)
    └── settings/             # SettingsScreen, SettingsViewModel
```

---

## 4. Arquitetura do Cronômetro Contínuo em Segundo Plano

Para atender ao requisito `RF010 / RNF008` sem criar serviços em segundo plano desnecessários (`WorkManager`/`Service` contínuo), o `GameTimer` opera sobre **cálculo diferencial de instantes**:

```mermaid
stateDiagram-v2
    [*] --> Idle: Partida não iniciada
    Idle --> Running: Iniciar partida\n(salva elapsedRealtimeRef + wallClockRef)
    Running --> Running: App minimizado / Tela bloqueada\n(ao retornar, recalcula delta)
    Running --> Paused: Pausa manual (RF043)\n(consolida accumulatedMs)
    Paused --> Running: Retomar partida\n(renova elapsedRealtimeRef)
    Running --> Stopped: Vitória / Abandonar / Reiniciar
    Paused --> Stopped: Abandonar / Reiniciar
    Stopped --> [*]
```

### Estratégia de Reconciliação
1. **Em memória / processo vivo:** `tempoAtualMs = accumulatedActiveMs + (SystemClock.elapsedRealtime() - activeSegmentStartElapsedMs)`.
2. **Em caso de encerramento de processo (mesmo boot):** persiste-se `activeSegmentStartElapsedMs`, `accumulatedActiveMs`, `isPaused` e `lastBootCount` (`Settings.Global.BOOT_COUNT`, quando disponível) + `wallClockAnchorMs` como fallback defensivo caso haja reinicialização do dispositivo.
3. **Alteração manual do relógio:** durante o mesmo boot, `elapsedRealtime()` não é afetado por mudanças na hora do sistema; após reboot, comparações de fallback validam `delta >= 0` para evitar tempos negativos.
