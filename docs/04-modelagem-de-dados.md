# 04 — Modelagem de Dados

## 1. Estratégia de Armazenamento

O aplicativo combina três mecanismos locais de dados:

1. **Recursos Estáticos Locais (`decks/` + `res/drawable/`):** Definições dos conjuntos de cartas (`CardDeck` e `CardDefinition`). Como são conjuntos locais curados no projeto, não precisam ser duplicados no Room.
2. **Room Database (`1.1.0`):** Persistência estruturada e consultável do histórico completo de partidas concluídas (`GameResult`).
3. **Jetpack DataStore:** Preferências do usuário (`themeMode`, `soundEnabled`) e snapshot temporal leve para recuperação de partida ativa.

---

## 2. Diagrama Entidade-Relacionamento (Conceitual)

```mermaid
erDiagram
    CARD_DECK {
        string id PK
        string name
        string description
        string thumbnail
        int cardCount
        boolean isDefault
    }

    CARD_DEFINITION {
        string id PK
        string deckId FK
        string name
        string imageResource
        string description
    }

    GAME_RESULT {
        long id PK
        string deckId
        string deckName
        string difficulty
        int moves
        long elapsedTime
        int totalPairs
        int matchedPairs
        double accuracy
        long completedAt
        string gameMode
    }

    CARD_DECK ||--|{ CARD_DEFINITION : contains
    CARD_DECK ||--o{ GAME_RESULT : used_in
```

---

## 3. Dicionário de Dados

### 3.1 Entidade Persistida — `GameResult` (Tabela `game_results`)

Registra exclusivamente partidas **concluídas**, garantindo integridade do histórico e evitando registros órfãos.

| Campo | Tipo Kotlin / SQLite | Obrigatório | Descrição |
| :--- | :--- | :--- | :--- |
| `id` | `Long` (`INTEGER PK AUTOINCREMENT`) | Sim | Identificador único do registro |
| `difficulty` | `String` (`TEXT`) | Sim | Dificuldade jogada (`EASY`, `MEDIUM`, `HARD`, `CUSTOM`) |
| `deckId` | `String` (`TEXT`) | Sim | Identificador do tema de cartas utilizado |
| `deckName` | `String` (`TEXT`) | Sim | Nome do tema no momento da partida (preserva histórico mesmo se rótulo mudar) |
| `moves` | `Int` (`INTEGER`) | Sim | Quantidade total de jogadas (tentativas de par) |
| `elapsedTime` | `Long` (`INTEGER`) | Sim | Tempo efetivo de jogo em segundos |
| `totalPairs` | `Int` (`INTEGER`) | Sim | Total de pares do tabuleiro |
| `matchedPairs` | `Int` (`INTEGER`) | Sim | Total de pares encontrados (igual a `totalPairs` na conclusão) |
| `accuracy` | `Double` (`REAL`) | Sim | Precisão percentual (`0.0` a `100.0`) |
| `completedAt` | `Long` (`INTEGER`) | Sim | Timestamp UTC (milissegundos) da conclusão da partida |
| `gameMode` | `String` (`TEXT`) | Sim | Modo de jogo (`CLASSIC` na v1.0/v1.1; `TIMED` na v1.3) |

> **Observação sobre `isCompleted`:** Conforme decisão de modelagem, optamos por persistir no histórico definitivo apenas partidas concluídas, tornando dispensável armazenar registros incompletos na tabela principal.

---

### 3.2 Entidades Conceituais em Memória / Recursos Locais

#### `CardDeck`
| Campo | Tipo | Descrição |
| :--- | :--- | :--- |
| `id` | `String` | Identificador único do tema (ex.: `"animals"`, `"food"`, `"nature"`, `"objects"`) |
| `name` | `String` | Nome exibido na seleção de tema |
| `description` | `String` | Breve descrição do conjunto |
| `thumbnail` | `Int` / `String` | Recurso visual de capa do tema |
| `cardCount` | `Int` | Quantidade de cartas distintas disponíveis no tema |
| `isDefault` | `Boolean` | Indica se é o tema padrão selecionado inicialmente |

#### `CardDefinition`
| Campo | Tipo | Descrição |
| :--- | :--- | :--- |
| `id` | `String` | Identificador único da carta dentro do tema (sem duplicidades — `RN018`) |
| `deckId` | `String` | Identificador do `CardDeck` ao qual pertence |
| `name` | `String` | Rótulo acessível da carta |
| `imageResource` | `Int` | Referência ao recurso local (`@DrawableRes`) |
| `description` | `String` | Descrição textual para acessibilidade (`contentDescription`) |

---

### 3.3 Preferências e Estado Auxiliar (DataStore)

| Chave | Tipo | Padrão | Finalidade |
| :--- | :--- | :--- | :--- |
| `theme_mode` | `String` | `"SYSTEM"` | Tema visual (`LIGHT`, `DARK`, `SYSTEM`) |
| `sound_enabled` | `Boolean` | `true` | Habilita/desabilita efeitos sonoros (`RF041`) |
| `last_selected_deck_id` | `String` | `"animals"` | Lembrar último tema selecionado |
| `active_timer_snapshot` | Objeto/Chaves | `null` | Dados de referência temporal para recuperação após fechamento do processo |

---

## 4. Política de Estatísticas Derivadas

As estatísticas apresentadas em `StatisticsScreen` **não são armazenadas em contadores redundantes** no banco; são calculadas sob demanda pelo `StatisticsCalculator` a partir da lista de `GameResult`:

- Total de partidas concluídas e total de vitórias
- Média de movimentos e média de tempo
- Melhor tempo e menor quantidade de movimentos (global, por dificuldade e por tema + dificuldade)
- Precisão média
- Tema mais utilizado e dificuldade mais utilizada
- Sequência atual de vitórias e maior sequência histórica (`1.2.0`)
