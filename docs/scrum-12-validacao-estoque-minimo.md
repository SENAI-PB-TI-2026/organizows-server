# SCRUM-12 — Validação do estoque mínimo e do alerta de reposição

O backend da `develop` permite informar `quantidadeMinima` no cadastro e na edição de materiais. O detalhe retorna `alertaReposicao`, e a lista de reposição inclui os materiais cujo saldo está abaixo do mínimo. [Cartão Jira](https://team-senai.atlassian.net/browse/SCRUM-12) · [Implementação no PR #4](https://github.com/SENAI-PB-TI-2026/organizows-server/pull/4)

## Verificação manual

Executei a revisão `ba5ccae` com Java 25 e H2 em memória. Cadastrei a localização fictícia `LOCAL-12` e o material `MIN-12`, com saldo inicial `8` e mínimo `5`. Depois de cada alteração, consultei `GET /api/v1/materiais/{id}` e `GET /api/v1/materiais/alerta-reposicao`. As consultas retornaram `200`, e o indicador no detalhe coincidiu com a presença do material na lista.

| Cenário | Ação | Resultado observado |
| --- | --- | --- |
| Configurar o mínimo no cadastro | POST de material com saldo `8` e mínimo `5`. | `201`. O material ficou fora do alerta. |
| Alterar o mínimo | PUT com mínimo `9`, mantendo os dados do cadastro e omitindo o saldo. | `200`. O saldo ficou em `8`, e o material entrou no alerta. |
| Repor até o limite | Ajuste `+1`, chegando a saldo `9`. | `200`. O material saiu do alerta. |
| Baixar para abaixo do limite | Ajuste `-2`, chegando a saldo `7`. | `200`. O material voltou ao alerta. |
| Repor acima do limite | Ajuste `+3`, chegando a saldo `10`. | `200`. O material saiu do alerta. |
| Rejeitar mínimo inválido | PUT com mínimo `-1`. | `400`. A consulta confirmou saldo `10`, mínimo `9` e ausência de alerta. |

## Escopo verificado

Os cenários foram executados na API local com dados fictícios. A identificação do professor e a exibição em interface ficaram fora desta validação. O alerta foi verificado com o ajuste de saldo disponível na `develop`. A integração com o histórico transacional da SCRUM-13 e com a busca da SCRUM-23 ainda está pendente. [SCRUM-13](https://team-senai.atlassian.net/browse/SCRUM-13) · [PR da SCRUM-23](https://github.com/SENAI-PB-TI-2026/organizows-server/pull/51)
