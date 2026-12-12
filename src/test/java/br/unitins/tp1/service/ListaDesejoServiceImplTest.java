package br.unitins.tp1.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import br.unitins.tp1.Dados;
import br.unitins.tp1.model.Memoria;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.repository.MemoriaRepository;
import br.unitins.tp1.repository.UsuarioRepository;
import jakarta.ws.rs.NotFoundException;

class ListaDesejoServiceImplTest {

    private ListaDesejoServiceImpl service;
    private MemoriaRepository memoriaRepository;
    private Usuario cliente;
    private Usuario outroCliente;
    private Memoria produto1;
    private Memoria produto2;

    @BeforeEach
    void setUp() {
        UsuarioRepository usuarioRepository = mock(UsuarioRepository.class);
        memoriaRepository = mock(MemoriaRepository.class);
        service = new ListaDesejoServiceImpl();
        service.usuarioRepository = usuarioRepository;
        service.memoriaRepository = memoriaRepository;

        cliente = Dados.cliente(5L);
        outroCliente = Dados.cliente(6L);
        produto1 = Dados.memoria(1L, "100.00", 3);
        produto2 = Dados.memoria(2L, "200.00", 3);
        when(usuarioRepository.findById(5L)).thenReturn(cliente);
        when(usuarioRepository.findById(6L)).thenReturn(outroCliente);
        when(memoriaRepository.findById(1L)).thenReturn(produto1);
        when(memoriaRepository.findById(2L)).thenReturn(produto2);
    }

    @Test
    @DisplayName("adicionar: produto entra na lista do usuário do token, ordenada por id")
    void adicionar() {
        service.adicionar(5L, 2L);
        List<Memoria> lista = service.adicionar(5L, 1L);

        assertEquals(List.of(produto1, produto2), lista);
    }

    @Test
    @DisplayName("adicionar: é idempotente (não duplica)")
    void adicionar_idempotente() {
        service.adicionar(5L, 1L);
        assertEquals(1, service.adicionar(5L, 1L).size());
    }

    @Test
    @DisplayName("adicionar: produto inexistente retorna 404")
    void adicionar_produtoInexistente() {
        assertThrows(NotFoundException.class, () -> service.adicionar(5L, 99L));
    }

    @Test
    @DisplayName("listas são independentes entre usuários")
    void listasIndependentes() {
        service.adicionar(5L, 1L);

        assertTrue(service.listar(6L).isEmpty());
        assertEquals(1, service.listar(5L).size());
    }

    @Test
    @DisplayName("remover: tira o produto; produto fora da lista retorna 404")
    void remover() {
        service.adicionar(5L, 1L);

        assertTrue(service.remover(5L, 1L).isEmpty());
        assertThrows(NotFoundException.class, () -> service.remover(5L, 1L));
    }
}
