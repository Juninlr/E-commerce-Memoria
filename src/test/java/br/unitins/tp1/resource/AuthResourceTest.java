package br.unitins.tp1.resource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import br.unitins.tp1.dto.LoginDTO;
import br.unitins.tp1.dto.TokenResponseDTO;
import br.unitins.tp1.exception.BusinessValidationException;
import br.unitins.tp1.model.Perfil;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.service.AuthService;
import br.unitins.tp1.service.JwtService;
import jakarta.ws.rs.core.Response;

class AuthResourceTest {

    private AuthResource resource;
    private AuthService authService;
    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        authService = mock(AuthService.class);
        jwtService = mock(JwtService.class);
        resource = new AuthResource();
        resource.authService = authService;
        resource.jwtService = jwtService;
    }

    @Test
    @DisplayName("login: credenciais válidas retornam 200 com token e perfil")
    void login_valido() {
        Usuario admin = new Usuario();
        admin.setId(1L);
        admin.setLogin("admin");
        admin.setNome("Administrador");
        admin.setPerfil(Perfil.ADM);
        when(authService.autenticar("admin", "admin123")).thenReturn(admin);
        when(jwtService.gerarToken(admin)).thenReturn("token-jwt");
        when(jwtService.getDuracaoSegundos()).thenReturn(3600L);

        Response response = resource.login(new LoginDTO("admin", "admin123"));

        assertEquals(200, response.getStatus());
        TokenResponseDTO corpo = assertInstanceOf(TokenResponseDTO.class, response.getEntity());
        assertEquals("token-jwt", corpo.token());
        assertEquals("Bearer", corpo.tipo());
        assertEquals(Perfil.ADM, corpo.perfil());
    }

    @Test
    @DisplayName("login: credenciais inválidas propagam 401 e não geram token")
    void login_invalido() {
        when(authService.autenticar("admin", "x"))
                .thenThrow(new BusinessValidationException(Response.Status.UNAUTHORIZED, "Login ou senha inválidos"));

        assertThrows(BusinessValidationException.class, () -> resource.login(new LoginDTO("admin", "x")));
        verify(jwtService, never()).gerarToken(any());
    }

    @Test
    @DisplayName("LoginDTO.toString não expõe a senha")
    void loginDto_naoExpoeSenha() {
        assertFalse(new LoginDTO("admin", "admin123").toString().contains("admin123"));
    }
}
