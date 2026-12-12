package br.unitins.tp1.dto;

import java.math.BigDecimal;

import br.unitins.tp1.model.ItemPedido;

public record ItemPedidoResponseDTO(
        Long produtoId,
        String nomeProduto,
        Integer quantidade,
        BigDecimal precoUnitario,
        BigDecimal subtotal) {

    public static ItemPedidoResponseDTO fromEntity(ItemPedido item) {
        return new ItemPedidoResponseDTO(
                item.getMemoria().getId(),
                item.getNomeProduto(),
                item.getQuantidade(),
                item.getPrecoUnitario(),
                item.getSubtotal());
    }
}
