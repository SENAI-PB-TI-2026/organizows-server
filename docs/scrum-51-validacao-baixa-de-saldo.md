# SCRUM-51 — Validação da baixa de saldo

O ajuste de saldo já está na `develop`. `MaterialService.ajustarSaldo` executa em transação, lê o material com bloqueio de escrita e valida o novo saldo antes de salvar. [Cartão Jira](https://team-senai.atlassian.net/browse/SCRUM-51) · [Implementação no PR #4](https://github.com/SENAI-PB-TI-2026/organizows-server/pull/4)

## Verificação manual

Executei a revisão `ba5ccae` com Java 25 e H2 em memória. Cadastrei uma localização e o material fictício `SALDO-51`, na categoria `HARDWARE`, grupo `Hardware`, subgrupo `Armazenamento`, status `DISPONIVEL`, saldo inicial `100` e estoque mínimo `5`.

| Cenário | Requisição | Resultado observado |
| --- | --- | --- |
| Conferir saldo inicial | `GET /api/v1/materiais/{id}` | `200`, saldo `100`. |
| Baixar 10 unidades | `POST /api/v1/materiais/{id}/ajuste-saldo` com `{"deltaQuantidade": -10}` | `200`. A consulta seguinte confirmou saldo `90`. |
| Tentar baixar mais do que o saldo | Mesmo POST com `{"deltaQuantidade": -91}` | `400`, com a mensagem padrão de argumento inválido. A consulta seguinte confirmou que o saldo continuava `90`. |
| Baixar exatamente o saldo disponível | Mesmo POST com `{"deltaQuantidade": -90}` | `200`. A consulta seguinte confirmou saldo `0`. |
