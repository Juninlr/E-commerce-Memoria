package br.unitins.tp1.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import br.unitins.tp1.Dados;
import br.unitins.tp1.Validacao;
import br.unitins.tp1.dto.CompraDTO;
import br.unitins.tp1.dto.ItemCompraDTO;
import br.unitins.tp1.exception.BusinessValidationException;
import br.unitins.tp1.model.Endereco;
import br.unitins.tp1.model.FormaPagamento;
import br.unitins.tp1.model.Memoria;
import br.unitins.tp1.model.Pedido;
import br.unitins.tp1.model.StatusPedido;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.repository.EnderecoRepository;
import br.unitins.tp1.repository.EstoqueRepository;
import br.unitins.tp1.repository.MemoriaRepository;
import br.unitins.tp1.repository.PedidoRepository;
import br.unitins.tp1.repository.UsuarioRepository;
import jakarta.persistence.LockModeType;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

class PedidoServiceImplTest {

    private PedidoServiceImpl service;
    private PedidoRepository repository;
    private EnderecoRepository enderecoRepository;
    private MemoriaRepository memoriaRepository;
    private EstoqueRepository estoqueRepository;

    private Usuario cliente;
    private Endereco endereco;
    private Memoria ddr4;   // 249.90, 10 em estoque
    private Memoria ddr5;   // 599.90, 2 em estoque

    @BeforeEach
    void setUp() {
        repository = mock(PedidoRepository.class);
        UsuarioRepository usuarioRepository = mock(UsuarioRepository.class);
        enderecoRepository = mock(EnderecoRepository.class);
        memoriaRepository = mock(MemoriaRepository.class);
        estoqueRepository = mock(EstoqueRepository.class);
        service = new PedidoServiceImpl();
        service.repository = repository;
        service.usuarioRepository = usuarioRepository;
        service.enderecoRepository = enderecoRepository;
        service.memoriaRepository = memoriaRepository;
        service.estoqueRepository = estoqueRepository;

        cliente = Dados.cliente(5L);
        endereco = Dados.endereco(1L, cliente);
        ddr4 = Dados.memoria(1L, "249.90", 10);
        ddr5 = Dados.memoria(2L, "599.90", 2);

        when(usuarioRepository.findById(5L)).thenReturn(cliente);
        when(enderecoRepository.findByIdAndUsuario(1L, 5L)).thenReturn(endereco);
        when(memoriaRepository.findById(1L)).thenReturn(ddr4);
        when(memoriaRepository.findById(2L)).thenReturn(ddr5);
        when(estoqueRepository.findById(1L, LockModeType.PESSIMISTIC_WRITE)).thenReturn(ddr4.getEstoque());
        when(estoqueRepository.findById(2L, LockModeType.PESSIMISTIC_WRITE)).thenReturn(ddr5.getEstoque());
    }

    private CompraDTO compra(Long enderecoId, ItemCompraDTO... itens) {
        return new CompraDTO(enderecoId, FormaPagamento.PIX, List.of(itens));
    }

    @Test
    @DisplayName("comprar: calcula total com o preço do servidor, baixa o estoque e copia o endereço")
    void comprar_valido() {
        Pedido pedido = service.comprar(5L, compra(1L, new ItemCompraDTO(1L, 2), new ItemCompraDTO(2L, 1)));

        verify(repository).persist(pedido);
        assertSame(cliente, pedido.getUsuario());
        assertEquals(StatusPedido.AGUARDANDO_PAGAMENTO, pedido.getStatus());
        assertEquals(FormaPagamento.PIX, pedido.getFormaPagamento());
        assertEquals(new BigDecimal("1099.70"), pedido.getValorTotal()); // 2 x 249.90 + 599.90
        assertEquals(2, pedido.getItens().size());
        assertEquals("Memória Kingston DDR4 16GB 3600Mhz", pedido.getItens().get(0).getNomeProduto());
        assertEquals(8, ddr4.getEstoque().getQuantidade());
        assertEquals(1, ddr5.getEstoque().getQuantidade());
        assertEquals("77000000", pedido.getEnderecoEntrega().getCep());
    }

    @Test
    @DisplayName("comprar: preço do item fica congelado mesmo se o produto mudar de preço depois")
    void comprar_precoCongelado() {
        Pedido pedido = service.comprar(5L, compra(1L, new ItemCompraDTO(1L, 1)));
        ddr4.setPreco(new BigDecimal("999.99"));

        assertEquals(new BigDecimal("249.90"), pedido.getItens().get(0).getPrecoUnitario());
    }

    @Test
    @DisplayName("comprar: estoque insuficiente retorna 409 e o pedido não é salvo")
    void comprar_estoqueInsuficiente() {
        BusinessValidationException ex = assertThrows(BusinessValidationException.class,
                () -> service.comprar(5L, compra(1L, new ItemCompraDTO(2L, 3))));

        assertEquals(Response.Status.CONFLICT, ex.getStatus());
        assertEquals(2, ddr5.getEstoque().getQuantidade());
        verify(repository, never()).persist(any(Pedido.class));
    }

    @Test
    @DisplayName("comprar: quantidade acima de 99 e do estoque retorna 409 informando falta de estoque")
    void comprar_quantidadeAcimaDoEstoque() {
        ItemCompraDTO item = new ItemCompraDTO(2L, 100);

        assertTrue(Validacao.camposInvalidos(item).isEmpty());
        BusinessValidationException ex = assertThrows(BusinessValidationException.class,
                () -> service.comprar(5L, compra(1L, item)));

        assertEquals(Response.Status.CONFLICT, ex.getStatus());
        assertTrue(ex.getMessage().contains("fora de estoque"));
        verify(repository, never()).persist(any(Pedido.class));
    }

    @Test
    @DisplayName("comprar: endereço de outro cliente retorna 404")
    void comprar_enderecoDeOutro() {
        when(enderecoRepository.findByIdAndUsuario(7L, 5L)).thenReturn(null);

        assertThrows(NotFoundException.class, () -> service.comprar(5L, compra(7L, new ItemCompraDTO(1L, 1))));
        verify(estoqueRepository, never()).findById(anyLong(), eq(LockModeType.PESSIMISTIC_WRITE));
    }

    @Test
    @DisplayName("comprar: produto inexistente retorna 404")
    void comprar_produtoInexistente() {
        assertThrows(NotFoundException.class, () -> service.comprar(5L, compra(1L, new ItemCompraDTO(99L, 1))));
    }

    @Test
    @DisplayName("comprar: produto repetido no mesmo pedido retorna 400")
    void comprar_produtoRepetido() {
        assertThrows(BadRequestException.class,
                () -> service.comprar(5L, compra(1L, new ItemCompraDTO(1L, 1), new ItemCompraDTO(1L, 2))));
        verify(repository, never()).persist(any(Pedido.class));
    }
}
