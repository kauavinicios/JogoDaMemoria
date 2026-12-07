# 02 — Especificação de Requisitos de Software (SRS)

## 1. Introdução

Este documento consolida os requisitos funcionais, requisitos não funcionais e critérios de aceitação do aplicativo **Jogo da Memória**, incorporando a baseline revisada após a aprovação das decisões `DP001`–`DP010`.

---

## 2. Requisitos Funcionais — Núcleo Base (`RF001`–`RF024`)

Os requisitos fundamentais da primeira concepção permanecem válidos como base da mecânica e experiência do jogo:

| Código | Requisito | Versão Alvo | Prioridade |
| :--- | :--- | :--- | :--- |
| **RF001** | Exibir menu principal com acesso a nova partida, histórico, estatísticas e configurações | `1.0.0` / `1.1.0` | Alta |
| **RF002** | Permitir selecionar o nível de dificuldade antes de iniciar a partida | `1.0.0` | Alta |
| **RF003** | Gerar tabuleiro embaralhado com pares completos conforme a dificuldade selecionada | `1.0.0` | Alta |
| **RF004** | Permitir virar cartas por toque para revelar seu conteúdo | `1.0.0` | Alta |
| **RF005** | Impedir interação com cartas já combinadas ou durante a resolução de um par | `1.0.0` | Alta |
| **RF006** | Comparar duas cartas viradas: manter abertas em caso de acerto ou desvirar após breve intervalo em caso de erro | `1.0.0` | Alta |
| **RF007** | Contabilizar a quantidade de movimentos realizados na partida | `1.0.0` | Alta |
| **RF008** | Contabilizar pares encontrados e pares totais da partida | `1.0.0` | Alta |
| **RF009** | Calcular a precisão da partida com base nos pares e movimentos | `1.0.0` | Média |
| **RF010** | Controlar cronômetro da partida com contagem contínua em segundo plano (ver Seção 4) | `1.0.0` | Alta |
| **RF011** | Detectar automaticamente a conclusão da partida quando todos os pares forem encontrados | `1.0.0` | Alta |
| **RF012** | Exibir tela de resultado final com tempo, movimentos, precisão, tema e dificuldade | `1.0.0` | Alta |
| **RF013** | Permitir reiniciar a partida atual mantendo tema e dificuldade (ou iniciar nova rodada) | `1.0.0` | Alta |
| **RF014** | Permitir abandonar a partida em andamento com confirmação para evitar perda acidental | `1.0.0` | Média |
| **RF015** | Garantir funcionamento integral sem conexão com a internet (`DP008`) | `1.0.0` | Alta |
| **RF016** | Persistir resultados de partidas concluídas em banco local | `1.1.0` | Alta |
| **RF017** | Permitir limpar/excluir o histórico de partidas mediante confirmação | `1.1.0` | Média |
| **RF018** | Exibir feedback visual diferenciado para cartas fechadas, abertas e combinadas | `1.0.0` | Alta |

> *Nota:* Os códigos `RF019`–`RF024` ficam reservados para refinamentos internos da mecânica clássica e HUD na baseline anterior, enquanto os requisitos novos e modificados da revisão atual seguem explicitamente catalogados de `RF025` a `RF044`.

---

## 3. Requisitos Funcionais Adicionados na Revisão (`RF025`–`RF044`)

| Código | Requisito | Prioridade | Versão Alvo |
| :--- | :--- | :--- | :--- |
| **RF025** | Permitir selecionar um tema de cartas antes da partida | Alta | `1.0.0` |
| **RF026** | Disponibilizar múltiplos conjuntos de cartas (*Animais*, *Alimentos*, *Natureza*, *Objetos*) | Alta | `1.0.0` |
| **RF027** | Carregar cartas a partir de recursos locais | Alta | `1.0.0` |
| **RF028** | Exibir identificação do tema selecionado | Média | `1.0.0` |
| **RF029** | Registrar o tema utilizado no histórico | Alta | `1.1.0` |
| **RF030** | Exibir histórico completo de partidas concluídas | Alta | `1.1.0` |
| **RF031** | Permitir consultar detalhes de uma partida anterior | Média | `1.1.0` |
| **RF032** | Permitir filtrar histórico por dificuldade | Média | `1.1.0` |
| **RF033** | Permitir filtrar histórico por tema | Média | `1.1.0` |
| **RF034** | Exibir estatísticas gerais | Média | `1.1.0` |
| **RF035** | Registrar recordes por dificuldade | Média | `1.1.0` |
| **RF036** | Registrar recordes por tema e dificuldade | Média | `1.1.0` |
| **RF037** | Implementar sistema de conquistas | Futura | `1.2.0` |
| **RF038** | Registrar sequência de vitórias | Futura | `1.2.0` |
| **RF039** | Disponibilizar modo com limite de tempo | Futura | `1.3.0` |
| **RF040** | Permitir personalizar a dificuldade | Futura | `1.2.0` |
| **RF041** | Permitir configurar efeitos sonoros | Média | `1.1.0` |
| **RF042** | Permitir selecionar tema claro, escuro ou automático | Média | `1.1.0` |
| **RF043** | Permitir pausar manualmente uma partida | Média | `1.0.0` |
| **RF044** | Permitir consultar estatísticas de desempenho ao longo do tempo | Futura | `1.2.0` |

