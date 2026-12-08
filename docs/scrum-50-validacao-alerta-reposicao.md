# SCRUM-50 — Validação do alerta de reposição

`GET /api/v1/materiais/alerta-reposicao` já está disponível na `develop`. A consulta do `MaterialRepository` inclui materiais cuja quantidade disponível é menor que a quantidade mínima cadastrada. [Cartão Jira](https://team-senai.atlassian.net/browse/SCRUM-50) · [Implementação no PR #4](https://github.com/SENAI-PB-TI-2026/organizows-server/pull/4)

## Verificação manual

Executei a revisão `ba5ccae` com Java 25 e H2 em memória. Cadastrei uma localização fictícia e dois materiais da categoria `HARDWARE`, com grupo `Hardware`, subgrupo `Armazenamento`, status `DISPONIVEL` e mínimo `5`. `ALERTA-50` começou com saldo `8`, e `CONTROLE-50` permaneceu com saldo `10`.

Usei `POST /api/v1/materiais/{id}/ajuste-saldo` com `deltaQuantidade` no corpo. Após cada ajuste, consultei o alerta e conferi o saldo do material.

| Cenário | Ajuste e saldo | Resultado observado na lista |
| --- | --- | --- |
| Estoque inicial | Saldo `8`, mínimo `5`. | GET `200`, lista vazia. |
| Baixa para abaixo do mínimo | Delta `-4`, saldo `4`. | GET `200`, somente `ALERTA-50`. |
| Reposição até o mínimo | Delta `+1`, saldo `5`. | GET `200`, lista vazia. |
| Reposição acima do mínimo | Repeti a baixa de `8` para `4` e apliquei delta `+4`, voltando a `8`. | A lista voltou a incluir `ALERTA-50` na baixa e ficou vazia após a reposição. |

As alterações de saldo retornaram `200`. O material de controle permaneceu fora da lista durante toda a verificação.
