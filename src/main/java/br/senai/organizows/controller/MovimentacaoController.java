package br.senai.organizows.controller;

import br.senai.organizows.dto.MaterialResponseDTO;
import br.senai.organizows.dto.MovimentacaoRequestDTO;
import br.senai.organizows.dto.response.ApiErrorResponse;
import br.senai.organizows.dto.response.ApiResponse;
import br.senai.organizows.service.MaterialService;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/materiais/{id}/movimentacoes")
public class MovimentacaoController {

    private final MaterialService materialService;

    public MovimentacaoController(MaterialService materialService) {
        this.materialService = materialService;
    }

    @PostMapping
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201",
                    description = "Movimentação registrada e saldo atualizado", useReturnTypeSchema = true),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400",
                    description = "Dados inválidos, saldo insuficiente ou limite de saldo excedido",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404",
                    description = "Material não encontrado",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<MaterialResponseDTO> registrar(@PathVariable Long id,
                                                      @Valid @RequestBody MovimentacaoRequestDTO pedido) {
        MaterialResponseDTO material = materialService.registrarMovimentacao(
                id, pedido.tipo(), pedido.quantidade().intValueExact());
        return ApiResponse.success("Movimentação registrada", material);
    }
}
