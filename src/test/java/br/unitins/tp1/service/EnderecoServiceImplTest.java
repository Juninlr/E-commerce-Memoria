package br.unitins.tp1.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import br.unitins.tp1.Dados;
import br.unitins.tp1.dto.EnderecoDTO;
import br.unitins.tp1.model.Endereco;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.repository.EnderecoRepository;
import br.unitins.tp1.repository.UsuarioRepository;
import jakarta.ws.rs.NotFoundException;

class EnderecoServiceImplTest {

    private EnderecoServiceImpl service;
    private EnderecoRepository repository;
    private UsuarioRepository usuarioRepository;
    private Usuario dono;

    @BeforeEach
    void setUp() {
        repository = mock(EnderecoRepository.class);
        usuarioRepository = mock(UsuarioRepository.class);
        service = new EnderecoServiceImpl();
        service.repository = repository;
        service.usuarioRepository = usuarioRepository;
        dono = Dados.cliente(5L);
        when(usuarioRepository.findById(5L)).thenReturn(dono);
    }

    private EnderecoDTO dto() {
        return new EnderecoDTO("77000000", " Rua Nova ", "20", "Apto 1", "Centro", "Palmas", "to");
    }

    @Test
    @DisplayName("listar: busca somente os endereços do usuário do token")
    void listar_doUsuario() {
        List<Endereco> lista = List.of(Dados.endereco(1L, dono));
        when(repository.findByUsuario(5L)).thenReturn(lista);

        assertSame(lista, service.listar(5L));
    }

    @Test
    @DisplayName("buscar: endereço de outro cliente retorna 404")
    void buscar_deOutroCliente() {
        when(repository.findByIdAndUsuario(1L, 6L)).thenReturn(null);

        assertThrows(NotFoundException.class, () -> service.buscar(6L, 1L));
    }

    @Test
    @DisplayName("adicionar: vincula o endereço ao usuário do token e normaliza UF")
    void adicionar() {
        Endereco endereco = service.adicionar(5L, dto());

        verify(repository).persist(endereco);
        assertSame(dono, endereco.getUsuario());
        assertEquals("TO", endereco.getUf());
        assertEquals("Rua Nova", endereco.getLogradouro());
    }

    @Test
    @DisplayName("atualizar: altera o endereço do próprio usuário")
    void atualizar_proprio() {
        Endereco existente = Dados.endereco(1L, dono);
        when(repository.findByIdAndUsuario(1L, 5L)).thenReturn(existente);

        Endereco atualizado = service.atualizar(5L, 1L, dto());

        assertEquals("20", atualizado.getNumero());
        assertEquals("Apto 1", atualizado.getComplemento());
    }

    @Test
    @DisplayName("atualizar/remover: endereço de outro cliente retorna 404 e nada é alterado")
    void atualizarRemover_deOutro() {
        when(repository.findByIdAndUsuario(1L, 6L)).thenReturn(null);

        assertThrows(NotFoundException.class, () -> service.atualizar(6L, 1L, dto()));
        assertThrows(NotFoundException.class, () -> service.remover(6L, 1L));
        verify(repository, never()).delete(any());
    }

    @Test
    @DisplayName("remover: exclui o endereço do próprio usuário")
    void remover_proprio() {
        Endereco existente = Dados.endereco(1L, dono);
        when(repository.findByIdAndUsuario(1L, 5L)).thenReturn(existente);

        service.remover(5L, 1L);

        verify(repository).delete(existente);
        assertTrue(dono.getEnderecos().isEmpty());
    }
}
