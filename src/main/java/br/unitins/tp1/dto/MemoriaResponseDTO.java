package br.unitins.tp1.dto;

import java.math.BigDecimal;
import java.util.List;

import br.unitins.tp1.model.Memoria;

public record MemoriaResponseDTO(
    Long id,
    String modelo,
    String gigas,
    String velocidade,
    BigDecimal preco,
    Long fabricanteId,
    Long fornecedorId,
    Long estoqueId,
    List<CategoriaResponseDTO> categorias
) {

    public static MemoriaResponseDTO fromEntity(Memoria memoria) {
        return new MemoriaResponseDTO(
            memoria.getId(),
            memoria.getModelo(),
            memoria.getGigas(),
            memoria.getVelocidade(),
            memoria.getPreco(),
            memoria.getFabricante().getId(),
            memoria.getFornecedor().getId(),
            memoria.getEstoque().getId(),
            memoria.getCategorias().stream()
                .map(CategoriaResponseDTO::fromEntity)
                .toList()
        );
    }
}
