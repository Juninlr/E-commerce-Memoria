package br.unitins.tp1.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import br.unitins.tp1.exception.BusinessValidationException;
import br.unitins.tp1.model.Categoria;
import br.unitins.tp1.model.Estoque;
import br.unitins.tp1.model.Fabricante;
import br.unitins.tp1.model.Fornecedor;
import br.unitins.tp1.model.Memoria;
import br.unitins.tp1.repository.MemoriaRepository;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

class MemoriaServiceImplTest {

    private MemoriaServiceImpl service;
    private MemoriaRepository repository;

    private Fornecedor fornecedor;
    private Fabricante fabricante;
    private Estoque estoque;
    private Categoria categoria;

    @BeforeEach
    void setUp() {
        repository = mock(MemoriaRepository.class);
        service = new MemoriaServiceImpl();
        service.repository = repository;

        fornecedor = new Fornecedor();
        fornecedor.setId(1L);
        fabricante = new Fabricante();
        fabricante.setId(3L);
        estoque = new Estoque();
        estoque.setId(1L);
        categoria = new Categoria();
        categoria.setId(1L);
    }

    private Memoria memoria(Long id, String modelo) {
        Memoria memoria = new Memoria();
        memoria.setId(id);
        memoria.setModelo(modelo);
        memoria.setGigas("16GB");
        memoria.setVelocidade("3600Mhz");
        memoria.setFornecedor(fornecedor);
        memoria.setFabricante(fabricante);
        memoria.setEstoque(estoque);
        memoria.setCategorias(new ArrayList<>(List.of(categoria)));
        return memoria;
    }

    // ---------- create ----------

    @Test
    @DisplayName("create: memória com estoque livre e produto novo é persistida e devolvida")
    void create_dadosLivres_persiste() {
        Memoria nova = memoria(null, "DDR4");

        assertSame(nova, service.create(nova));
        verify(repository).persist(nova);
    }

    @Test
    @DisplayName("create: estoque já vinculado a outra memória lança conflito (409) e não persiste")
    void create_estoqueJaVinculado_lancaConflito() {
        when(repository.count("estoque.id", 1L)).thenReturn(1L);

        BusinessValidationException erro = assertThrows(BusinessValidationException.class,
                () -> service.create(memoria(null, "DDR4")));

        assertEquals(Response.Status.CONFLICT, erro.getStatus());
        assertEquals("Estoque já vinculado a outra memória", erro.getMessage());
        verify(repository, never()).persist(any(Memoria.class));
    }

    @Test
    @DisplayName("create: memória igual (fabricante, modelo, gigas e velocidade) lança conflito (409)")
    void create_produtoDuplicado_lancaConflito() {
        when(repository.count(MemoriaServiceImpl.FILTRO_PRODUTO, "DDR4", "16GB", "3600Mhz", 3L)).thenReturn(1L);

        BusinessValidationException erro = assertThrows(BusinessValidationException.class,
                () -> service.create(memoria(null, "DDR4")));

        assertEquals(Response.Status.CONFLICT, erro.getStatus());
        verify(repository, never()).persist(any(Memoria.class));
    }

    // ---------- update ----------

    @Test
    @DisplayName("update: copia todos os campos e relacionamentos para a memória persistida")
    void update_copiaTodosOsCampos() {
        Memoria persistida = new Memoria();
        persistida.setId(1L);
        persistida.setModelo("Antiga");
        when(repository.findById(1L)).thenReturn(persistida);

        service.update(1L, memoria(null, "DDR5"));

        assertEquals("DDR5", persistida.getModelo());
        assertEquals("16GB", persistida.getGigas());
        assertEquals("3600Mhz", persistida.getVelocidade());
        assertSame(fornecedor, persistida.getFornecedor());
        assertSame(fabricante, persistida.getFabricante());
        assertSame(estoque, persistida.getEstoque());
        assertEquals(1, persistida.getCategorias().size());
    }

    @Test
    @DisplayName("update: memória inexistente lança NotFound (404)")
    void update_inexistente_lancaNotFound() {
        when(repository.findById(99L)).thenReturn(null);

        assertThrows(NotFoundException.class, () -> service.update(99L, memoria(null, "DDR5")));
    }

