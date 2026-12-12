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
import br.unitins.tp1.model.Categoria;
import br.unitins.tp1.repository.CategoriaRepository;
import br.unitins.tp1.repository.MemoriaRepository;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

class CategoriaServiceImplTest {

    private CategoriaServiceImpl service;
    private CategoriaRepository categoriaRepository;
    private MemoriaRepository memoriaRepository;

    @BeforeEach
    void setUp() {
        categoriaRepository = mock(CategoriaRepository.class);
        memoriaRepository = mock(MemoriaRepository.class);

        service = new CategoriaServiceImpl();
        service.categoriaRepository = categoriaRepository;
        service.memoriaRepository = memoriaRepository;
    }

    private Categoria categoria(Long id, String nome, String descricao) {
        Categoria categoria = new Categoria();
        categoria.setId(id);
        categoria.setNome(nome);
        categoria.setDescricao(descricao);
        return categoria;
    }

    // ---------- create ----------

    @Test
    @DisplayName("create: categoria com nome novo é persistida e devolvida")
    void create_nomeNovo_persiste() {
        Categoria nova = categoria(null, "Desktop", "PC");

        assertSame(nova, service.create(nova));
        verify(categoriaRepository).persist(nova);
    }

    @Test
    @DisplayName("create: nome já existente lança conflito (409) e não persiste")
    void create_nomeDuplicado_lancaConflito() {
        when(categoriaRepository.count("upper(nome) = upper(?1)", "Desktop")).thenReturn(1L);

        BusinessValidationException erro = assertThrows(BusinessValidationException.class,
                () -> service.create(categoria(null, "Desktop", "PC")));

        assertEquals(Response.Status.CONFLICT, erro.getStatus());
        assertEquals("Já existe uma categoria com este nome", erro.getMessage());
        verify(categoriaRepository, never()).persist(any(Categoria.class));
    }

    // ---------- update ----------

    @Test
    @DisplayName("update: copia nome e descrição para a categoria persistida")
    void update_atualizaCampos() {
        Categoria persistida = categoria(1L, "Desktop", "PC");
        when(categoriaRepository.findById(1L)).thenReturn(persistida);

        service.update(1L, categoria(null, "Gamer", "Alta performance"));

        assertEquals("Gamer", persistida.getNome());
        assertEquals("Alta performance", persistida.getDescricao());
    }

    @Test
    @DisplayName("update: categoria inexistente lança NotFound (404)")
    void update_inexistente_lancaNotFound() {
        when(categoriaRepository.findById(99L)).thenReturn(null);

        assertThrows(NotFoundException.class, () -> service.update(99L, categoria(null, "Gamer", "x")));
    }

    @Test
    @DisplayName("update: nome usado por outra categoria lança conflito (409) e não altera")
    void update_nomeDeOutra_lancaConflito() {
        Categoria persistida = categoria(1L, "Desktop", "PC");
        when(categoriaRepository.findById(1L)).thenReturn(persistida);
        when(categoriaRepository.count("upper(nome) = upper(?1) and id <> ?2", "Gamer", 1L)).thenReturn(1L);

        assertThrows(BusinessValidationException.class, () -> service.update(1L, categoria(null, "Gamer", "x")));

        assertEquals("Desktop", persistida.getNome());
    }

    // ---------- delete ----------

    @Test
    @DisplayName("delete: categoria usada por memórias lança conflito (409) com a mensagem da categoria")
    void delete_categoriaEmUso_lancaConflito() {
        when(memoriaRepository.countByCategoria(1L)).thenReturn(2L);

        BusinessValidationException erro = assertThrows(BusinessValidationException.class,
                () -> service.delete(1L));

        assertEquals(Response.Status.CONFLICT, erro.getStatus());
        assertEquals("Categoria possui memórias vinculadas", erro.getMessage());
        verify(categoriaRepository, never()).deleteById(any());
    }

    @Test
    @DisplayName("delete: categoria inexistente lança NotFound (404)")
    void delete_inexistente_lancaNotFound() {
        when(categoriaRepository.deleteById(99L)).thenReturn(false);

        assertThrows(NotFoundException.class, () -> service.delete(99L));
    }

    @Test
    @DisplayName("delete: categoria sem vínculo é excluída")
    void delete_semVinculo_exclui() {
        when(categoriaRepository.deleteById(1L)).thenReturn(true);

        service.delete(1L);

        verify(categoriaRepository).deleteById(1L);
    }

    // ---------- consultas ----------

    @Test
    @DisplayName("findById: devolve a categoria existente")
    void findById_existente() {
        Categoria categoria = categoria(1L, "Desktop", "PC");
        when(categoriaRepository.findById(1L)).thenReturn(categoria);

        assertSame(categoria, service.findById(1L));
    }

    @Test
    @DisplayName("findById: inexistente lança NotFound (404)")
    void findById_inexistente_lancaNotFound() {
        when(categoriaRepository.findById(99L)).thenReturn(null);

        assertThrows(NotFoundException.class, () -> service.findById(99L));
    }

    @Test
    @DisplayName("findAll: devolve todas as categorias")
    void findAll_devolveLista() {
        when(categoriaRepository.listAll())
                .thenReturn(List.of(categoria(1L, "Desktop", "PC"), categoria(2L, "Gamer", "x")));

        assertEquals(2, service.findAll().size());
    }
}
