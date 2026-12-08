# SCRUM-43 — Validação do vínculo entre grupo e subgrupo

`CategoriaMaterial` define os subgrupos de cada grupo. `MaterialService` valida a combinação no cadastro e na edição. `MaterialResponseDTO` retorna `grupo` e `subgrupo` em campos separados. [Cartão Jira](https://team-senai.atlassian.net/browse/SCRUM-43) · [Classificação no PR #16](https://github.com/SENAI-PB-TI-2026/organizows-server/pull/16) · [Listagem no PR #24](https://github.com/SENAI-PB-TI-2026/organizows-server/pull/24)

## Verificação manual

Executei a revisão `ba5ccae` com Java 25 e perfil `h2` em memória. O Flyway aplicou as migrações V1 a V4. Usei uma localização e materiais fictícios.

| Cenário | Como verifiquei | Resultado observado |
| --- | --- | --- |
| Listar o subgrupo dentro do grupo principal | Consultei `GET /api/v1/materiais/classificacoes`. | `200`. A categoria `COMPONENTE_ELETRONICO` informou o grupo `Componentes` e incluiu `Passivos` entre os subgrupos. |
| Cadastrar material com grupo e subgrupo válidos | Enviei `POST /api/v1/materiais` para `RES-43` com `COMPONENTE_ELETRONICO`, `Componentes`, `Passivos` e saldo `4`. | `201` no POST. O GET por ID retornou `200` com `grupo: Componentes` e `subgrupo: Passivos` em campos separados. |
| Rejeitar subgrupo de outro grupo | Repeti o cadastro com outro código e subgrupo `Armazenamento`, mantendo `Componentes`. | `400`. A listagem geral continuou com apenas o material válido. |
| Editar o subgrupo preservando o grupo | Editei o material por PUT com subgrupo `Semicondutores` e consultei o mesmo ID. | `200` nas duas requisições. O grupo continuou `Componentes` e o saldo permaneceu `4`. |
