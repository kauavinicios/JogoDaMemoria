# 12 — Protocolo de Desenvolvimento com IA

## 1. Objetivo

Este protocolo estabelece as regras operacionais obrigatórias para qualquer sessão de desenvolvimento assistida por IA no projeto **Jogo da Memória**, garantindo previsibilidade, controle de escopo, rastreabilidade e revisão humana em cada entrega.

---

## 2. Fluxo Obrigatório por Etapa

Cada funcionalidade ou conjunto coeso de tarefas deve seguir rigorosamente o ciclo abaixo:

1. **Divisão em Etapas:** Nenhuma alteração grande deve ser executada em bloco único sem antes apresentar o plano em etapas claras.
2. **Relatório Prévio (Pré-Execução):** Antes de criar, editar ou remover qualquer arquivo ou rodar comandos que modifiquem o projeto, a IA deve apresentar:
   - Objetivo da etapa;
   - Lista de arquivos que serão criados ou modificados;
   - Resumo técnico do que será implementado;
   - Eventuais decisões pendentes que dependam do desenvolvedor.
3. **Aprovação do Desenvolvedor:** A execução só começa após autorização explícita para a etapa proposta.
4. **Execução Controlada:** Implementar exclusivamente o escopo aprovado para a etapa, validando build/testes quando aplicável.
5. **Relatório de Modificação (Pós-Execução):** Ao concluir a etapa, apresentar:
   - Lista exata dos arquivos criados/alterados e o que foi feito em cada um;
   - Resultado de validações/testes executados;
   - **Sugestão de mensagem de commit Git** para o desenvolvedor versionar manualmente o repositório.

---

## 3. Regra de Versionamento Git

- A IA **não executa** `git commit` ou `git push` automaticamente.
- Ao final de cada etapa concluída, a IA fornece uma sugestão clara de mensagem de commit seguindo padrão objetivo (ex.: `docs: ...`, `feat: ...`, `refactor: ...`, `test: ...`).

---

## 4. Boas Práticas de Qualidade Contínua

- Manter a documentação em `docs/` alinhada sempre que uma decisão arquitetural ou regra de negócio mudar.
- Não introduzir dependências ou complexidade antecipada fora da versão planejada (`1.0.0` antes de `1.1.0`, etc.).
- Garantir que `GameEngine` e `GameTimer` permaneçam testáveis na JVM sem acoplamento direto com UI Compose.
- Atualizar [11-inventario-de-recursos.md](11-inventario-de-recursos.md) sempre que novos ícones, ilustrações ou áudios forem incorporados ao projeto.
