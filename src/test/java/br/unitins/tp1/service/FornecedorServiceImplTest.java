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
import br.unitins.tp1.model.Fornecedor;
import br.unitins.tp1.repository.FornecedorRepository;
import br.unitins.tp1.repository.MemoriaRepository;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

class FornecedorServiceImplTest {

    private FornecedorServiceImpl service;
    private FornecedorRepository fornecedorRepository;
    private MemoriaRepository memoriaRepository;

    @BeforeEach
    void setUp() {
        fornecedorRepository = mock(FornecedorRepository.class);
        memoriaRepository = mock(MemoriaRepository.class);

        service = new FornecedorServiceImpl();
        service.fornecedorRepository = fornecedorRepository;
        service.memoriaRepository = memoriaRepository;
    }

    private Fornecedor fornecedor(Long id, String nome, String cnpj, int prazo) {
        Fornecedor fornecedor = new Fornecedor();
        fornecedor.setId(id);
        fornecedor.setNome(nome);
        fornecedor.setCnpj(cnpj);
        fornecedor.setTelefone("11999999999");
        fornecedor.setEmail("contato@empresa.com");
        fornecedor.setPrazoEntrega(prazo);
        return fornecedor;
    }

    // ---------- create ----------

    @Test
    @DisplayName("create: fornecedor com CNPJ novo é persistido e devolvido")
    void create_cnpjNovo_persiste() {
        Fornecedor novo = fornecedor(null, "Kabum", "12345678901234", 7);

        assertSame(novo, service.create(novo));
        verify(fornecedorRepository).persist(novo);
    }

    @Test
    @DisplayName("create: CNPJ já cadastrado lança conflito (409) e não persiste")
    void create_cnpjDuplicado_lancaConflito() {
        when(fornecedorRepository.count("cnpj", "12345678901234")).thenReturn(1L);

        BusinessValidationException erro = assertThrows(BusinessValidationException.class,
                () -> service.create(fornecedor(null, "Kabum", "12345678901234", 7)));

        assertEquals(Response.Status.CONFLICT, erro.getStatus());
        assertEquals("Já existe um fornecedor com este CNPJ", erro.getMessage());
        verify(fornecedorRepository, never()).persist(any(Fornecedor.class));
    }

    // ---------- update ----------

    @Test
    @DisplayName("update: copia todos os campos, inclusive o prazo de entrega")
    void update_atualizaCampos() {
        Fornecedor persistido = fornecedor(1L, "Antigo", "11111111111111", 3);
        when(fornecedorRepository.findById(1L)).thenReturn(persistido);

        service.update(1L, fornecedor(null, "Terabyte", "22222222222222", 10));

        assertEquals("Terabyte", persistido.getNome());
        assertEquals("22222222222222", persistido.getCnpj());
        assertEquals(10, persistido.getPrazoEntrega().intValue());
    }

    @Test
    @DisplayName("update: fornecedor inexistente lança NotFound (404)")
    void update_inexistente_lancaNotFound() {
        when(fornecedorRepository.findById(99L)).thenReturn(null);

        assertThrows(NotFoundException.class,
                () -> service.update(99L, fornecedor(null, "Terabyte", "22222222222222", 10)));
    }

    @Test
    @DisplayName("update: CNPJ de outro fornecedor lança conflito (409) e não altera")
    void update_cnpjDeOutro_lancaConflito() {
        Fornecedor persistido = fornecedor(1L, "Antigo", "11111111111111", 3);
        when(fornecedorRepository.findById(1L)).thenReturn(persistido);
        when(fornecedorRepository.count("cnpj = ?1 and id <> ?2", "22222222222222", 1L)).thenReturn(1L);

        assertThrows(BusinessValidationException.class,
                () -> service.update(1L, fornecedor(null, "Terabyte", "22222222222222", 10)));

        assertEquals("11111111111111", persistido.getCnpj());
        assertEquals(3, persistido.getPrazoEntrega().intValue());
    }

    // ---------- delete ----------

    @Test
    @DisplayName("delete: fornecedor com memórias lança conflito (409) e não exclui")
    void delete_fornecedorEmUso_lancaConflito() {
        when(memoriaRepository.count("fornecedor.id", 1L)).thenReturn(2L);

        BusinessValidationException erro = assertThrows(BusinessValidationException.class,
                () -> service.delete(1L));

        assertEquals(Response.Status.CONFLICT, erro.getStatus());
        assertEquals("Fornecedor possui memórias vinculadas", erro.getMessage());
        verify(fornecedorRepository, never()).deleteById(any());
    }

    @Test
    @DisplayName("delete: fornecedor inexistente lança NotFound (404)")
    void delete_inexistente_lancaNotFound() {
        when(fornecedorRepository.deleteById(99L)).thenReturn(false);

        assertThrows(NotFoundException.class, () -> service.delete(99L));
    }

    @Test
    @DisplayName("delete: fornecedor sem memórias é excluído")
    void delete_semMemorias_exclui() {
        when(fornecedorRepository.deleteById(1L)).thenReturn(true);

        service.delete(1L);

        verify(fornecedorRepository).deleteById(1L);
    }

    // ---------- consultas ----------

    @Test
    @DisplayName("findById: devolve o fornecedor existente")
    void findById_existente() {
        Fornecedor fornecedor = fornecedor(1L, "Kabum", "12345678901234", 7);
        when(fornecedorRepository.findById(1L)).thenReturn(fornecedor);

        assertSame(fornecedor, service.findById(1L));
    }

    @Test
    @DisplayName("findById: inexistente lança NotFound (404)")
    void findById_inexistente_lancaNotFound() {
        when(fornecedorRepository.findById(99L)).thenReturn(null);

        assertThrows(NotFoundException.class, () -> service.findById(99L));
    }

    @Test
    @DisplayName("findAll: devolve todos os fornecedores")
    void findAll_devolveLista() {
        when(fornecedorRepository.listAll()).thenReturn(List.of(
                fornecedor(1L, "Kabum", "12345678901234", 7), fornecedor(2L, "Terabyte", "98765432109876", 5)));

        assertEquals(2, service.findAll().size());
    }
}
