# Geladeira Chef

App Android que sugere receitas a partir da foto da geladeira.

## Objetivo
Ajudar quem não sabe o que cozinhar a descobrir receitas usando só o que já tem em casa.

## Requisitos
1. O usuário tira uma foto da geladeira aberta ou escolhe uma da galeria.
2. O app mostra a lista de ingredientes que a IA reconheceu na foto.
3. O usuário pode editar a lista, apagando o que a IA errou e adicionando o que faltou.
4. O app sugere 3 receitas com os ingredientes da lista.
5. Cada receita mostra tempo de preparo, dificuldade, ingredientes que faltam e passo a passo.

## Fora do escopo por enquanto
Login, histórico, favoritos e servidor próprio.

## Como foi feito
O projeto foi desenvolvido com IA, seguindo o que vimos nas aulas:
- **SDD (spec-driven development):** primeiro escrevemos os requisitos e as regras, depois pedimos o código. Cada fase tem a sua spec em `specs/`, com plano, requisitos e validação. Quando algo dava errado, a spec era corrigida, não só o código.
- **Skill:** o arquivo `.claude/skills/android-architecture/SKILL.md` guarda as regras do projeto (Kotlin, MVVM, Hilt, StateFlow), que a IA lê a cada tarefa.
- **MCP:** o MCP do Stitch ligou o Claude Code ao design das telas, criado no Stitch.
- **Harness:** o Claude Code mexeu nos arquivos, rodou build, lint e testes e fez os commits, com aprovação manual de cada comando.
- **IA no produto:** o Gemini lê a foto da geladeira, lista os ingredientes e sugere as 3 receitas.

## Onde estão as specs e a skill
- `specs/missao.md`, `specs/tecnologia.md` e `specs/roteiro.md`: a base do projeto (missão, tecnologia e roteiro das fases).
- `specs/AAAA-MM-DD-nome/`: uma pasta por fase, cada uma com `plano.md`, `requisitos.md` e `validacao.md` (por exemplo, `specs/2026-12-07-fundacao/`).
- `.claude/skills/android-architecture/SKILL.md`: a skill de arquitetura Android.

## Como rodar
1. Abra o projeto no Android Studio.
2. Na raiz do projeto, crie o arquivo `local.properties` (ele não vai para o GitHub) e coloque sua chave do Gemini:
   ```
   GEMINI_API_KEY=sua_chave_aqui
   ```
3. Rode o app no emulador ou em um celular Android.

A chave nunca deve ser enviada ao GitHub.

## Observação
As fotos dos pratos são representadas por ícones. A geração de imagens pelo Gemini está pronta no código, mas depende do plano pago da API.
