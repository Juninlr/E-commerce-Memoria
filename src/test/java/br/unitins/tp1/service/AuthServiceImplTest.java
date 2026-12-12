package br.unitins.tp1.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import br.unitins.tp1.exception.BusinessValidationException;
import br.unitins.tp1.model.Perfil;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.repository.UsuarioRepository;
import jakarta.ws.rs.core.Response;

class AuthServiceImplTest {

    // um hash real, gerado uma vez, para não depender de mock do bcrypt
    private static final HashService HASH = new HashService();
    private static final String HASH_SENHA = HASH.gerarHash("segredo123");

    private AuthServiceImpl service;
    private UsuarioRepository repository;

    @BeforeEach
    void setUp() {
        repository = mock(UsuarioRepository.class);
        service = new AuthServiceImpl();
        service.usuarioRepository = repository;
        service.hashService = HASH;
    }

    private Usuario usuario(Perfil perfil) {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setLogin("maria");
        usuario.setSenha(HASH_SENHA);
        usuario.setPerfil(perfil);
        return usuario;
    }

    @Test
    @DisplayName("hash: bcrypt não guarda a senha em texto e valida corretamente")
    void hash_validaSenha() {
        assertTrue(HASH_SENHA.startsWith("$2a$12$"));
        assertTrue(HASH.verificar("segredo123", HASH_SENHA));
        assertFalse(HASH.verificar("errada", HASH_SENHA));
        assertFalse(HASH.verificar(null, HASH_SENHA));
    }

    @Test
    @DisplayName("autenticar: cliente com senha correta é autenticado")
    void autenticar_cliente() {
        Usuario cliente = usuario(Perfil.CLIENTE);
        when(repository.findByLogin("maria")).thenReturn(Optional.of(cliente));

        assertSame(cliente, service.autenticar("maria", "segredo123"));
    }

    @Test
    @DisplayName("autenticar: administrador com senha correta é autenticado")
    void autenticar_admin() {
        Usuario admin = usuario(Perfil.ADM);
        when(repository.findByLogin("maria")).thenReturn(Optional.of(admin));

        assertEquals(Perfil.ADM, service.autenticar("maria", "segredo123").getPerfil());
    }

    @Test
    @DisplayName("autenticar: senha errada lança 401")
    void autenticar_senhaErrada() {
        when(repository.findByLogin("maria")).thenReturn(Optional.of(usuario(Perfil.CLIENTE)));

        BusinessValidationException ex = assertThrows(BusinessValidationException.class,
                () -> service.autenticar("maria", "errada"));
        assertEquals(Response.Status.UNAUTHORIZED, ex.getStatus());
    }

    @Test
    @DisplayName("autenticar: login inexistente lança 401 com a mesma mensagem da senha errada")
    void autenticar_loginInexistente() {
        when(repository.findByLogin("ninguem")).thenReturn(Optional.empty());

        BusinessValidationException ex = assertThrows(BusinessValidationException.class,
                () -> service.autenticar("ninguem", "x"));
        assertEquals(Response.Status.UNAUTHORIZED, ex.getStatus());
        assertEquals(AuthServiceImpl.CREDENCIAIS_INVALIDAS, ex.getMessage());
    }
}
