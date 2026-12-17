package br.senai.organizows.controller;

import br.senai.organizows.dto.MaterialResponseDTO;
import br.senai.organizows.dto.MovimentacaoRequestDTO;
import br.senai.organizows.dto.response.ApiResponse;
import br.senai.organizows.service.MaterialService;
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
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<MaterialResponseDTO> registrar(@PathVariable Long id,
                                                      @Valid @RequestBody MovimentacaoRequestDTO pedido) {
        MaterialResponseDTO material = materialService.registrarMovimentacao(
                id, pedido.tipo(), pedido.quantidade().intValueExact());
        return ApiResponse.success("Movimentação registrada", material);
    }
}
