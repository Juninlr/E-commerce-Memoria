package br.unitins.tp1.resource;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import br.unitins.tp1.Dados;
import br.unitins.tp1.Validacao;
import br.unitins.tp1.dto.CompraDTO;
import br.unitins.tp1.dto.ItemCompraDTO;
import br.unitins.tp1.dto.PedidoResponseDTO;
import br.unitins.tp1.exception.BusinessValidationException;
import br.unitins.tp1.model.EnderecoEntrega;
import br.unitins.tp1.model.FormaPagamento;
import br.unitins.tp1.model.ItemPedido;
import br.unitins.tp1.model.Pedido;
import br.unitins.tp1.model.StatusPedido;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.service.PedidoService;
import br.unitins.tp1.service.UsuarioLogadoService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.ws.rs.core.Response;

class PedidoResourceTest {

    private PedidoResource resource;
    private PedidoService service;

    @BeforeEach
    void setUp() {
        service = mock(PedidoService.class);
        UsuarioLogadoService usuarioLogado = mock(UsuarioLogadoService.class);
        when(usuarioLogado.getId()).thenReturn(5L);
        resource = new PedidoResource();
        resource.service = service;
        resource.usuarioLogado = usuarioLogado;
    }

    static Pedido pedido(Long id) {
        Usuario cliente = Dados.cliente(5L);
        Pedido pedido = new Pedido();
        pedido.setId(id);
        pedido.setUsuario(cliente);
        pedido.setDataHora(LocalDateTime.of(2026, 12, 1, 10, 0));
        pedido.setStatus(StatusPedido.AGUARDANDO_PAGAMENTO);
        pedido.setFormaPagamento(FormaPagamento.PIX);
        pedido.setEnderecoEntrega(EnderecoEntrega.copiar(Dados.endereco(1L, cliente)));
        ItemPedido item = new ItemPedido();
        item.setMemoria(Dados.memoria(1L, "249.90", 5));
        item.setNomeProduto("Memória Kingston DDR4 16GB 3600Mhz");
        item.setQuantidade(2);
        item.setPrecoUnitario(new BigDecimal("249.90"));
        pedido.adicionarItem(item);
        pedido.setValorTotal(pedido.calcularTotal());
        return pedido;
    }

    private CompraDTO compra() {
        return new CompraDTO(1L, FormaPagamento.PIX, List.of(new ItemCompraDTO(1L, 2)));
    }

    @Test
    @DisplayName("pedidos exigem token")
    void exigeJwt() {
        assertArrayEquals(new String[] { "CLIENTE", "ADM" },
                PedidoResource.class.getAnnotation(RolesAllowed.class).value());
    }

    @Test
    @DisplayName("comprar: 201 com Location, itens e subtotal")
    void comprar_201() {
        CompraDTO dto = compra();
        when(service.comprar(5L, dto)).thenReturn(pedido(10L));

        Response response = resource.comprar(dto);

        assertEquals(201, response.getStatus());
        assertEquals("/pedidos/10", response.getLocation().toString());
        PedidoResponseDTO corpo = assertInstanceOf(PedidoResponseDTO.class, response.getEntity());
        assertEquals(new BigDecimal("499.80"), corpo.valorTotal());
        assertEquals(new BigDecimal("499.80"), corpo.itens().get(0).subtotal());
        assertEquals("Palmas", corpo.enderecoEntrega().cidade());
    }

    @Test
    @DisplayName("comprar: falta de estoque propaga 409")
    void comprar_409() {
        CompraDTO dto = compra();
        when(service.comprar(5L, dto))
                .thenThrow(new BusinessValidationException(Response.Status.CONFLICT, "Estoque insuficiente"));
        assertThrows(BusinessValidationException.class, () -> resource.comprar(dto));
    }

    @Test
    @DisplayName("validação: itens vazios, quantidade zero e forma de pagamento ausente são rejeitados")
    void validacao() {
        assertEquals(java.util.Set.of("formaPagamento", "itens"),
                Validacao.camposInvalidos(new CompraDTO(1L, null, List.of())));
        assertEquals(java.util.Set.of("itens[0].quantidade"),
                Validacao.camposInvalidos(new CompraDTO(1L, FormaPagamento.PIX, List.of(new ItemCompraDTO(1L, 0)))));
    }
}
