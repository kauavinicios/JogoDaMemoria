# 08 — Plano de Desenvolvimento e Entregas

## 1. Estratégia de Versionamento Semântico

O código do aplicativo seguirá **Semantic Versioning (`MAJOR.MINOR.PATCH`)**:

- **`1.0.0`** — Primeira versão funcional (núcleo jogável completo).
- **`1.1.0`** — Persistência (Room + DataStore), histórico, estatísticas e personalização.
- **`1.2.0`** — Progressão (conquistas, sequência de vitórias, dificuldade personalizada e novos baralhos).
- **`1.3.0`** — Novos modos (limite de tempo, desafios e polimento de animações/acessibilidade).

A versão da documentação é controlada de forma independente no histórico do repositório.

---

## 2. Escopo por Versão

### Versão `1.0.0` — Jogo Funcional (Primeira Entrega)
- Estrutura de pacotes Android, orientação vertical e navegação base.
- Identidade visual inicial e tema Compose.
- Menu principal (`HomeScreen`).
- Seleção de dificuldades (`DifficultyScreen`).
- Seleção de temas de cartas (`DeckSelectionScreen`) com os 4 baralhos locais (*Animais*, *Alimentos*, *Natureza*, *Objetos*).
- Mecânica completa de cartas (`GameEngine`, animações, bloqueio de interação, pares).
- Cronômetro contínuo em segundo plano (`GameTimer` com `SystemClock.elapsedRealtime()`) + pausa manual (`PauseDialog`).
- Contagem de movimentos, precisão e tela de resultado final (`ResultScreen`).
- Reiniciar e abandonar partida.
- Testes unitários do motor de jogo, baralhos e cronômetro.

### Versão `1.1.0` — Dados e Personalização
- Banco Room (`GameResultEntity`, `GameResultDao`, `AppDatabase`) e `GameRepository`.
- Jetpack DataStore (`SettingsRepository`) e snapshot de recuperação temporal.
- Histórico completo (`HistoryScreen`) com filtros por tema e dificuldade.
- Tela de detalhes da partida (`GameDetailsScreen`).
- Recordes e estatísticas gerais (`StatisticsCalculator` + `StatisticsScreen`).
- Temas claro, escuro e automático + tela de configurações (`SettingsScreen`).
- Efeitos sonoros configuráveis e opção para limpar histórico.

### Versão `1.2.0` — Progressão
- Sistema de conquistas (`AchievementManager` + `AchievementsScreen`).
- Sequência atual e máxima de vitórias.
- Estatísticas avançadas e evolução ao longo do tempo.
- Ampliação dos conjuntos de cartas.
- Personalização da dificuldade.

### Versão `1.3.0` — Novos Modos
- Modo com limite de tempo.
- Novos desafios.
- Melhorias de animação, feedback tátil/visual e acessibilidade.

---

## 3. Cronograma Estimado de Referência

| Frente de Trabalho | Estimativa |
| :--- | :--- |
| Documentação e decisões | 2–3 dias |
| Preparação Android Studio | 1 dia |
| Estrutura e navegação | 2–3 dias |
| Mecânica principal | 3–5 dias |
| Interface e temas | 3–4 dias |
| Persistência e histórico | 2–4 dias |
| Estatísticas e conquistas | 3–5 dias |
| Modos adicionais | 2–4 dias |
| Testes e ajustes | 3–5 dias |

**Estimativa total:** cerca de **3 a 5 semanas** em ritmo parcial, sujeita a ajustes conforme a evolução de cada etapa.

---

## 4. Plano Executivo em Etapas (Fluxo no Repositório)

| Etapa | Foco | Versão |
| :--- | :--- | :--- |
| **Etapa 0** | Pacote documental formal (`README.md` + `docs/01`–`12`) | Spec v1.0 |
| **Etapa 1** | Estrutura base, alinhamento de pacote, orientação, tema visual e navegação | `1.0.0` |
| **Etapa 2** | Domínio (`Card`, `CardDeck`, `GameEngine`, `GameTimer`) e baralhos locais | `1.0.0` |
| **Etapa 3** | Telas `1.0.0` (`Home`, `Difficulty`, `DeckSelection`, `Game`, `Pause`, `Result`) e testes | `1.0.0` |
| **Etapa 4** | Persistência local com Room e DataStore + recuperação de partida | `1.1.0` |
| **Etapa 5** | Histórico, detalhes, estatísticas, recordes, temas claro/escuro e sons | `1.1.0` |
| **Etapa 6** | Conquistas, sequência de vitórias, novos baralhos e dificuldade personalizada | `1.2.0` |
| **Etapa 7** | Modo temporizado, novos desafios, animações e acessibilidade | `1.3.0` |
