# Jogo da Memória (MemoryGame)

Aplicativo Android nativo de Jogo da Memória desenvolvido em **Kotlin** e **Jetpack Compose**, com funcionamento totalmente offline, múltiplos temas de cartas selecionáveis, cronômetro contínuo em segundo plano, histórico completo de partidas e estatísticas de desempenho.

---

## Informações do Projeto

| Item | Definição |
| :--- | :--- |
| **Nome do aplicativo** | Jogo da Memória |
| **Nome técnico provisório** | MemoryGame |
| **Plataforma** | Android (`minSdk 26`, `compileSdk 37`, `targetSdk 37`) |
| **Linguagem / UI** | Kotlin (`2.2.10`) + Jetpack Compose (BOM `2026.02.01`, Material 3) |
| **Persistência** | Room (histórico) + DataStore (preferências e estado temporal) |
| **Orientação** | Vertical (Portrait) |
| **Modo de operação** | 100% offline, distribuição em APK privado |
| **Versão da especificação** | `1.0` (Baseline aprovada) |

> **Nota de alinhamento:** O projeto inicial no Android Studio foi criado com o pacote `com.kaua.jogodamemoria`. A definição final entre manter `com.kaua.jogodamemoria` ou migrar para `com.kaua.memorygame` será aplicada na **Etapa 1** da implementação.

---

## Principais Funcionalidades Planejadas

- **Múltiplos temas de cartas:** conjuntos locais independentes (*Animais*, *Alimentos*, *Natureza* e *Objetos* na base inicial).
- **Dificuldades variadas:** progressão de pares e opção futura de dificuldade personalizada.
- **Cronômetro contínuo em segundo plano:** cálculo baseado em `SystemClock.elapsedRealtime()` e instante de referência persistido, diferenciando minimização/bloqueio de tela (continua contando) de pausa manual (suspende a contagem).
- **Histórico completo e detalhes:** registro de partidas concluídas com filtros por tema e dificuldade.
- **Estatísticas e recordes:** cálculo dinâmico de médias, melhores marcas, precisão e sequências de vitórias.
- **Personalização e progressão:** temas claro/escuro/automático, efeitos sonoros, conquistas e modo temporizado em entregas incrementais.

---

## Roadmap de Versões do Aplicativo

- **1.0.0 — Jogo funcional:** Estrutura base, navegação, menu principal, dificuldades, seleção de temas, mecânica de cartas, cronômetro contínuo em segundo plano, movimentos, precisão, resultado final e reiniciar/abandonar partida.
- **1.1.0 — Dados e personalização:** Room, DataStore, histórico completo, detalhes de partidas, recordes, estatísticas gerais, temas claro/escuro e efeitos sonoros.
- **1.2.0 — Progressão:** Conquistas, sequência de vitórias, estatísticas avançadas, novos baralhos e dificuldade personalizada.
- **1.3.0 — Novos modos:** Modo com limite de tempo, novos desafios, refinamento de animações e acessibilidade.

---

## Índice da Documentação

| Documento | Descrição |
| :--- | :--- |
| [01-visao-do-produto.md](docs/01-visao-do-produto.md) | Identidade do produto, escopo, público e registro oficial de decisões (`DP001`–`DP010`) |
| [02-especificacao-de-requisitos.md](docs/02-especificacao-de-requisitos.md) | Requisitos funcionais (`RF001`–`RF044`), não funcionais e critérios de aceitação |
| [03-arquitetura-de-software.md](docs/03-arquitetura-de-software.md) | Arquitetura em camadas, componentes técnicos, estrutura de pacotes e diagramas |
| [04-modelagem-de-dados.md](docs/04-modelagem-de-dados.md) | Entidades conceituais/persistidas, modelo ER e políticas de armazenamento |
| [05-casos-de-uso.md](docs/05-casos-de-uso.md) | Casos de uso do sistema, fluxos principais/alternativos e fluxo de navegação |
| [06-regras-de-negocio.md](docs/06-regras-de-negocio.md) | Regras de negócio (`RN001`–`RN024`), cálculo de precisão e comportamento temporal |
| [07-plano-de-testes.md](docs/07-plano-de-testes.md) | Estratégia de testes, casos de teste (`CT001`–`CT040`), cenários de borda e matriz de rastreabilidade |
| [08-plano-de-desenvolvimento.md](docs/08-plano-de-desenvolvimento.md) | Etapas de implementação, entregas `1.0.0`–`1.3.0`, cronograma e controle de versão |
| [09-decisoes-arquiteturais.md](docs/09-decisoes-arquiteturais.md) | Registro de Decisões Arquiteturais (ADRs) do projeto |
| [10-identidade-visual.md](docs/10-identidade-visual.md) | Direção visual, paleta de cores, tipografia, animações e acessibilidade |
| [11-inventario-de-recursos.md](docs/11-inventario-de-recursos.md) | Inventário de baralhos, ilustrações locais, fontes e licenças |
| [12-protocolo-de-desenvolvimento-com-ia.md](docs/12-protocolo-de-desenvolvimento-com-ia.md) | Fluxo de trabalho por etapas, relatórios pré/pós-etapa e convenção de commits |
