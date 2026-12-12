package br.unitins.tp1.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import br.unitins.tp1.model.ItemPedido;
import br.unitins.tp1.model.Pedido;
import br.unitins.tp1.model.StatusPedido;

/** Linha do histórico de compras. O detalhe completo fica em GET /pedidos/{id}. */
public record PedidoResumoDTO(
        Long id,
        LocalDateTime dataHora,
        StatusPedido status,
        BigDecimal valorTotal,
        int quantidadeItens) {

    public static PedidoResumoDTO fromEntity(Pedido pedido) {
        return new PedidoResumoDTO(
                pedido.getId(),
                pedido.getDataHora(),
                pedido.getStatus(),
                pedido.getValorTotal(),
                pedido.getItens().stream().mapToInt(ItemPedido::getQuantidade).sum());
    }
}
