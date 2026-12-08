# SCRUM-46 — Validação do cadastro e da atualização de materiais

A `develop` já oferece `POST /api/v1/materiais`, `PUT /api/v1/materiais/{id}` e `GET /api/v1/materiais/{id}`. O controller valida os DTOs de entrada, e o service persiste os dados e o vínculo com a localização. [Cartão Jira](https://team-senai.atlassian.net/browse/SCRUM-46) · [Implementação no PR #4](https://github.com/SENAI-PB-TI-2026/organizows-server/pull/4)

## Verificação manual

Executei a revisão `ba5ccae` com Java 25 e H2 em memória. Criei uma localização fictícia com código `LOCAL-46` e usei seu ID no cadastro do material.

| Critério | Como verifiquei | Resultado observado |
| --- | --- | --- |
| Salvar e recuperar um material válido | Fiz POST de `MAT-46` com nome `Disco de teste`, descrição `Registro ficticio`, características `Capacidade 512 GB`, categoria `HARDWARE`, grupo `Hardware`, subgrupo `Armazenamento`, status `DISPONIVEL`, saldo `5` e mínimo `1`. Consultei o ID retornado. | `201` no cadastro e `200` na consulta. Código, nome, características, localização e saldo foram preservados. |
| Atualizar um material existente | Fiz PUT para o mesmo ID com nome `Disco atualizado` e características `Capacidade 1 TB`, mantendo os demais campos do cadastro e omitindo o saldo. Consultei o material novamente. | `200` na edição e na consulta. Nome e características foram atualizados. Código, localização e saldo `5` permaneceram iguais. |
| Rejeitar campos obrigatórios vazios | Repeti POST e PUT deixando um campo inválido por vez. Enviei espaços em `codigo`, `nome`, `descricao` e `grupo`, e `null` em `localId`. | Os dez pedidos retornaram `400`. A listagem continuou com um único material e a consulta confirmou os dados da última edição válida. |
