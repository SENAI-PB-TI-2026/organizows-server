# SCRUM-48 — Validação da busca de materiais

A busca é implementada pela SCRUM-23. Validei `GET /api/v1/materiais/busca?q=...` no commit `170d624` do PR #51, que ainda aguarda integração à `develop`. [Cartão Jira](https://team-senai.atlassian.net/browse/SCRUM-48) · [PR da busca](https://github.com/SENAI-PB-TI-2026/organizows-server/pull/51)

## Verificação manual

Executei a aplicação com Java 25 e H2 em memória na branch da SCRUM-23. Cadastrei uma localização fictícia e quatro materiais com nome `Resistor`, categoria `COMPONENTE_ELETRONICO`, grupo `Componentes` e subgrupo `Passivos`. Os quatro cadastros retornaram `201`.

| Código | Modelo | Especificações técnicas |
| --- | --- | --- |
| `RES-A` | `R2` | `10 Ω 0,25 W` |
| `RES-B` | `R3` | `10,0 Ω 1 W` |
| `RES-C` | `R8` | `110 Ω 10 W` |
| `RES-D` | `R9` | `10 kΩ 1 W` |

| Valor de `q` | Resultado observado |
| --- | --- |
| `resistor de 10 Ω` | `200` com `RES-A` e `RES-B`. Os resistores de `110 Ω` e `10 kΩ` ficaram fora. |
| `resistor 10.0 Ω` | `200` com `RES-A` e `RES-B`, inclusive o registro cadastrado como `10,0 Ω`. |
| `10 Ω 0.25 W` | `200` somente com `RES-A`. |
| `110 Ω 10 W` | `200` somente com `RES-C`. |
| `R3` | `200` somente com `RES-B`. |
| `capacitor inexistente` | `200` com lista vazia. |

Repetir os cenários na `develop` após a integração da SCRUM-23 para confirmar o funcionamento na branch de integração.
