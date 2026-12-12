package br.unitins.tp1.dto;

import java.math.BigDecimal;

/** Filtros opcionais da busca de produtos do e-commerce. */
public record FiltroProdutoDTO(
        String termo,
        Long categoriaId,
        BigDecimal precoMin,
        BigDecimal precoMax,
        int pagina,
        int tamanho) {
}