    @Test
    @DisplayName("update: estoque de outra memória lança conflito (409) e não altera")
    void update_estoqueDeOutraMemoria_lancaConflito() {
        Memoria persistida = memoria(1L, "DDR4");
        when(repository.findById(1L)).thenReturn(persistida);
        when(repository.count("estoque.id = ?1 and id <> ?2", 1L, 1L)).thenReturn(1L);

        BusinessValidationException erro = assertThrows(BusinessValidationException.class,
                () -> service.update(1L, memoria(null, "DDR5")));

        assertEquals(Response.Status.CONFLICT, erro.getStatus());
        assertEquals("DDR4", persistida.getModelo());
    }

    @Test
    @DisplayName("update: produto igual ao de outra memória lança conflito (409) e não altera")
    void update_produtoDeOutraMemoria_lancaConflito() {
        Memoria persistida = memoria(1L, "DDR4");
        when(repository.findById(1L)).thenReturn(persistida);
        when(repository.count(MemoriaServiceImpl.FILTRO_PRODUTO_DE_OUTRA, "DDR5", "16GB", "3600Mhz", 3L, 1L))
                .thenReturn(1L);

        assertThrows(BusinessValidationException.class, () -> service.update(1L, memoria(null, "DDR5")));

        assertEquals("DDR4", persistida.getModelo());
    }

    // ---------- delete ----------

    @Test
    @DisplayName("delete: memória existente é excluída")
    void delete_existente_exclui() {
        when(repository.deleteById(1L)).thenReturn(true);

        service.delete(1L);

        verify(repository).deleteById(1L);
    }

    @Test
    @DisplayName("delete: memória inexistente lança NotFound (404)")
    void delete_inexistente_lancaNotFound() {
        when(repository.deleteById(99L)).thenReturn(false);

        assertThrows(NotFoundException.class, () -> service.delete(99L));
    }

    @Test
    @DisplayName("delete: memória já comprada lança conflito (409) e não exclui")
    void delete_jaComprada_lancaConflito() {
        when(repository.countItensPedido(1L)).thenReturn(1L);

        BusinessValidationException erro = assertThrows(BusinessValidationException.class,
                () -> service.delete(1L));

        assertEquals(Response.Status.CONFLICT, erro.getStatus());
        assertEquals("Memória possui compras vinculadas", erro.getMessage());
        verify(repository, never()).removerDasListasDesejos(1L);
        verify(repository, never()).deleteById(1L);
    }

    @Test
    @DisplayName("delete: sai das listas de desejos antes de ser excluída")
    void delete_removeDasListasDeDesejos() {
        when(repository.deleteById(1L)).thenReturn(true);

        service.delete(1L);

        InOrder ordem = inOrder(repository);
        ordem.verify(repository).removerDasListasDesejos(1L);
        ordem.verify(repository).deleteById(1L);
    }

    // ---------- consultas ----------

    @Test
    @DisplayName("findById: devolve a memória existente")
    void findById_existente() {
        Memoria memoria = memoria(1L, "DDR4");
        when(repository.findById(1L)).thenReturn(memoria);

        assertSame(memoria, service.findById(1L));
    }

    @Test
    @DisplayName("findById: inexistente lança NotFound (404)")
    void findById_inexistente_lancaNotFound() {
        when(repository.findById(99L)).thenReturn(null);

        assertThrows(NotFoundException.class, () -> service.findById(99L));
    }

    @Test
    @DisplayName("findAll: devolve todas as memórias")
    void findAll_devolveLista() {
        when(repository.listAll()).thenReturn(List.of(memoria(1L, "DDR4"), memoria(2L, "DDR5")));

        assertEquals(2, service.findAll().size());
    }

    @Test
    @DisplayName("findByModelo, findByFabricante, findByGigas e findByVelocidade delegam ao repositório")
    void buscas_delegamAoRepositorio() {
        when(repository.findByModelo("DDR4")).thenReturn(List.of(memoria(1L, "DDR4")));
        when(repository.findByFabricante("King")).thenReturn(List.of(memoria(1L, "DDR4")));
        when(repository.findByGigas("16GB")).thenReturn(List.of(memoria(1L, "DDR4")));
        when(repository.findByVelocidade("3600")).thenReturn(List.of(memoria(1L, "DDR4")));

        assertEquals(1, service.findByModelo("DDR4").size());
        assertEquals(1, service.findByFabricante("King").size());
        assertEquals(1, service.findByGigas("16GB").size());
        assertEquals(1, service.findByVelocidade("3600").size());
    }
}
