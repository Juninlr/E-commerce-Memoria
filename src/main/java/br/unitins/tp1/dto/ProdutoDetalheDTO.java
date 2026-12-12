package br.unitins.tp1.dto;

import java.math.BigDecimal;
import java.util.List;

import br.unitins.tp1.model.Categoria;
import br.unitins.tp1.model.Memoria;

/**
 * Página do produto no e-commerce. Não expõe dados internos (fornecedor, localização do estoque,
 * estoque mínimo), apenas o que o cliente precisa para decidir a compra.
 */
public record ProdutoDetalheDTO(
        Long id,
        String nome,
        String modelo,
        String gigas,
        String velocidade,
        BigDecimal preco,
        String fabricante,
        String paisOrigem,
        List<String> categorias,
        boolean disponivel,
        int quantidadeDisponivel) {

    public static ProdutoDetalheDTO fromEntity(Memoria memoria) {
        int quantidade = quantidadeDisponivel(memoria);
        return new ProdutoDetalheDTO(
                memoria.getId(),
                memoria.getNomeComercial(),
                memoria.getModelo(),
                memoria.getGigas(),
                memoria.getVelocidade(),
                memoria.getPreco(),
                memoria.getFabricante().getNome(),
                memoria.getFabricante().getPaisOrigem(),
                memoria.getCategorias().stream().map(Categoria::getNome).toList(),
                quantidade > 0,
                quantidade);
    }


    static int quantidadeDisponivel(Memoria memoria) {
        if (memoria.getEstoque() == null || memoria.getEstoque().getQuantidade() == null) {
            return 0;
        }
        return Math.max(0, memoria.getEstoque().getQuantidade());
    }
}
