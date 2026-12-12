package br.unitins.tp1.resource;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import br.unitins.tp1.Dados;
import br.unitins.tp1.dto.ProdutoResumoDTO;
import br.unitins.tp1.service.ListaDesejoService;
import br.unitins.tp1.service.UsuarioLogadoService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.ws.rs.core.Response;

class ListaDesejoResourceTest {

    private ListaDesejoResource resource;
    private ListaDesejoService service;

    @BeforeEach
    void setUp() {
        service = mock(ListaDesejoService.class);
        UsuarioLogadoService usuarioLogado = mock(UsuarioLogadoService.class);
        when(usuarioLogado.getId()).thenReturn(5L);
        resource = new ListaDesejoResource();
        resource.service = service;
        resource.usuarioLogado = usuarioLogado;
    }

    @Test
    @DisplayName("lista de desejos exige token")
    void exigeJwt() {
        assertArrayEquals(new String[] { "CLIENTE", "ADM" },
                ListaDesejoResource.class.getAnnotation(RolesAllowed.class).value());
    }

    @Test
    @DisplayName("listar/adicionar/remover usam o id do token e retornam ProdutoResumoDTO")
    void operacoes() {
        when(service.listar(5L)).thenReturn(List.of(Dados.memoria(1L, "100.00", 1)));
        when(service.adicionar(5L, 1L)).thenReturn(List.of(Dados.memoria(1L, "100.00", 1)));
        when(service.remover(5L, 1L)).thenReturn(List.of());

        Response listar = resource.listar();
        assertInstanceOf(ProdutoResumoDTO.class, ((List<?>) listar.getEntity()).get(0));
        assertEquals(200, resource.adicionar(1L).getStatus());
        assertEquals(0, ((List<?>) resource.remover(1L).getEntity()).size());
        verify(service).adicionar(5L, 1L);
        verify(service).remover(5L, 1L);
    }
}
