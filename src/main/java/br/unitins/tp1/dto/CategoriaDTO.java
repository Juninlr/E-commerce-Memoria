package br.unitins.tp1.dto;

import jakarta.validation.constraints.NotBlank;

public record CategoriaDTO(
    @NotBlank(message = "O nome da categoria deve ser informado")
    String nome,
    String descricao
) {

}
