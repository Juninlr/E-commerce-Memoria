package br.unitins.tp1.resource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import br.unitins.tp1.dto.MemoriaDTO;
import br.unitins.tp1.dto.MemoriaResponseDTO;
import br.unitins.tp1.exception.BusinessValidationException;
import br.unitins.tp1.model.Categoria;
import br.unitins.tp1.model.Estoque;
import br.unitins.tp1.model.Fabricante;
import br.unitins.tp1.model.Fornecedor;
import br.unitins.tp1.model.Memoria;
import br.unitins.tp1.service.CategoriaService;
import br.unitins.tp1.service.EstoqueService;
import br.unitins.tp1.service.FabricanteService;
import br.unitins.tp1.service.FornecedorService;
import br.unitins.tp1.service.MemoriaService;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

class MemoriaResourceTest {

    private MemoriaResource resource;
    private MemoriaService service;
    private FornecedorService fornecedorService;
    private FabricanteService fabricanteService;
    private EstoqueService estoqueService;
    private CategoriaService categoriaService;

    private Fornecedor fornecedor;
    private Fabricante fabricante;
    private Estoque estoque;
    private Categoria categoria;

    @BeforeEach
    void setUp() {
        service = mock(MemoriaService.class);
        fornecedorService = mock(FornecedorService.class);
        fabricanteService = mock(FabricanteService.class);
        estoqueService = mock(EstoqueService.class);
        categoriaService = mock(CategoriaService.class);

        // Os campos @Inject são package-private, então o teste (mesmo pacote) injeta os mocks direto
        resource = new MemoriaResource();
        resource.service = service;
        resource.fornecedorService = fornecedorService;
        resource.fabricanteService = fabricanteService;
        resource.estoqueService = estoqueService;
        resource.categoriaService = categoriaService;

        fornecedor = new Fornecedor();
        fornecedor.setId(1L);
        fabricante = new Fabricante();
        fabricante.setId(3L);
        estoque = new Estoque();
        estoque.setId(1L);
        categoria = new Categoria();
        categoria.setId(1L);
        categoria.setNome("Desktop");

        when(fornecedorService.findById(1L)).thenReturn(fornecedor);
        when(fabricanteService.findById(3L)).thenReturn(fabricante);
        when(estoqueService.findById(1L)).thenReturn(estoque);
        when(categoriaService.findById(1L)).thenReturn(categoria);
    }

    // ---------- helpers ----------

    private MemoriaDTO dto(Long fornecedorId, Long fabricanteId, Long estoqueId, List<Long> categoriaIds) {
        return new MemoriaDTO("DDR4", "16GB", "3600Mhz", new java.math.BigDecimal("199.90"), fornecedorId, fabricanteId, estoqueId, categoriaIds);
    }

