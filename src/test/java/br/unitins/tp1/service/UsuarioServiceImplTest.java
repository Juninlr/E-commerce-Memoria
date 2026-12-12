package br.unitins.tp1.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import br.unitins.tp1.dto.CadastroCompletoDTO;
import br.unitins.tp1.dto.CadastroSimplesDTO;
import br.unitins.tp1.dto.EnderecoDTO;
import br.unitins.tp1.exception.BusinessValidationException;
import br.unitins.tp1.model.Perfil;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.repository.UsuarioRepository;
import jakarta.ws.rs.core.Response;

class UsuarioServiceImplTest {

    private UsuarioServiceImpl service;
    private UsuarioRepository repository;
    private HashService hashService;

    @BeforeEach
    void setUp() {
        repository = mock(UsuarioRepository.class);
        hashService = mock(HashService.class);
        when(hashService.gerarHash(anyString())).thenAnswer(i -> "HASH(" + i.getArgument(0) + ")");
        service = new UsuarioServiceImpl();
        service.repository = repository;
        service.hashService = hashService;
    }

    static CadastroSimplesDTO simples() {
        return new CadastroSimplesDTO("Maria Silva", "Maria@Email.com", "maria", "segredo123");
    }

    static EnderecoDTO enderecoDTO() {
        return new EnderecoDTO("77000000", "Quadra 104 Norte", "10", null, "Centro", "Palmas", "to");
    }

    static CadastroCompletoDTO completo() {
        return new CadastroCompletoDTO("Maria Silva", "maria@email.com", "maria", "segredo123",
                "12345678901", "63999998888", enderecoDTO());
    }

    // ---------- cadastro simples ----------

    @Test
    @DisplayName("cadastrarSimples: cria CLIENTE com senha em hash e e-mail normalizado")
    void cadastrarSimples_valido() {
        Usuario usuario = service.cadastrarSimples(simples());

        verify(repository).persist(usuario);
        assertEquals(Perfil.CLIENTE, usuario.getPerfil());
        assertEquals("HASH(segredo123)", usuario.getSenha());
        assertNotEquals("segredo123", usuario.getSenha());
        assertEquals("maria@email.com", usuario.getEmail());
        assertNull(usuario.getCpf());
        assertEquals(0, usuario.getEnderecos().size());
    }

    @Test
    @DisplayName("cadastrarSimples: login já usado retorna 409")
    void cadastrarSimples_loginDuplicado() {
        when(repository.existeLogin("maria", null)).thenReturn(true);

        BusinessValidationException ex = assertThrows(BusinessValidationException.class,
                () -> service.cadastrarSimples(simples()));
        assertEquals(Response.Status.CONFLICT, ex.getStatus());
        verify(repository, never()).persist(any(Usuario.class));
    }

    @Test
    @DisplayName("cadastrarSimples: e-mail já usado retorna 409")
    void cadastrarSimples_emailDuplicado() {
        when(repository.existeEmail("Maria@Email.com", null)).thenReturn(true);

        assertThrows(BusinessValidationException.class, () -> service.cadastrarSimples(simples()));
        verify(repository, never()).persist(any(Usuario.class));
    }

    // ---------- cadastro completo ----------

    @Test
    @DisplayName("cadastrarCompleto: cria CLIENTE com CPF, telefone e endereço vinculado")
    void cadastrarCompleto_valido() {
        Usuario usuario = service.cadastrarCompleto(completo());

        verify(repository).persist(usuario);
        assertEquals(Perfil.CLIENTE, usuario.getPerfil());
        assertEquals("12345678901", usuario.getCpf());
        assertEquals("63999998888", usuario.getTelefone());
        assertEquals(1, usuario.getEnderecos().size());
        assertEquals("TO", usuario.getEnderecos().get(0).getUf());
        assertEquals(usuario, usuario.getEnderecos().get(0).getUsuario());
    }

    @Test
    @DisplayName("cadastrarCompleto: CPF já cadastrado retorna 409")
    void cadastrarCompleto_cpfDuplicado() {
        when(repository.existeCpf("12345678901", null)).thenReturn(true);

        BusinessValidationException ex = assertThrows(BusinessValidationException.class,
                () -> service.cadastrarCompleto(completo()));
        assertEquals("CPF já cadastrado", ex.getMessage());
        verify(repository, never()).persist(any(Usuario.class));
    }
}
