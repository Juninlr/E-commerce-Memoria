package br.unitins.tp1.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ItemCompraDTO(
        @NotNull(message = "O produto deve ser informado")
        Long produtoId,
        @NotNull(message = "A quantidade deve ser informada")
        @Positive(message = "A quantidade deve ser maior que zero")
        Integer quantidade) {
}
