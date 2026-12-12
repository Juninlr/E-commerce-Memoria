package br.unitins.tp1.dto;

import br.unitins.tp1.model.Estoque;

public record EstoqueResponseDTO(
    Long id,
    Integer quantidade,
    Integer quantidadeMinima,
    String localizacao) {

    public static EstoqueResponseDTO fromEntity(Estoque estoque) {
        return new EstoqueResponseDTO(
            estoque.getId(),
            estoque.getQuantidade(),
            estoque.getQuantidadeMinima(),
            estoque.getLocalizacao()
        );
    }
}
