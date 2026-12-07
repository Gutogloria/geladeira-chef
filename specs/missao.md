# Missão — Geladeira Chef

## Propósito
Ajudar quem não sabe o que cozinhar a descobrir receitas usando só o que já tem em casa, a partir de uma foto da geladeira.

## Problema
A pessoa abre a geladeira, vê vários ingredientes soltos e não sabe o que fazer com eles. O resultado costuma ser pedir comida, repetir sempre o mesmo prato ou deixar alimentos estragarem. Procurar receitas na internet exige saber de antemão o que se quer cozinhar e digitar ingrediente por ingrediente.

O Geladeira Chef inverte esse caminho: a pessoa mostra o que tem e o app diz o que dá para fazer.

## Público
Qualquer pessoa que cozinha em casa, sem exigência de experiência na cozinha. O app é apenas em **português do Brasil**.

## Escopo do MVP
1. O usuário tira uma foto da geladeira aberta ou escolhe uma da galeria.
2. O app mostra a lista de ingredientes que a IA reconheceu na foto.
3. O usuário pode editar a lista, apagando o que a IA errou e adicionando o que faltou.
4. O app sugere 3 receitas com os ingredientes da lista.
5. Cada receita mostra tempo de preparo, dificuldade, ingredientes que faltam e passo a passo.

O fluxo do MVP termina no detalhe da receita. Nada é salvo entre usos do app.

## Fora do escopo
- Login e contas de usuário.
- Histórico de fotos, listas ou receitas.
- Favoritos.
- Servidor próprio (o app fala direto com a API do Gemini).
- Outros idiomas além do pt-BR.

## Critério de sucesso do MVP
Uma pessoa, sem ajuda, consegue sair de uma foto da geladeira até o passo a passo de uma receita que dá para fazer com o que tem, corrigindo a lista de ingredientes no caminho.
