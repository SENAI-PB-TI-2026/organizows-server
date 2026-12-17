# Testar e documentar rotas com Swagger

## Abrir a API

Na raiz, confira `java -version` e execute `.\mvnw.cmd spring-boot:run` no PowerShell.
Com Java 25 e sem perfil definido, o Spring usa H2 em memória. O Flyway cria o esquema
ao iniciar. O banco começa vazio e os dados somem ao encerrar a aplicação.
Abra [Swagger UI](http://localhost:8080/swagger-ui.html). Para usar PostgreSQL
no perfil dev, configure o .env local e suba o banco pelo Compose. A API roda à parte.

## Testar uma rota

Em Localizações, abra POST /api/v1/localizacoes, clique em **Try it out**,
substitua todo o corpo pelo JSON abaixo e clique em **Execute**.

```json
{"codigo":"BLOCO-A","nome":"Bloco A"}
```

Confira em **Request URL** o endereço enviado, inclusive os filtros.
Em **Server response**, compare **Code** com os códigos previstos em **Responses**.
No 201, leia em **Response body** os campos de ApiResponse.

| Campo | Leitura |
| --- | --- |
| success | true indica sucesso |
| message | mensagem da operação |
| data | resultado, incluindo o id criado |
| timestamp | data e hora de geração da resposta |

Repita o POST com `{"codigo":"SALA-1","nome":"Sala 1","localPaiId":1}`.
Troque 1 pelo id real do bloco. Use os ids recebidos nos parâmetros das consultas.
No PUT envie o mesmo corpo da sala com nome "Sala Azul", mantendo o pai.

### Conferência local em H2

Chamadas HTTP via PowerShell e curl na porta 18084. Caminhos relativos a
`/api/v1/localizacoes`. A tabela mostra os cenários executados.

| Rota e cenário | Documentado | Obtido |
| --- | --- | --- |
| POST bloco e sala | 201 | 201 nos dois |
| GET lista | 200 | 200 |
| GET /raizes | 200 | 200 |
| GET /{id} da sala | 200 | 200 |
| GET /codigo/SALA-1 | 200 | 200 |
| GET /{id}/filhas do bloco | 200 | 200 |
| GET /{id}/caminho da sala | 200 | 200 |
| PUT /{id} da sala | 200 | 200 |
| GET /{id}/impedimentos-exclusao do bloco e da sala | 200 | 200 nos dois |
| DELETE /{id} do bloco e depois da sala | 409 e 204 | 409 e 204 |

Em LocalizacaoService, a exclusão consulta possuiFilhas antes de apagar.
O bloco tem podeExcluir=false e gera LocalizacaoComFilhosException (409).
A sala sem vínculos tem podeExcluir=true e a exclusão retorna 204 sem corpo.

## Documentar uma rota nova

Abra LocalizacaoController e LocalizacaoRequestDTO como referência.
Use os imports de io.swagger.v3.oas.annotations do exemplo existente.

1. Na classe, use `@Tag(name = "Localizações")` para agrupar as rotas.
2. Acima do método com @PostMapping, escreva o título e explique o efeito.
3. Liste as respostas reais do método e do GlobalExceptionHandler. No POST,
   inclua criação, dados inválidos e código duplicado. O trecho abaixo resume o padrão.

```java
@Operation(summary = "Criar localização", description = "Sem pai, cria uma raiz.")
@ApiResponses({
    @io.swagger.v3.oas.annotations.responses.ApiResponse(
        responseCode = "201", description = "Localização criada"),
    @io.swagger.v3.oas.annotations.responses.ApiResponse(
        responseCode = "400", description = "Dados inválidos",
        content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
    @io.swagger.v3.oas.annotations.responses.ApiResponse(
        responseCode = "409", description = "Código duplicado",
        content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
})
```

O responseCode indica o HTTP, description explica quando ocorre e content
descreve o corpo. Confira o tipo de retorno do método para o sucesso.

4. Em rotas com parâmetros, escreva, por exemplo,
   `@Parameter(description = "ID da sala") @PathVariable Long id`.
   Para um filtro, use @Parameter antes de @RequestParam.
5. No DTO do corpo, coloque `@Schema(description = "Código único", example = "BLOCO-A")`
   sobre o campo codigo. Reinicie, recarregue o Swagger e execute o exemplo.
   Confira também um erro, repetindo o mesmo código.

## Erros comuns

- Mantenha o import de dto.response.ApiResponse para o corpo Java e o nome completo
  da anotação do Swagger para evitar a colisão dos nomes.
- Se a porta 8080 estiver ocupada, use `.\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--server.port=8081"` e abra a porta 8081.
- Se a compilação rejeitar a versão, confira o JDK de `.\mvnw.cmd -v` e ajuste JAVA_HOME para 25.
- Após reiniciar o H2, cadastre novamente os dados e confira os novos ids.
- Se o example falhar, confira campos obrigatórios, tamanhos e códigos repetidos.
  Remova localPaiId quando ainda não houver pai cadastrado.

## Respostas de erro e consultas

Consulte [erros da API](erros-api.md) quando o documento da equipe estiver integrado.
Veja também [consultas de localização](scrum-87-get-localizacoes.md) e
[consultas públicas do catálogo](consultas-publicas-catalogo.md).
