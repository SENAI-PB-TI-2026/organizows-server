# SCRUM-44 — Validação das migrações de materiais

[Cartão SCRUM-44](https://team-senai.atlassian.net/browse/SCRUM-44)

Validação manual realizada na revisão `585903a`, com Java 25 e H2 2.4.240 em memória. A V1 cria `localizacao` e a V2 cria `material` com chave estrangeira obrigatória para `localizacao.id` e código único. A V3 adiciona as duas quantidades inteiras, com padrão zero e restrições contra valores negativos. A V4 restringe os valores de categoria e status. O banco guarda grupo e subgrupo em colunas de `material`, e o serviço valida a combinação usando o catálogo `CategoriaMaterial`. [PR #4](https://github.com/SENAI-PB-TI-2026/organizows-server/pull/4) · [PR #16](https://github.com/SENAI-PB-TI-2026/organizows-server/pull/16)

## Como reproduzir

1. Inicie a aplicação com o perfil `h2` em um banco vazio. Confira no log se o Flyway aplicou V1 a V4 e se a aplicação iniciou com a validação do esquema habilitada.
2. Envie `POST /api/v1/localizacoes` com `codigo: REV-LOCAL`, `nome: Local de revisao` e `tipo: SALA`. Guarde o ID retornado.
3. Consulte `GET /api/v1/materiais/classificacoes` e confirme a combinação `HARDWARE / Hardware / Armazenamento`.
4. Envie `POST /api/v1/materiais` com o JSON abaixo. Use em `localId` o ID retornado no passo 2.

```json
{
  "codigo": "REV-MAT",
  "nome": "Disco de teste",
  "descricao": "Registro ficticio",
  "categoria": "HARDWARE",
  "grupo": "Hardware",
  "subgrupo": "Armazenamento",
  "status": "DISPONIVEL",
  "localId": 1,
  "quantidadeDisponivel": 5,
  "quantidadeMinima": 2
}
```

5. Repita o cadastro com um novo código, primeiro com um grupo incompatível com a categoria e depois com um ID de localização inexistente.

## Resultados observados

| Verificação | Resultado |
| --- | --- |
| Inicialização em H2 vazio | Flyway validou e aplicou quatro migrações até a V4. A aplicação iniciou com sucesso. |
| Localização, catálogo e material válidos | Localização `201`, classificação `200` e material `201`. A consulta seguinte retornou o grupo, o subgrupo, a localização e as quantidades 5 e 2. |
| Grupo inválido e localização inexistente pela API | A API retornou `400` para o grupo e `404` para a localização. |
| Restrições verificadas por SQL direto em um segundo H2 vazio | O material válido foi recuperado com localização e quantidades. A chave estrangeira rejeitou localização inexistente (`23506`). As duas restrições rejeitaram quantidades negativas (`23513`). O índice único rejeitou código duplicado (`23505`). |

A verificação foi executada em H2. PostgreSQL via Docker Compose ficou fora desta execução.
