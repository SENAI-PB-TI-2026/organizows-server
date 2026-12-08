# SCRUM-40 — Demonstração das regras de localização

## Suíte unitária

Na raiz do projeto, execute `.\mvnw.cmd test` no PowerShell com Java 25. Para rodar somente os testes deste cartão, execute `.\mvnw.cmd "-Dtest=LocalizacaoServiceTest" test`.

Os dois testes chamam o serviço diretamente, com repositórios simulados, sem iniciar a aplicação ou conectar a um banco. A suíte verifica a rejeição do cadastro com pai inexistente e o bloqueio da exclusão de uma localização com material associado. O resultado esperado é `Tests run: 2, Failures: 0, Errors: 0, Skipped: 0` ao executar a classe isolada.

## Verificação manual

Na branch da tarefa, inicie o servidor local com Java 25 e o perfil H2 em memória. No PowerShell, execute `$env:SERVER_ADDRESS='127.0.0.1'` e `.\mvnw.cmd spring-boot:run`. Abra `http://localhost:8080/swagger-ui.html` e use somente os registros fictícios abaixo.

## Pai inexistente

Envie `POST /api/v1/localizacoes` com o seguinte corpo em uma instância nova:

```json
{"codigo":"TESTE-SCRUM40-INVALIDO","nome":"Sala inválida","localPaiId":999999}
```

Consulte `GET /api/v1/localizacoes/codigo/TESTE-SCRUM40-INVALIDO` para verificar que a localização não foi criada. Resultado observado nas duas requisições: `404`.

## Localização com material

1. Cadastre uma localização com `POST /api/v1/localizacoes` e o corpo `{"codigo":"TESTE-SCRUM40-SALA","nome":"Sala de teste"}`. Guarde o `data.id` da resposta.
2. Cadastre um material com `POST /api/v1/materiais`. No exemplo, substitua `1` em `localId` pelo ID obtido.

```json
{
  "codigo": "TESTE-SCRUM40-CABO",
  "nome": "Cabo de teste",
  "descricao": "Exemplo fictício",
  "categoria": "CABO",
  "grupo": "Cabos",
  "subgrupo": "Rede",
  "status": "DISPONIVEL",
  "localId": 1,
  "quantidadeMinima": 0,
  "quantidadeDisponivel": 0
}
```

3. Envie `DELETE /api/v1/localizacoes/{id}` com o ID da sala. Resultado observado: `409`, mesmo com saldo zero.
4. Consulte a sala por ID e o material por `GET /api/v1/materiais/codigo/TESTE-SCRUM40-CABO`. Resultado observado: ambos retornam `200`.
