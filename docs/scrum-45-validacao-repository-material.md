# SCRUM-45 — Validação do cadastro e da consulta de Material

[Cartão SCRUM-45](https://team-senai.atlassian.net/browse/SCRUM-45)

Validação manual realizada na revisão `585903a`, com Java 25 e H2 2.4.240 em memória. A entidade `Material` usa um ID `Long` gerado pelo banco e associa uma `Localizacao` obrigatória. O fluxo de cadastro usa `MaterialRepository.save`, e o de consulta por ID usa `MaterialRepository.findById`. [PR #4](https://github.com/SENAI-PB-TI-2026/organizows-server/pull/4)

## Como reproduzir

1. Inicie a aplicação com o perfil `h2` e cadastre uma localização em `POST /api/v1/localizacoes` com código `REV-LOCAL`, nome `Local de revisao` e tipo `SALA`.
2. Em `POST /api/v1/materiais`, cadastre um material com código `REV-MAT`, nome `Disco de teste`, descrição `Registro ficticio`, categoria `HARDWARE`, grupo `Hardware`, subgrupo `Armazenamento` e status `DISPONIVEL`. Informe o ID da localização em `localId`, `5` em `quantidadeDisponivel` e `2` em `quantidadeMinima`.
3. Use o ID devolvido pelo cadastro em `GET /api/v1/materiais/{id}`.
4. Repita o cadastro com o código `REV-NEG` e `quantidadeDisponivel: -1`. Consulte `GET /api/v1/materiais` para conferir se a tentativa inválida gerou registro.

## Resultados observados

| Critério | Resultado |
| --- | --- |
| O material salvo pode ser recuperado por ID | O cadastro retornou `201` com ID `1`. A consulta por esse ID retornou `200` com código `REV-MAT`, localização `1`, quantidade disponível `5` e mínima `2`. |
| A quantidade inicial negativa é rejeitada | O cadastro de `REV-NEG` retornou `400`. A listagem retornou apenas `REV-MAT`. Em uma verificação SQL separada, a restrição `chk_material_quantidade_disponivel` também rejeitou saldo negativo (`23513`). |

A verificação foi executada em H2 com dados fictícios, por meio da API e do SQL direto.
