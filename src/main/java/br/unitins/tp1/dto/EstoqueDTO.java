package br.unitins.tp1.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record EstoqueDTO(
    @NotNull(message = "A quantidade deve ser informada")
    @PositiveOrZero(message = "A quantidade não pode ser negativa")
    Integer quantidade,
    @NotNull(message = "A quantidade mínima deve ser informada")
    @PositiveOrZero(message = "A quantidade mínima não pode ser negativa")
    Integer quantidadeMinima,
    @NotBlank(message = "A localização deve ser informada")
    String localizacao) {

}
