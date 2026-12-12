package br.unitins.tp1.resource;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import br.unitins.tp1.Dados;
import br.unitins.tp1.dto.EnderecoDTO;
import br.unitins.tp1.dto.EnderecoResponseDTO;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.service.EnderecoService;
import br.unitins.tp1.service.UsuarioLogadoService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

class EnderecoResourceTest {

    private EnderecoResource resource;
    private EnderecoService service;
    private Usuario cliente;

    @BeforeEach
    void setUp() {
        service = mock(EnderecoService.class);
        UsuarioLogadoService usuarioLogado = mock(UsuarioLogadoService.class);
        when(usuarioLogado.getId()).thenReturn(5L);
        resource = new EnderecoResource();
        resource.service = service;
        resource.usuarioLogado = usuarioLogado;
        cliente = Dados.cliente(5L);
    }

    private EnderecoDTO dto() {
        return new EnderecoDTO("77000000", "Rua 1", "10", null, "Centro", "Palmas", "TO");
    }

    @Test
    @DisplayName("endereços exigem token")
    void exigeJwt() {
        assertArrayEquals(new String[] { "CLIENTE", "ADM" },
                EnderecoResource.class.getAnnotation(RolesAllowed.class).value());
    }

    @Test
    @DisplayName("listar: retorna os endereços do usuário do token")
    void listar() {
        when(service.listar(5L)).thenReturn(List.of(Dados.endereco(1L, cliente), Dados.endereco(2L, cliente)));

        Response response = resource.listar();

        assertEquals(200, response.getStatus());
        List<?> corpo = assertInstanceOf(List.class, response.getEntity());
        assertEquals(2, corpo.size());
        assertInstanceOf(EnderecoResponseDTO.class, corpo.get(0));
    }

    @Test
    @DisplayName("adicionar: 201 com Location")
    void adicionar_201() {
        EnderecoDTO dto = dto();
        when(service.adicionar(5L, dto)).thenReturn(Dados.endereco(3L, cliente));

        Response response = resource.adicionar(dto);

        assertEquals(201, response.getStatus());
        assertEquals("/conta/enderecos/3", response.getLocation().toString());
    }

    @Test
    @DisplayName("atualizar e remover usam o id do token")
    void atualizarRemover() {
        EnderecoDTO dto = dto();
        when(service.atualizar(5L, 1L, dto)).thenReturn(Dados.endereco(1L, cliente));

        assertEquals(200, resource.atualizar(1L, dto).getStatus());
        assertEquals(204, resource.remover(1L).getStatus());
        verify(service).remover(5L, 1L);
    }

    @Test
    @DisplayName("buscar endereço de outro cliente propaga 404")
    void buscar_deOutro() {
        when(service.buscar(5L, 99L)).thenThrow(new NotFoundException());
        assertThrows(NotFoundException.class, () -> resource.buscar(99L));
    }
}
