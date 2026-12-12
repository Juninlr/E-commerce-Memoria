package br.unitins.tp1.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.eclipse.microprofile.jwt.JsonWebToken;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import br.unitins.tp1.Dados;
import br.unitins.tp1.exception.BusinessValidationException;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.repository.UsuarioRepository;
import jakarta.ws.rs.core.Response;

class UsuarioLogadoServiceTest {

    private UsuarioLogadoService service;
    private JsonWebToken jwt;
    private UsuarioRepository repository;

    @BeforeEach
    void setUp() {
        jwt = mock(JsonWebToken.class);
        repository = mock(UsuarioRepository.class);
        service = new UsuarioLogadoService();
        service.jwt = jwt;
        service.usuarioRepository = repository;
    }

    @Test
    @DisplayName("getId: lê o id do claim sub do token")
    void getId_doSubject() {
        when(jwt.getSubject()).thenReturn("42");
        assertEquals(42L, service.getId());
    }

    @Test
    @DisplayName("getId: sem token retorna 401")
    void getId_semToken() {
        when(jwt.getSubject()).thenReturn(null);
        BusinessValidationException ex = assertThrows(BusinessValidationException.class, () -> service.getId());
        assertEquals(Response.Status.UNAUTHORIZED, ex.getStatus());
    }

    @Test
    @DisplayName("getId: sub não numérico retorna 401")
    void getId_subInvalido() {
        when(jwt.getSubject()).thenReturn("admin");
        assertThrows(BusinessValidationException.class, () -> service.getId());
    }

    @Test
    @DisplayName("getUsuario: carrega o usuário do token; se não existir mais, 401")
    void getUsuario() {
        Usuario usuario = Dados.cliente(42L);
        when(jwt.getSubject()).thenReturn("42");
        when(repository.findById(42L)).thenReturn(usuario);
        assertSame(usuario, service.getUsuario());

        when(repository.findById(42L)).thenReturn(null);
        assertThrows(BusinessValidationException.class, () -> service.getUsuario());
    }
}
