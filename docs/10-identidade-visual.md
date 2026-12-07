# 10 — Identidade Visual e Diretrizes de UX

## 1. Direção Visual (`DP002`)

A identidade visual do **Jogo da Memória** busca transmitir **diversão, simplicidade e clareza**, combinando cores vivas e harmoniosas com legibilidade imediata em partidas rápidas.

### Diretrizes Aprovadas
- Cores vivas e harmoniosas, com contraste confortável nos modos **claro** e **escuro**.
- Cartas com cantos arredondados (`RoundedCornerShape`) e elevação sutil para sensação tátil.
- Ícones e ilustrações amigáveis, fáceis de distinguir rapidamente em grades densas.
- Animações suaves ao revelar e combinar cartas (ex.: rotação em eixo Y + destaque de par encontrado).
- Botões e cartas com áreas de toque confortáveis (`>= 48.dp`).
- Tipografia limpa e hierárquica para tempo, movimentos e precisão no HUD.
- Interface vertical adaptável a diferentes tamanhos e proporções de tela (`DP004`).

---

## 2. Proposta Inicial de Paleta (Baseline para Etapa 1)

| Papel Cromático | Modo Claro (Sugestão) | Modo Escuro (Sugestão) | Uso Principal |
| :--- | :--- | :--- | :--- |
| **Primary** | Azul Índigo Vibrante (`#3D5AFE`) | Azul Lavanda Claro (`#8C9EFF`) | Botões principais, verso da carta, destaques |
| **Secondary** | Turquesa Alegre (`#00BFA5`) | Turquesa Suave (`#64FFDA`) | Pares combinados, indicadores positivos |
| **Tertiary** | Âmbar / Coral (`#FF7043`) | Coral Suave (`#FFAB91`) | Badges, recordes, alertas suaves |
| **Background** | Off-white frio (`#F6F8FC`) | Azul Marinho Profundo (`#0F172A`) | Fundo das telas |
| **Surface** | Branco Puro (`#FFFFFF`) | Ardósia Escura (`#1E293B`) | Cartões de menu, face das cartas, diálogos |
| **Error** | Vermelho Coral (`#E53935`) | Vermelho Claro (`#EF9A9A`) | Feedback breve de erro ou confirmação de abandono |

> *Nota:* Os códigos exatos serão consolidados em `core/theme/Color.kt` e `Theme.kt` durante a **Etapa 1**, garantindo contraste WCAG adequado entre texto, fundo e ilustrações.

---

## 3. Comportamento de Cartas e Tabuleiro

1. **Estado Fechado (Verso):** Cor/gradiente da marca com ícone ou padrão discreto centralizado.
2. **Estado Aberto (Frente):** Superfície clara/contrastante exibindo a ilustração do tema escolhido com borda nítida.
3. **Estado Combinado (Par Encontrado):** Destaque sutil em cor secundária/borda de confirmação e leve redução de ênfase para o jogador focar nas cartas restantes.
4. **Responsividade da Grade:** O tabuleiro ajusta dinamicamente o número de colunas e o tamanho das cartas conforme a dificuldade e a altura útil da tela (evitando cortes ou rolagem desconfortável sempre que possível).

---

## 4. Acessibilidade

- Todas as cartas devem expor `contentDescription` contextual (ex.: *"Carta fechada, posição 4"* quando oculta; *"Carta Cachorro, aberta"* ou *"Par encontrado: Cachorro"* quando revelada).
- Nenhuma informação crítica deve depender exclusivamente de cor (combinar cor com borda/ícone/estado textual).
- Respeitar preferências de tema claro, escuro e automático do sistema (`RF042`).
