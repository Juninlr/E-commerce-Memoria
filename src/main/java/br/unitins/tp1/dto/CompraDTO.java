package br.unitins.tp1.dto;

import java.util.List;

import br.unitins.tp1.model.FormaPagamento;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

/**
 * Pedido de compra. Preços, total, status e comprador são definidos pelo servidor;
 * o comprador é sempre o usuário do token.
 */
public record CompraDTO(
        @NotNull(message = "O endereço de entrega deve ser informado")
        Long enderecoId,
        @NotNull(message = "A forma de pagamento deve ser informada (PIX, CARTAO_CREDITO ou BOLETO)")
        FormaPagamento formaPagamento,
        @NotEmpty(message = "O pedido deve ter ao menos um item")
        List<@NotNull @Valid ItemCompraDTO> itens) {
}
