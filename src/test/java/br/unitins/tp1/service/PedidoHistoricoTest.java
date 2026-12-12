package br.unitins.tp1.service;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import br.unitins.tp1.model.Pedido;
import br.unitins.tp1.repository.PedidoRepository;
import jakarta.ws.rs.NotFoundException;

class PedidoHistoricoTest {

    private PedidoServiceImpl service;
    private PedidoRepository repository;

    @BeforeEach
    void setUp() {
        repository = mock(PedidoRepository.class);
        service = new PedidoServiceImpl();
        service.repository = repository;
    }

    @Test
    @DisplayName("historico: consulta somente os pedidos do usuário do token")
    void historico_doUsuario() {
        List<Pedido> pedidos = List.of(new Pedido());
        when(repository.findByUsuario(5L)).thenReturn(pedidos);

        assertSame(pedidos, service.historico(5L));
    }

    @Test
    @DisplayName("buscar: pedido do próprio usuário é retornado")
    void buscar_proprio() {
        Pedido pedido = new Pedido();
        when(repository.findByIdAndUsuario(10L, 5L)).thenReturn(pedido);

        assertSame(pedido, service.buscar(5L, 10L));
    }

    @Test
    @DisplayName("buscar: pedido de outro usuário retorna 404")
    void buscar_deOutro() {
        when(repository.findByIdAndUsuario(10L, 6L)).thenReturn(null);

        assertThrows(NotFoundException.class, () -> service.buscar(6L, 10L));
    }
}
