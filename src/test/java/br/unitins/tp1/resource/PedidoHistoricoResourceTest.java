package br.unitins.tp1.resource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import br.unitins.tp1.dto.PedidoResponseDTO;
import br.unitins.tp1.dto.PedidoResumoDTO;
import br.unitins.tp1.service.PedidoService;
import br.unitins.tp1.service.UsuarioLogadoService;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

class PedidoHistoricoResourceTest {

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

    @Test
    @DisplayName("historico: retorna o resumo dos pedidos do usuário do token")
    void historico() {
        when(service.historico(5L)).thenReturn(List.of(PedidoResourceTest.pedido(10L), PedidoResourceTest.pedido(11L)));

        Response response = resource.historico();

        assertEquals(200, response.getStatus());
        List<?> corpo = assertInstanceOf(List.class, response.getEntity());
        PedidoResumoDTO primeiro = assertInstanceOf(PedidoResumoDTO.class, corpo.get(0));
        assertEquals(2, corpo.size());
        assertEquals(2, primeiro.quantidadeItens());
        assertEquals(new BigDecimal("499.80"), primeiro.valorTotal());
    }

    @Test
    @DisplayName("buscar: retorna o detalhe do pedido do próprio usuário")
    void buscar() {
        when(service.buscar(5L, 10L)).thenReturn(PedidoResourceTest.pedido(10L));

        PedidoResponseDTO corpo = assertInstanceOf(PedidoResponseDTO.class, resource.buscar(10L).getEntity());
        assertEquals(10L, corpo.id());
        assertEquals(1, corpo.itens().size());
    }

    @Test
    @DisplayName("buscar: pedido de outro cliente propaga 404")
    void buscar_deOutro() {
        when(service.buscar(5L, 99L)).thenThrow(new NotFoundException());
        assertThrows(NotFoundException.class, () -> resource.buscar(99L));
    }
}
