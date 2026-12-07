# 01 — Visão do Produto

## 1. Identificação do Projeto

- **Nome oficial:** Jogo da Memória
- **Nome técnico provisório:** MemoryGame
- **Plataforma:** Android
- **Linguagem:** Kotlin
- **Interface:** Jetpack Compose (Material 3)
- **Público-alvo:** Uso pessoal
- **Distribuição:** APK privado
- **Funcionamento:** 100% offline

---

## 2. Propósito e Visão Geral

O **Jogo da Memória** é um aplicativo Android focado em oferecer uma experiência leve, divertida, visualmente clara e responsiva para partidas rápidas ou desafiadoras de memorização de pares.

Diferente de implementações mínimas, o projeto foi estruturado para evoluir em entregas incrementais bem definidas: começa com a mecânica completa, seleção de múltiplos temas de cartas e cronômetro resiliente em segundo plano, avançando posteriormente para persistência de histórico, estatísticas, personalização, sistema de conquistas e modos adicionais de jogo.

---

## 3. Objetivos do Produto

1. **Jogabilidade fluida e responsiva:** animações suaves de virada de cartas, retorno visual claro de acertos/erros e áreas de toque confortáveis em orientação vertical.
2. **Variedade temática extensível:** permitir ao jogador escolher conjuntos de cartas distintos (*Animais*, *Alimentos*, *Natureza*, *Objetos*) antes de cada partida, com arquitetura desacoplada para adição de novos temas.
3. **Integridade temporal:** garantir que o cronômetro continue contabilizando o tempo quando o app vai para segundo plano ou a tela é bloqueada, pausando apenas por ação explícita do jogador ou término/reinício da partida.
4. **Acompanhamento de evolução:** registrar partidas concluídas localmente para consulta de histórico, recordes e estatísticas sem depender de servidores externos.
5. **Desenvolvimento sustentável por etapas:** entregar uma versão `1.0.0` sólida e testada antes de introduzir camadas adicionais de persistência, progressão e novos modos.

---

## 4. Registro Oficial das Decisões do Projeto

| ID | Decisão Aprovada | Situação | Impacto Principal |
| :--- | :--- | :--- | :--- |
| **DP001** | Nome: Jogo da Memória | Aprovado | Identidade do app e textos visíveis ao usuário |
| **DP002** | Identidade colorida e moderna | Aprovado | Paleta Material 3 vibrante, cantos arredondados e ilustrações amigáveis |
| **DP003** | Vários temas de cartas selecionáveis | Aprovado | Fluxo de seleção de baralho antes do início da partida |
| **DP004** | Orientação vertical | Aprovado | Bloqueio/otimização de layout para modo retrato |
| **DP005** | Cronômetro contínuo em segundo plano | Aprovado | Cálculo por referências temporais monotônicas e reconciliação de ciclo de vida |
| **DP006** | Histórico completo de partidas | Aprovado | Armazenamento local das partidas concluídas com tema e métricas |
| **DP007** | Todas as funcionalidades propostas, por etapas | Aprovado | Planejamento incremental em versões `1.0.0` a `1.3.0` |
| **DP008** | Funcionamento offline | Mantido | Sem dependência de rede, API remota ou conta de usuário |
| **DP009** | Kotlin e Jetpack Compose | Mantido | Stack moderna declarativa com StateFlow e ViewModels |
| **DP010** | Room e DataStore | Mantido | Room para histórico estruturado; DataStore para preferências e estado auxiliar |

---

## 5. Escopo por Grande Bloco

### 5.1 Dentro do Escopo
- Jogo da memória clássico com múltiplos níveis de dificuldade e seleção de tema.
- Cronômetro preciso com continuidade em segundo plano e pausa manual distinta.
- Persistência offline de histórico, recordes, estatísticas e preferências (tema claro/escuro/automático e sons).
- Sistema futuro de conquistas, sequência de vitórias, dificuldade personalizada e modo temporizado.

### 5.2 Fora do Escopo
- Modo multiplayer online ou placares em nuvem.
- Autenticação de usuário, backend remoto ou anúncios/compras no aplicativo.
- Suporte obrigatório a modo paisagem (`DP004`).

---

## 6. Questões Resolvidas e Diretrizes Operacionais

| Questão | Diretriz Adotada |
| :--- | :--- |
| **Temas iniciais** | Animais, Alimentos, Natureza e Objetos |
| **Quantidade mínima por tema** | Pelo menos 20 ilustrações distintas por conjunto (ou capacidade suficiente para a maior dificuldade suportada) |
| **Pausa manual vs. segundo plano** | Minimizar/bloquear tela mantém o cronômetro ativo; botão de pausa suspende a contagem |
| **Encerramento inesperado / reboot** | Política de restauração da partida ativa quando possível, com reconciliação temporal |
| **Histórico e exclusão** | Salvar partidas concluídas e oferecer opção para limpar o histórico |
| **Recordes** | Calculados por dificuldade e também por combinação de tema + dificuldade |
| **Modo temporizado** | Implementado após a estabilização da versão principal (`1.3.0`) |

---