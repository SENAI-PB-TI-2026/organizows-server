# SCRUM-112 — Tipos e limites do catálogo de materiais

Revisão da `develop` em `ba5ccae`, comparando as migrações V2–V4 com `Material`, `MaterialCadastroBaseDTO` e `MaterialResponseDTO`. [Cartão Jira](https://team-senai.atlassian.net/browse/SCRUM-112) · [Execução Migration Quality indicada no cartão](https://github.com/SENAI-PB-TI-2026/organizows-server/actions/runs/45920831637)

| Campo | Tipo SQL | Tipo e limite no Java | Recomendação |
| --- | --- | --- | --- |
| `codigo` | V2 `VARCHAR(50) NOT NULL`, único | `String`, `@NotBlank`, `@Size(max = 50)` | Manter o limite e a unicidade. |
| `nome` | V2 `VARCHAR(150) NOT NULL` | `String`, `@NotBlank`, `@Size(max = 150)` | Manter. |
| `descricao` | V2 `VARCHAR(150) NOT NULL` | `String`, `@NotBlank`, `@Size(max = 150)` | Manter. |
| `caracteristicas` | V2 `VARCHAR(500)`, opcional | `String`, `@Size(max = 500)` | Manter. |
| `grupo` | V2 `VARCHAR(80) NOT NULL` | `String`, `@NotBlank`, `@Size(max = 80)` e grupo da categoria | Manter tanto o limite de armazenamento quanto a validação da classificação. |
| `subgrupo` | V2 `VARCHAR(80)`, opcional | `String`, `@Size(max = 80)` e subgrupo válido quando preenchido | Manter. |
| `categoria` | V2 `VARCHAR(50) NOT NULL`, `CHECK` na V4 | `CategoriaMaterial`, `@NotNull`, persistido pelo nome | Manter. Os nomes atuais coincidem com o `CHECK` e cabem no limite. |
| `status` | V2 `VARCHAR(30) NOT NULL`, `CHECK` na V4 | `StatusMaterial`, `@NotNull`, persistido pelo nome | Manter. Os nomes atuais coincidem com o `CHECK` e cabem no limite. |
| `modelo` | V4 `VARCHAR(100)`, opcional | `String`, `@Size(max = 100)` | Manter. |
| `especificacoes_tecnicas` | V4 `VARCHAR(500)`, opcional | `String`, `@Size(max = 500)` | Manter. |
| `criado_em` | V2 `TIMESTAMP NOT NULL` | `LocalDateTime`, preenchido no `@PrePersist` e retornado no DTO | Manter o horário local gravado no cadastro. |
| `atualizado_em` | V2 `TIMESTAMP NOT NULL` | `LocalDateTime`, preenchido no `@PrePersist` e atualizado no `@PreUpdate` | Manter o horário local da última atualização. |

## Decisão sobre os alertas

- Os limites `VARCHAR(n)` reproduzem os limites do contrato de entrada. PostgreSQL oferece `VARCHAR(n)` com limite de caracteres. Alterar para `TEXT` retiraria essa proteção do esquema se o limite não fosse recriado. [Tipos de caracteres no PostgreSQL](https://www.postgresql.org/docs/current/datatype-character.html)
- O contrato atual trabalha com data e hora local gerada pela JVM, sem deslocamento UTC. No PostgreSQL, `TIMESTAMP` equivale a `TIMESTAMP WITHOUT TIME ZONE`. Uma futura exigência de representar instantes globais precisaria definir como interpretar os registros existentes e como expor o valor na API. [Tipos de data e hora no PostgreSQL](https://www.postgresql.org/docs/current/datatype-datetime.html)
- O alerta de trecho não interpretado pelo SQLFluff fica registrado como limitação da análise estática. A versão atual do SQL foi aplicada pelo Flyway em H2 e validada na inicialização do Hibernate. A comparação encontrou coerência entre os tipos, os DTOs e o comportamento observado, dispensando uma migração corretiva.

## Verificação manual observada

Iniciei a aplicação com Java 25 e H2 2.4.240 em memória, usando `./mvnw spring-boot:run -Dspring-boot.run.profiles=h2`. O Flyway criou seu histórico em um esquema vazio e aplicou as quatro migrações até a V4. O Hibernate validou o esquema e a aplicação iniciou. O Flyway também informou que a versão do H2 é mais nova que a última versão verificada por ele.

1. Cadastrei uma localização fictícia e um material `HARDWARE`, no grupo `Hardware` e subgrupo `Armazenamento`. O POST retornou `201`, e o GET por ID retornou `200` com os seis textos preservados em seus limites exatos de 50, 150, 150, 500, 100 e 500 caracteres, respectivamente para código, nome, descrição, características, modelo e especificações técnicas.
2. Repeti o cadastro com um campo por vez acima do limite, incluindo grupo e subgrupo com 81 caracteres. As oito requisições retornaram `400`. Grupo e subgrupo desconhecidos com 80 caracteres também retornaram `400`, conforme a regra de classificação.
3. No primeiro GET, `criadoEm` e `atualizadoEm` estavam preenchidos e iguais. Alterei a descrição por PUT (`200`). O GET seguinte preservou `criadoEm`, retornou a nova descrição e mostrou `atualizadoEm` posterior (`19:53:12.904028`, ante `19:53:12.567547`, em 08/12/2026).

A comparação com PostgreSQL foi documental. A execução em PostgreSQL ficou pendente porque o daemon Docker local estava indisponível.
