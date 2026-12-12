package br.unitins.tp1.dto;

import java.math.BigDecimal;
import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record MemoriaDTO(
        @NotBlank(message = "O modelo deve ser informado")
        @Size(max = 6, message = "O modelo deve conter no máximo 6 caracteres")
        String modelo,
        @NotBlank(message = "Quantidade de GBytes deve ser informada")
        @Size(max = 8, message = "A quantidade de gigas deve conter no máximo 8 caracteres")
        String gigas,
        @NotBlank(message = "A velocidade de Mhz deve ser informada")
        @Size(min = 5,max = 20, message = "A informação da velocidade deve conter no mínimo 5 e no máximo 20 caracteres")
        String velocidade,
        @NotNull(message = "O preço deve ser informado")
        @Positive(message = "O preço deve ser maior que zero")
        BigDecimal preco,

        @NotNull(message = "O fornecedor deve ser informado")
        Long fornecedorId,
        @NotNull(message = "O fabricante deve ser informado")
        Long fabricanteId,
        @NotNull (message = "O estoque deve ser informado")
        Long estoqueId,
        @NotEmpty (message = "A categoria deve ser informada")
        List<Long> categoriaIds
    ) {
}
