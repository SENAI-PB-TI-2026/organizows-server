# SCRUM-42 — Validação dos grupos principais de materiais

A classificação já está na `develop`. `CategoriaMaterial` define os grupos, `MaterialService` valida se o grupo pertence à categoria informada, e `GET /api/v1/materiais/classificacoes` lista as opções para o cadastro. [Cartão Jira](https://team-senai.atlassian.net/browse/SCRUM-42) · [Classificação no PR #16](https://github.com/SENAI-PB-TI-2026/organizows-server/pull/16) · [Listagem no PR #24](https://github.com/SENAI-PB-TI-2026/organizows-server/pull/24)

## Verificação manual

Executei a revisão `ba5ccae` com Java 25 e o perfil `h2`, em banco descartável em memória. O Flyway aplicou as migrações V1 a V4.

| Critério | Como verifiquei | Resultado observado |
| --- | --- | --- |
| Listar grupos para o cadastro | Consultei `GET /api/v1/materiais/classificacoes`. | `200` com sete grupos: Periféricos, Hardware, Cabos, Componentes, Equipamentos, Ferramentas e Consumíveis. |
| Associar um grupo válido | Cadastrei uma localização fictícia e enviei `POST /api/v1/materiais` com código `MAT-42`, categoria `HARDWARE`, grupo `Hardware`, status `DISPONIVEL`, saldo `3`, mínimo `1` e os demais campos obrigatórios. Consultei o ID retornado. | `201` no cadastro e `200` na consulta, com o grupo `Hardware` persistido. |
| Rejeitar grupo incompatível | Repeti o cadastro com outro código, mantendo `HARDWARE` e trocando o grupo para `Ferramentas`. Consultei a listagem geral e `GET /api/v1/materiais?grupo=Hardware`. | `400` no cadastro inválido. As duas listagens retornaram somente `MAT-42`. |

Os cenários cobrem o cadastro e a listagem exigidos pelo cartão com a implementação já integrada.
