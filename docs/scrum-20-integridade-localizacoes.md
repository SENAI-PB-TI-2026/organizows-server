# SCRUM-20 — Verificação das regras de integridade

Aplicação iniciada com Java 25 e Maven Wrapper no perfil H2, em memória e com dados fictícios. No PowerShell, execute `$env:SERVER_ADDRESS='127.0.0.1'` e `.\mvnw.cmd spring-boot:run`. Use o Swagger em `/swagger-ui.html` ou envie as requisições HTTP diretamente.

1. Cadastre um bloco, um andar com o ID do bloco em `localPaiId` e uma sala com o ID do andar em `localPaiId`, usando `POST /api/v1/localizacoes`.
2. Tente cadastrar outra localização com `localPaiId: 999999` e consulte o código informado. Foram observados `404` no cadastro e `404` na consulta. O registro inválido não foi criado.
3. Envie a `POST /api/v1/materiais` um material fictício com nome, código único, descrição, categoria `CABO`, grupo `Cabos`, subgrupo `Rede`, status `DISPONIVEL`, quantidades mínima e disponível iguais a zero e `localId: 999999`. Foram observados `404` no cadastro e `404` na consulta pelo código.
4. Substitua `localId` pelo ID da sala e repita o cadastro. Foi observado `201`. Tente excluir a sala com `DELETE /api/v1/localizacoes/{id}`. A exclusão retornou `409`. A sala e o material retornaram `200` em suas respectivas consultas.
5. Atualize o nome da sala com `PUT /api/v1/localizacoes/{id}`, mantendo o código e o ID do andar como pai. A atualização retornou `200`. Na consulta da sala, `enderecoCompleto` passou a retornar `Bloco A > Andar 1 > Sala 102`.

A SCRUM-39 já cobre o bloqueio de exclusão, e a SCRUM-86 cobre a validação manual de pai e vínculos. As evidências acima também podem ser usadas na demonstração manual da SCRUM-40. A suíte unitária aguarda alinhamento docente, pois a suíte anterior foi removida da `develop` no commit `6d9fc17`. A verificação de ponta a ponta por QR Code depende da página da SCRUM-3 e da exibição de endereço da SCRUM-58.