---

## 4. Requisito Modificado: Comportamento Temporal (`RF010 / RNF008`)

### 4.1 Regras de Contagem
O cronômetro **deverá continuar contando** quando:
- O jogador minimizar o aplicativo.
- O jogador alternar para outro aplicativo.
- A tela do dispositivo for bloqueada.
- O jogador retornar ao jogo após algum tempo (inclusive horas depois).

O cronômetro **deverá parar** quando:
- A partida for concluída.
- O jogador abandonar a partida.
- O jogador reiniciar a partida.
- O jogador acionar explicitamente a **pausa manual** (`RF043`), retomando apenas ao continuar a partida.

### 4.2 Diretriz Técnica Obrigatória
- Não utilizar contador incremental simples (`segundos++` a cada `delay(1000)`).
- Calcular o tempo decorrido por diferença entre instantes temporais:
  - `SystemClock.elapsedRealtime()` durante a execução em memória (relógio monotônico imune a alterações de horário).
  - Instante de referência persistido em armazenamento local (junto ao tempo acumulado antes de pausas/reconciliações e identificador de boot/epoch quando aplicável) para recuperação após encerramento de processo ou reinicialização do dispositivo.
  - Reconciliação imediata ao retornar ao primeiro plano (`ON_START` / `ON_RESUME`).
  - Tratamento defensivo contra alteração manual do relógio do sistema e reinicialização do Android.

---

## 5. Requisitos Não Funcionais (`RNF`)

| Código | Categoria | Descrição |
| :--- | :--- | :--- |
| **RNF001** | Desempenho | Transições de tela e animação de virar cartas fluidas (alvo de 60 fps em dispositivos intermediários). |
| **RNF002** | Usabilidade | Interface vertical adaptável a diferentes tamanhos de tela (`DP004`), com áreas de toque mínimas confortáveis (`>= 48.dp`). |
| **RNF003** | Confiabilidade | Persistência atômica de histórico no Room sem perda de dados em atualizações futuras de versão do app. |
| **RNF004** | Offline | Zero chamadas de rede obrigatórias; todos os baralhos e recursos residem localmente no APK. |
| **RNF005** | Manutenibilidade | Separação clara entre Presentation, Domain e Data, permitindo adicionar novos baralhos sem alterar `GameEngine`. |
| **RNF006** | Compatibilidade | Suporte a Android 8.0+ (`minSdk 26`) até Android `targetSdk 37`. |
| **RNF007** | Acessibilidade | Textos legíveis, contraste adequado nos modos claro e escuro e descrições de conteúdo (`contentDescription`) nas cartas e controles. |
| **RNF008** | Precisão Temporal | Cronômetro baseado em diferenças monotônicas com persistência de referência e distinção entre tempo decorrido e tempo efetivo em pausa manual. |

---

## 6. Critérios de Aceitação Principais (Baseline v1.0 e v1.1)

1. **Seleção de Tema e Dificuldade (`RF025`–`RF028`):** Antes de iniciar, o jogador escolhe dificuldade e um dos 4 temas; o tabuleiro carrega exclusivamente cartas daquele tema sem duplicidade de conteúdo entre pares diferentes.
2. **Mecânica e Precisão (`RF003`–`RF009`, `RF011`):** Só é possível virar até 2 cartas por jogada; pares corretos permanecem revelados; erros retornam ao estado fechado; precisão e movimentos atualizam corretamente até a tela de resultado.
3. **Cronômetro em Segundo Plano (`RF010/RNF008`, `RF043`):** Ao minimizar ou bloquear a tela por `N` segundos, o valor exibido ao retornar reflete aproximadamente `t_anterior + N`; ao pausar manualmente por `M` segundos, o tempo exibido permanece congelado até o jogador retomar.
4. **Histórico e Estatísticas (`RF029`–`RF036`):** Toda partida concluída é salva uma única vez com tema, dificuldade, movimentos, tempo e precisão; filtros e estatísticas refletem imediatamente os registros salvos.
