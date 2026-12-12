package br.unitins.tp1.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import br.unitins.tp1.exception.BusinessValidationException;
import br.unitins.tp1.model.Estoque;
import br.unitins.tp1.repository.EstoqueRepository;
import br.unitins.tp1.repository.MemoriaRepository;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

class EstoqueServiceImplTest {

    private EstoqueServiceImpl service;
    private EstoqueRepository estoqueRepository;
    private MemoriaRepository memoriaRepository;

    @BeforeEach
    void setUp() {
        estoqueRepository = mock(EstoqueRepository.class);
        memoriaRepository = mock(MemoriaRepository.class);

        service = new EstoqueServiceImpl();
        service.estoqueRepository = estoqueRepository;
        service.memoriaRepository = memoriaRepository;
    }

    private Estoque estoque(Long id, int quantidade, int minima, String localizacao) {
        Estoque estoque = new Estoque();
        estoque.setId(id);
        estoque.setQuantidade(quantidade);
        estoque.setQuantidadeMinima(minima);
        estoque.setLocalizacao(localizacao);
        return estoque;
    }

    @Test
    @DisplayName("create: estoque é persistido e devolvido")
    void create_persiste() {
        Estoque novo = estoque(null, 50, 10, "Prateleira A1");

        assertSame(novo, service.create(novo));
        verify(estoqueRepository).persist(novo);
    }

    @Test
    @DisplayName("update: copia quantidade, quantidade mínima e localização")
    void update_atualizaCampos() {
        Estoque persistido = estoque(1L, 50, 10, "A1");
        when(estoqueRepository.findById(1L)).thenReturn(persistido);

        service.update(1L, estoque(null, 20, 4, "B2"));

        assertEquals(20, persistido.getQuantidade().intValue());
        assertEquals(4, persistido.getQuantidadeMinima().intValue());
        assertEquals("B2", persistido.getLocalizacao());
    }

    @Test
    @DisplayName("update: estoque inexistente lança NotFound (404)")
    void update_inexistente_lancaNotFound() {
        when(estoqueRepository.findById(99L)).thenReturn(null);

        assertThrows(NotFoundException.class, () -> service.update(99L, estoque(null, 1, 1, "X")));
    }

    @Test
    @DisplayName("delete: estoque vinculado a uma memória lança conflito (409) com a mensagem do estoque")
    void delete_estoqueEmUso_lancaConflito() {
        when(memoriaRepository.count("estoque.id", 1L)).thenReturn(1L);

        BusinessValidationException erro = assertThrows(BusinessValidationException.class,
                () -> service.delete(1L));

        assertEquals(Response.Status.CONFLICT, erro.getStatus());
        assertEquals("Estoque está vinculado a uma memória", erro.getMessage());
        verify(estoqueRepository, never()).deleteById(any());
    }

    @Test
    @DisplayName("delete: estoque inexistente lança NotFound (404)")
    void delete_inexistente_lancaNotFound() {
        when(estoqueRepository.deleteById(99L)).thenReturn(false);

        assertThrows(NotFoundException.class, () -> service.delete(99L));
    }

    @Test
    @DisplayName("delete: estoque livre é excluído")
    void delete_livre_exclui() {
        when(estoqueRepository.deleteById(1L)).thenReturn(true);

        service.delete(1L);

        verify(estoqueRepository).deleteById(1L);
    }

    @Test
    @DisplayName("findById: devolve o estoque existente")
    void findById_existente() {
        Estoque estoque = estoque(1L, 50, 10, "A1");
        when(estoqueRepository.findById(1L)).thenReturn(estoque);

        assertSame(estoque, service.findById(1L));
    }

    @Test
    @DisplayName("findById: inexistente lança NotFound (404)")
    void findById_inexistente_lancaNotFound() {
        when(estoqueRepository.findById(99L)).thenReturn(null);

        assertThrows(NotFoundException.class, () -> service.findById(99L));
    }

    @Test
    @DisplayName("findAll: devolve todos os estoques")
    void findAll_devolveLista() {
        when(estoqueRepository.listAll()).thenReturn(List.of(estoque(1L, 1, 1, "A"), estoque(2L, 2, 2, "B")));

        assertEquals(2, service.findAll().size());
    }
}
