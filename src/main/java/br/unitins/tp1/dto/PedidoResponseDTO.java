package br.unitins.tp1.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import br.unitins.tp1.model.EnderecoEntrega;
import br.unitins.tp1.model.FormaPagamento;
import br.unitins.tp1.model.Pedido;
import br.unitins.tp1.model.StatusPedido;

/** Detalhe de um pedido do cliente. */
public record PedidoResponseDTO(
        Long id,
        LocalDateTime dataHora,
        StatusPedido status,
        FormaPagamento formaPagamento,
        BigDecimal valorTotal,
        EnderecoEntregaDTO enderecoEntrega,
        List<ItemPedidoResponseDTO> itens) {

    public record EnderecoEntregaDTO(String cep, String logradouro, String numero, String complemento,
            String bairro, String cidade, String uf) {

        static EnderecoEntregaDTO fromEntity(EnderecoEntrega e) {
            return new EnderecoEntregaDTO(e.getCep(), e.getLogradouro(), e.getNumero(), e.getComplemento(),
                    e.getBairro(), e.getCidade(), e.getUf());
        }
    }

    public static PedidoResponseDTO fromEntity(Pedido pedido) {
        return new PedidoResponseDTO(
                pedido.getId(),
                pedido.getDataHora(),
                pedido.getStatus(),
                pedido.getFormaPagamento(),
                pedido.getValorTotal(),
                EnderecoEntregaDTO.fromEntity(pedido.getEnderecoEntrega()),
                pedido.getItens().stream().map(ItemPedidoResponseDTO::fromEntity).toList());
    }
}
