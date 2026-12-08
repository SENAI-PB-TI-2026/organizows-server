# SCRUM-117 — Transição do versionamento Flyway

## Convenção proposta

Após a aprovação docente e a validação da transição, usar `V1.<incremento>__<descricao_em_snake_case>.sql`, começando em `V1.0` e aumentando o incremento sem exigir zeros à esquerda. O SQL permanece idêntico e na mesma ordem.

| Publicada na v0.2.0 | Nome proposto |
| --- | --- |
| `V1__create_table_localizacao.sql` | `V1.0__create_table_localizacao.sql` |
| `V2__create_table_material.sql` | `V1.1__create_table_material.sql` |
| `V3__add_quantidade_material.sql` | `V1.2__add_quantidade_material.sql` |
| `V4__add_material_technical_attributes.sql` | `V1.3__add_material_technical_attributes.sql` |

Antes de reservar uma versão, conferir a `develop` atualizada e os PRs abertos que alteram `src/main/resources/db/migration`. Registrar a reserva no cartão e no PR e combinar a ordem de integração com os autores. A reserva proposta, condicionada à transição e à confirmação de disponibilidade, é `V1.4__create_table_movimentacao.sql` para Fábio na SCRUM-26 ([PR #11](https://github.com/SENAI-PB-TI-2026/organizows-server/pull/11)). As próximas versões seguem em `V1.5`, `V1.6` e assim por diante.

## Inventário e plano de transição

1. Para cada ambiente, registrar responsável, versão da aplicação, motor e versão do banco, se pode ser descartado e se há dados a preservar. Pedir ao responsável um extrato do histórico com `SELECT installed_rank, version, script, checksum, success FROM flyway_schema_history ORDER BY installed_rank;`. Na console H2, usar `"flyway_schema_history"` se o identificador minúsculo exigir aspas. Registrar apenas informações técnicas, fora do Git quando forem específicas do ambiente.
2. Se houver dados persistentes, propor a criação de um banco novo com a série V1.x. Importar apenas dados de negócio, com as localizações pais antes das filhas e os materiais depois das localizações. Preservar IDs, atualizar os geradores de IDs e conferir que um novo cadastro recebe um ID livre. Manter o histórico Flyway criado no destino. Na eventual troca, suspender escritas, fazer o backup final e validar a cópia antes de apontar a aplicação para ela. Em caso de falha antes de reabrir escritas, reconectar a versão anterior ao banco antigo. Se houver gravações após a troca, o retorno depende de um procedimento aprovado de reconciliação.
3. Se todos os bancos forem descartáveis, registrar a confirmação dos responsáveis e solicitar aprovação para recriá-los com a série nova.
4. Submeter inventário, evidências e plano ao professor. Aplicar a mudança de nomes às migrations publicadas e intervir em banco persistente apenas após autorização expressa. As versões propostas até V1.4 são anteriores a V2–V4 no histórico legado. Evitar `outOfOrder`, `repair`, `clean`, `baseline` e edição manual do histórico como atalhos.

## Ensaio manual em bancos descartáveis

- Usar Java 25 e o Maven Wrapper. Criar duas cópias temporárias separadas da base, uma legada e uma candidata. Na candidata, renomear os quatro arquivos conforme a tabela e conferir que o SHA-256 de cada par é idêntico. Esta simulação fica fora dos scripts publicados.
- Em H2, iniciar cada cópia com `./mvnw spring-boot:run -Dspring-boot.run.profiles=h2` (no PowerShell, `.\mvnw.cmd spring-boot:run '-Dspring-boot.run.profiles=h2'`). Usar a console em `/h2-console` com o JDBC indicado em `application-h2.properties`. Repetir em PostgreSQL 17 seguindo [o roteiro do Compose](scrum-91/README.md), com nome de projeto Compose, porta e volume exclusivos para o ensaio.
- Na base legada, cadastrar dados fictícios, incluindo uma localização mãe, uma filha e um material vinculado. Guardar esquema, histórico e amostras das relações. No PostgreSQL, gerar backup com `pg_dump -Fc -f legado.dump <banco_legado>` e restaurar com `pg_restore --exit-on-error --dbname=<banco_restaurado> legado.dump` em outro banco vazio. Em H2, exportar pela console com `SCRIPT TO 'legado.sql'` e restaurar em outro banco vazio com `RUNSCRIPT FROM 'legado.sql'`. Usar acesso local e manter os arquivos fora do Git. Confirmar que a restauração reproduz os dados e o histórico legado.
- Iniciar a candidata para aplicar a série proposta em um banco vazio. Transferir para ela os registros fictícios da cópia restaurada. Comparar tabelas, colunas, restrições, contagens, valores, IDs e vínculos. Conferir inicialização com Hibernate em modo `validate` e testar consulta e novo cadastro.
- Executar `flyway validate` com uma versão compatível com o projeto, apontando `FLYWAY_URL`, as credenciais de teste e `FLYWAY_LOCATIONS=filesystem:src/main/resources/db/migration` para cada par correto de cópia e banco. A console H2 em memória é acessível apenas no processo da aplicação. Para validar via CLI, repetir com H2 baseado em arquivo em diretório temporário e parar a aplicação antes de abrir o arquivo na CLI.
- Registrar o commit-base, versões, comandos, saídas, checksums, consultas comparativas e resultado da restauração. O check docente de migrations sinaliza renomeações e inserção de versões abaixo da maior versão da base. Encaminhar o resultado ao professor antes de adotar a transição. Ver [diagnóstico do check](../.github/MIGRATION-QUALITY.md) e [Flyway Validate](https://documentation.red-gate.com/flyway/reference/commands/validate).

## Evidências e pendências

A `origin/develop` no commit `585903a` contém os quatro arquivos legados da tabela. O [PR #11](https://github.com/SENAI-PB-TI-2026/organizows-server/pull/11) está aberto e o [PR #47](https://github.com/SENAI-PB-TI-2026/organizows-server/pull/47) propõe `V5__add_material_image_url.sql`. A consulta do GitHub atingiu o limite de requisições antes de concluir o inventário dos demais PRs. Se a migration do PR #47 entrar primeiro, atualizar a tabela de equivalência e rever a proposta de reserva para a SCRUM-26.

## Decisão docente e ensaio de 08/12/2026

A decisão de 03/12 registrada no SCRUM-117 autoriza a transição para o ambiente didático, que usa H2 em memória. Nesse ambiente, reiniciar com um banco vazio é suficiente. O inventário e o plano de transferência acima passam a valer somente se aparecer um ambiente persistente com dados a preservar. Qualquer intervenção nesse ambiente exige autorização específica.

Em uma cópia descartável da `develop` no commit `ba5ccae`, os quatro scripts foram renomeados conforme a tabela. O SHA-256 de cada par foi idêntico. Com Java 25.0.1 e o perfil `h2`, o Flyway validou e aplicou as versões 1.0, 1.1, 1.2 e 1.3 nessa ordem em um esquema vazio. O Hibernate validou o esquema, a aplicação iniciou e `GET /api/v1/localizacoes` retornou HTTP 200 com `data: []`. A aplicação foi encerrada após a consulta.

Para reproduzir, use uma cópia de `develop` e confira se ela contém exatamente as quatro versões legadas da tabela. Renomeie apenas os arquivos da cópia, compare os hashes de origem e destino com `Get-FileHash` e execute `.\mvnw.cmd spring-boot:run '-Dspring-boot.run.profiles=h2'`. Restrinja o endereço a `127.0.0.1` e use um banco novo em memória.

A reserva proposta para SCRUM-26 continua sendo `V1.4__create_table_movimentacao.sql`, condicionada à ordem de integração. Os scripts da branch publicada foram preservados. O ensaio cobriu H2, e o check docente de histórico deve ser conferido no PR de renumeração. A execução desse check e a validação complementar em PostgreSQL não foram realizadas neste ensaio.