    private MemoriaDTO dtoValido() {
        return dto(1L, 3L, 1L, List.of(1L));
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

    // ---------- GET ----------

    @Test
    @DisplayName("listar: retorna 200 com todas as memórias")
    void listar_retorna200() {
        when(service.findAll()).thenReturn(List.of(memoria(1L, "DDR4"), memoria(2L, "DDR5")));

        Response response = resource.listar();

        assertEquals(200, response.getStatus());
        assertEquals(2, ((List<?>) response.getEntity()).size());
    }

    @Test
    @DisplayName("buscarPorId: memória existente retorna 200 com estoque e categorias")
    void buscarPorId_existente_retorna200() {
        when(service.findById(1L)).thenReturn(memoria(1L, "DDR4"));

        Response response = resource.buscarPorId(1L);

        assertEquals(200, response.getStatus());
        MemoriaResponseDTO corpo = assertInstanceOf(MemoriaResponseDTO.class, response.getEntity());
        assertEquals("DDR4", corpo.modelo());
        assertEquals(1L, corpo.estoqueId().longValue());
        assertEquals(1, corpo.categorias().size());
    }

    @Test
    @DisplayName("buscarPorId: memória inexistente propaga NotFoundException (404)")
    void buscarPorId_inexistente_propagaNotFound() {
        when(service.findById(99L)).thenThrow(new NotFoundException("Memória não encontrada"));

        assertThrows(NotFoundException.class, () -> resource.buscarPorId(99L));
    }

    @Test
    @DisplayName("buscarPorFabricante: delega ao service e retorna 200")
    void buscarPorFabricante_retorna200() {
        when(service.findByFabricante("King")).thenReturn(List.of(memoria(1L, "DDR4")));

        Response response = resource.buscarPorFabricante("King");

        assertEquals(200, response.getStatus());
        assertEquals(1, ((List<?>) response.getEntity()).size());
        verify(service).findByFabricante("King");
    }

    @Test
    @DisplayName("buscarPorModelo: delega ao service e retorna 200")
    void buscarPorModelo_retorna200() {
        when(service.findByModelo("DDR4")).thenReturn(List.of(memoria(1L, "DDR4")));

        Response response = resource.buscarPorModelo("DDR4");

        assertEquals(200, response.getStatus());
        verify(service).findByModelo("DDR4");
    }

    @Test
    @DisplayName("buscarPorGigas: delega ao service e retorna 200")
    void buscarPorGigas_retorna200() {
        when(service.findByGigas("16GB")).thenReturn(List.of(memoria(1L, "DDR4")));

        Response response = resource.buscarPorGigas("16GB");

        assertEquals(200, response.getStatus());
        verify(service).findByGigas("16GB");
    }

    @Test
    @DisplayName("buscarPorVelocidade: delega ao service e retorna 200")
    void buscarPorVelocidade_retorna200() {
        when(service.findByVelocidade("3600")).thenReturn(List.of(memoria(1L, "DDR4")));

        Response response = resource.buscarPorVelocidade("3600");

        assertEquals(200, response.getStatus());
        verify(service).findByVelocidade("3600");
    }

    // ---------- POST ----------

    @Test
    @DisplayName("inserir: dados válidos retornam 201 e a memória é montada com todos os relacionamentos")
    void inserir_dadosValidos_retorna201EMontaMemoria() {
        when(service.create(any(Memoria.class))).thenAnswer(invocation -> {
            Memoria criada = invocation.getArgument(0);
            criada.setId(5L);
            return criada;
        });

        Response response = resource.inserir(dtoValido());

        assertEquals(201, response.getStatus());
        MemoriaResponseDTO corpo = assertInstanceOf(MemoriaResponseDTO.class, response.getEntity());
        assertEquals(5L, corpo.id().longValue());
        assertEquals("DDR4", corpo.modelo());

        ArgumentCaptor<Memoria> captor = ArgumentCaptor.forClass(Memoria.class);
        verify(service).create(captor.capture());
        Memoria enviada = captor.getValue();
        assertEquals("DDR4", enviada.getModelo());
        assertEquals("16GB", enviada.getGigas());
        assertEquals("3600Mhz", enviada.getVelocidade());
        assertSame(fornecedor, enviada.getFornecedor());
        assertSame(fabricante, enviada.getFabricante());
        assertSame(estoque, enviada.getEstoque());
        assertEquals(1, enviada.getCategorias().size());
        assertSame(categoria, enviada.getCategorias().get(0));
    }

    @Test
    @DisplayName("inserir: estoque já vinculado a outra memória propaga conflito (409)")
    void inserir_estoqueJaVinculado_propagaConflito() {
        when(service.create(any(Memoria.class)))
                .thenThrow(new BusinessValidationException(Response.Status.CONFLICT,
                        "Estoque já vinculado a outra memória"));

        BusinessValidationException erro = assertThrows(BusinessValidationException.class,
                () -> resource.inserir(dtoValido()));

        assertEquals(Response.Status.CONFLICT, erro.getStatus());
        assertEquals("Estoque já vinculado a outra memória", erro.getMessage());
    }

    @Test
    @DisplayName("inserir: memória igual (mesmo fabricante, modelo, gigas e velocidade) propaga conflito (409)")
    void inserir_memoriaDuplicada_propagaConflito() {
        when(service.create(any(Memoria.class)))
                .thenThrow(new BusinessValidationException(Response.Status.CONFLICT,
                        "Já existe uma memória igual deste fabricante (modelo, gigas e velocidade)"));

        BusinessValidationException erro = assertThrows(BusinessValidationException.class,
                () -> resource.inserir(dtoValido()));

        assertEquals(Response.Status.CONFLICT, erro.getStatus());
    }

    @Test
    @DisplayName("inserir: fornecedor inexistente propaga NotFound e a memória não é criada")
    void inserir_fornecedorInexistente_naoCria() {
        when(fornecedorService.findById(99L)).thenThrow(new NotFoundException("Fornecedor não encontrado"));

        assertThrows(NotFoundException.class, () -> resource.inserir(dto(99L, 3L, 1L, List.of(1L))));

        verify(service, never()).create(any(Memoria.class));
    }

    @Test
    @DisplayName("inserir: fabricante inexistente propaga NotFound e a memória não é criada")
    void inserir_fabricanteInexistente_naoCria() {
        when(fabricanteService.findById(99L)).thenThrow(new NotFoundException("Fabricante não encontrado"));

        assertThrows(NotFoundException.class, () -> resource.inserir(dto(1L, 99L, 1L, List.of(1L))));

        verify(service, never()).create(any(Memoria.class));
    }

    @Test
    @DisplayName("inserir: estoque inexistente propaga NotFound e a memória não é criada")
    void inserir_estoqueInexistente_naoCria() {
        when(estoqueService.findById(99L)).thenThrow(new NotFoundException("Estoque não encontrado"));

        assertThrows(NotFoundException.class, () -> resource.inserir(dto(1L, 3L, 99L, List.of(1L))));

        verify(service, never()).create(any(Memoria.class));
    }

    @Test
    @DisplayName("inserir: categoria inexistente propaga NotFound e a memória não é criada")
    void inserir_categoriaInexistente_naoCria() {
        when(categoriaService.findById(99L)).thenThrow(new NotFoundException("Categoria não encontrada"));

        assertThrows(NotFoundException.class, () -> resource.inserir(dto(1L, 3L, 1L, List.of(1L, 99L))));

        verify(service, never()).create(any(Memoria.class));
    }

    // ---------- PUT ----------

    @Test
    @DisplayName("atualizar: dados válidos retornam 204 e chamam update com o id da URL")
    void atualizar_dadosValidos_retorna204() {
        Response response = resource.atualizar(3L, dtoValido());

        assertEquals(204, response.getStatus());
        ArgumentCaptor<Memoria> captor = ArgumentCaptor.forClass(Memoria.class);
        verify(service).update(eq(3L), captor.capture());
        assertEquals("DDR4", captor.getValue().getModelo());
        assertSame(estoque, captor.getValue().getEstoque());
    }

    @Test
    @DisplayName("atualizar: memória inexistente propaga NotFoundException (404)")
    void atualizar_inexistente_propagaNotFound() {
        doThrow(new NotFoundException("Memória não encontrada")).when(service).update(eq(99L), any(Memoria.class));

        assertThrows(NotFoundException.class, () -> resource.atualizar(99L, dtoValido()));
    }

    @Test
    @DisplayName("atualizar: estoque de outra memória propaga conflito (409)")
    void atualizar_estoqueDeOutraMemoria_propagaConflito() {
        doThrow(new BusinessValidationException(Response.Status.CONFLICT, "Estoque já vinculado a outra memória"))
                .when(service).update(eq(3L), any(Memoria.class));

        BusinessValidationException erro = assertThrows(BusinessValidationException.class,
                () -> resource.atualizar(3L, dtoValido()));

        assertEquals(Response.Status.CONFLICT, erro.getStatus());
    }

    @Test
    @DisplayName("atualizar: estoque inexistente propaga NotFound e não chama update")
    void atualizar_estoqueInexistente_naoAtualiza() {
        when(estoqueService.findById(99L)).thenThrow(new NotFoundException("Estoque não encontrado"));

        assertThrows(NotFoundException.class, () -> resource.atualizar(3L, dto(1L, 3L, 99L, List.of(1L))));

        verify(service, never()).update(eq(3L), any(Memoria.class));
    }

    // ---------- DELETE ----------

    @Test
    @DisplayName("excluir: retorna 204 e chama delete com o id")
    void excluir_retorna204() {
        Response response = resource.excluir(1L);

        assertEquals(204, response.getStatus());
        verify(service).delete(1L);
    }

    @Test
    @DisplayName("excluir: memória inexistente propaga NotFoundException (404)")
    void excluir_inexistente_propagaNotFound() {
        doThrow(new NotFoundException("Memória não encontrada")).when(service).delete(99L);

        assertThrows(NotFoundException.class, () -> resource.excluir(99L));
    }
}
