# 11 — Inventário de Recursos e Licenciamento

## 1. Diretriz de Licenciamento

- Utilizar apenas ilustrações próprias, vetores criados para o projeto ou ativos provenientes de fontes com licença compatível com uso e distribuição em APK privado (ex.: Apache 2.0, MIT, CC0).
- **Proibido** utilizar personagens, logotipos ou marcas protegidas por direitos autorais sem autorização.
- Todo recurso adicionado ao projeto deve ser registrado nas tabelas abaixo com sua origem e licença.

---

## 2. Catálogo de Conjuntos de Cartas (Baralhos)

| `deckId` | Nome | Descrição | Quantidade Atual | Status |
| :--- | :--- | :--- | :--- | :--- |
| `animals` | Animais | Gatos, cachorros, aves e outros animais | 20 cartas distintas | Expandido (Etapa 6) |
| `food` | Alimentos | Frutas, doces e alimentos | 20 cartas distintas | Expandido (Etapa 6) |
| `nature` | Natureza | Flores, árvores, clima e elementos naturais | 20 cartas distintas | Expandido (Etapa 6) |
| `objects` | Objetos | Objetos cotidianos e elementos variados | 20 cartas distintas | Expandido (Etapa 6) |

> *Nota:* Os 4 baralhos atendem integralmente todas as dificuldades pré-definidas (`EASY` = 6 pares, `MEDIUM` = 8 pares, `HARD` = 12 pares) e a dificuldade personalizada (`CUSTOM`, até 20 pares / 40 cartas).

---

## 3. Registro de Recursos Visuais e Sonoros

| Recurso | Tipo | Baralho / Módulo | Origem | Licença | Etapa |
| :--- | :--- | :--- | :--- | :--- | :--- |
| `ic_launcher_*` | Ícone do app | App (template inicial) | Android Studio Template | Apache 2.0 | Inicial |
| `card_animals_dog` ... `card_animals_frog` (12 vetores) | Vector Drawable (`res/drawable`) | `animals` | Vetorização própria baseada nas ilustrações aprovadas pelo autor | Uso próprio / Projeto | Etapa 2 |
| `card_food_apple` ... `card_food_cheese` (12 vetores) | Vector Drawable (`res/drawable`) | `food` | Vetorização própria baseada nas ilustrações aprovadas pelo autor | Uso próprio / Projeto | Etapa 2 |
| `card_nature_flower` ... `card_nature_mountain` (12 vetores) | Vector Drawable (`res/drawable`) | `nature` | Vetorização própria baseada nas ilustrações aprovadas pelo autor | Uso próprio / Projeto | Etapa 2 |
| `card_objects_soccer_ball` ... `card_objects_bulb` (12 vetores) | Vector Drawable (`res/drawable`) | `objects` | Vetorização própria baseada nas ilustrações aprovadas pelo autor | Uso próprio / Projeto | Etapa 2 |
| `SoundEffectsPlayer` (virar, acerto, erro, vitória) | Síntese PCM (`AudioTrack`) | `core/util` | Síntese matemática própria em tempo real (sem arquivos externos) | Uso próprio / Projeto | Etapa 5 |
| `card_animals_penguin` ... `card_animals_chick` (8 vetores) | Vector Drawable (`res/drawable`) | `animals` | Vetorização própria criada para o projeto | Uso próprio / Projeto | Etapa 6 |
| `card_food_grapes` ... `card_food_croissant` (8 vetores) | Vector Drawable (`res/drawable`) | `food` | Vetorização própria criada para o projeto | Uso próprio / Projeto | Etapa 6 |
| `card_nature_volcano` ... `card_nature_acorn` (8 vetores) | Vector Drawable (`res/drawable`) | `nature` | Vetorização própria criada para o projeto | Uso próprio / Projeto | Etapa 6 |
| `card_objects_rocket` ... `card_objects_crown` (8 vetores) | Vector Drawable (`res/drawable`) | `objects` | Vetorização própria criada para o projeto | Uso próprio / Projeto | Etapa 6 |
