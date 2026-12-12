package br.unitins.tp1.dto;

import java.math.BigDecimal;

import br.unitins.tp1.model.Memoria;

/** Item da vitrine do e-commerce: só o necessário para listar o produto. */
public record ProdutoResumoDTO(
        Long id,
        String nome,
        String fabricante,
        String gigas,
        String velocidade,
        BigDecimal preco,
        boolean disponivel) {

    public static ProdutoResumoDTO fromEntity(Memoria memoria) {
        return new ProdutoResumoDTO(
                memoria.getId(),
                memoria.getNomeComercial(),
                memoria.getFabricante().getNome(),
                memoria.getGigas(),
                memoria.getVelocidade(),
                memoria.getPreco(),
                ProdutoDetalheDTO.quantidadeDisponivel(memoria) > 0);
    }
}
