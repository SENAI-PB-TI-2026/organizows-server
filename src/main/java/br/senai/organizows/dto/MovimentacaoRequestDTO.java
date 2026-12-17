package br.senai.organizows.dto;

import br.senai.organizows.model.TipoMovimentacao;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record MovimentacaoRequestDTO(
        @NotNull TipoMovimentacao tipo,
        @NotNull @Positive @Max(Integer.MAX_VALUE) @Digits(integer = 10, fraction = 0) BigDecimal quantidade
) {
}
