package br.unitins.tp1.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import br.unitins.tp1.Dados;
import br.unitins.tp1.dto.AlterarSenhaDTO;
import br.unitins.tp1.dto.AtualizarUsuarioDTO;
import br.unitins.tp1.exception.BusinessValidationException;
import br.unitins.tp1.model.Perfil;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.repository.UsuarioRepository;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

/** Edição de dados e alteração de senha do usuário autenticado. */
class UsuarioContaServiceTest {

    private static final HashService HASH = new HashService();
    private static final String HASH_ATUAL = HASH.gerarHash("senhaAtual1");

    private UsuarioServiceImpl service;
    private UsuarioRepository repository;
    private Usuario usuario;

    @BeforeEach
    void setUp() {
        repository = mock(UsuarioRepository.class);
        service = new UsuarioServiceImpl();
        service.repository = repository;
        service.hashService = HASH;

        usuario = Dados.cliente(5L);
        usuario.setSenha(HASH_ATUAL);
        when(repository.findById(5L)).thenReturn(usuario);
    }

    // ---------- edição de dados ----------

    @Test
    @DisplayName("atualizarDados: altera nome, e-mail, CPF e telefone, sem mexer em login, perfil e senha")
    void atualizarDados_valido() {
        Usuario atualizado = service.atualizarDados(5L,
                new AtualizarUsuarioDTO(" Maria Nova ", "NOVA@email.com", "12345678901", "63988887777"));

        assertEquals("Maria Nova", atualizado.getNome());
        assertEquals("nova@email.com", atualizado.getEmail());
        assertEquals("12345678901", atualizado.getCpf());
        assertEquals("63988887777", atualizado.getTelefone());
        assertEquals("cliente5", atualizado.getLogin());
        assertEquals(Perfil.CLIENTE, atualizado.getPerfil());
        assertEquals(HASH_ATUAL, atualizado.getSenha());
    }

    @Test
    @DisplayName("atualizarDados: e-mail de outro usuário retorna 409 (o próprio e-mail é permitido)")
    void atualizarDados_emailDeOutro() {
        when(repository.existeEmail("outro@email.com", 5L)).thenReturn(true);

        BusinessValidationException ex = assertThrows(BusinessValidationException.class,
                () -> service.atualizarDados(5L, new AtualizarUsuarioDTO("Maria", "outro@email.com", null, null)));
        assertEquals(Response.Status.CONFLICT, ex.getStatus());
    }

    @Test
    @DisplayName("atualizarDados: CPF de outro usuário retorna 409")
    void atualizarDados_cpfDeOutro() {
        when(repository.existeCpf("12345678901", 5L)).thenReturn(true);

        assertThrows(BusinessValidationException.class,
                () -> service.atualizarDados(5L, new AtualizarUsuarioDTO("Maria", "m@e.com", "12345678901", null)));
    }

    @Test
    @DisplayName("atualizarDados: usuário inexistente retorna 404")
    void atualizarDados_inexistente() {
        assertThrows(NotFoundException.class,
                () -> service.atualizarDados(99L, new AtualizarUsuarioDTO("Maria", "m@e.com", null, null)));
    }

    // ---------- alteração de senha ----------

    @Test
    @DisplayName("alterarSenha: senha atual correta grava o hash da nova senha")
    void alterarSenha_valido() {
        service.alterarSenha(5L, new AlterarSenhaDTO("senhaAtual1", "novaSenha2"));

        assertEquals(true, HASH.verificar("novaSenha2", usuario.getSenha()));
        assertEquals(false, HASH.verificar("senhaAtual1", usuario.getSenha()));
    }

    @Test
    @DisplayName("alterarSenha: senha atual errada retorna 400 e não altera a senha")
    void alterarSenha_senhaAtualErrada() {
        BusinessValidationException ex = assertThrows(BusinessValidationException.class,
                () -> service.alterarSenha(5L, new AlterarSenhaDTO("errada", "novaSenha2")));
        assertEquals(Response.Status.BAD_REQUEST, ex.getStatus());
        assertEquals(HASH_ATUAL, usuario.getSenha());
    }

    @Test
    @DisplayName("alterarSenha: nova senha igual à atual retorna 400")
    void alterarSenha_igual() {
        assertThrows(BusinessValidationException.class,
                () -> service.alterarSenha(5L, new AlterarSenhaDTO("senhaAtual1", "senhaAtual1")));
        assertEquals(HASH_ATUAL, usuario.getSenha());
    }
}
