package br.unitins.tp1.resource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import br.unitins.tp1.Dados;
import br.unitins.tp1.dto.FiltroProdutoDTO;
import br.unitins.tp1.dto.ProdutoDetalheDTO;
import br.unitins.tp1.dto.ProdutoResumoDTO;
import br.unitins.tp1.service.ProdutoService;
import jakarta.annotation.security.PermitAll;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

class ProdutoResourceTest {

    private ProdutoResource resource;
    private ProdutoService service;

    @BeforeEach
    void setUp() {
        service = mock(ProdutoService.class);
        resource = new ProdutoResource();
        resource.service = service;
    }

    @Test
    @DisplayName("vitrine é pública (não exige token)")
    void vitrinePublica() {
        assertNotNull(ProdutoResource.class.getAnnotation(PermitAll.class));
    }

    @Test
    @DisplayName("buscar: retorna 200 com ProdutoResumoDTO e repassa os filtros")
    void buscar_retornaResumo() {
        when(service.buscar(any())).thenReturn(List.of(Dados.memoria(1L, "249.90", 5), Dados.memoria(2L, "99.90", 0)));

        Response response = resource.buscar("ddr4", 1L, new BigDecimal("50"), null, 0, 12);

        assertEquals(200, response.getStatus());
        List<?> corpo = assertInstanceOf(List.class, response.getEntity());
        ProdutoResumoDTO primeiro = assertInstanceOf(ProdutoResumoDTO.class, corpo.get(0));
        assertEquals("Memória Kingston DDR4 16GB 3600Mhz", primeiro.nome());
        assertEquals("Kingston", primeiro.fabricante());
        assertTrue(primeiro.disponivel());
        assertFalse(((ProdutoResumoDTO) corpo.get(1)).disponivel());

        ArgumentCaptor<FiltroProdutoDTO> filtro = ArgumentCaptor.forClass(FiltroProdutoDTO.class);
        org.mockito.Mockito.verify(service).buscar(filtro.capture());
        assertEquals("ddr4", filtro.getValue().termo());
        assertEquals(1L, filtro.getValue().categoriaId());
        assertEquals(12, filtro.getValue().tamanho());
    }

    @Test
    @DisplayName("buscarPorId: retorna ProdutoDetalheDTO com categorias e quantidade")
    void buscarPorId_retornaDetalhe() {
        when(service.buscarPorId(1L)).thenReturn(Dados.memoria(1L, "249.90", 5));

        Response response = resource.buscarPorId(1L);

        ProdutoDetalheDTO corpo = assertInstanceOf(ProdutoDetalheDTO.class, response.getEntity());
        assertEquals(new BigDecimal("249.90"), corpo.preco());
        assertEquals(List.of("Desktop"), corpo.categorias());
        assertEquals(5, corpo.quantidadeDisponivel());
        assertEquals("EUA", corpo.paisOrigem());
    }

    @Test
    @DisplayName("buscarPorId: produto inexistente propaga 404")
    void buscarPorId_inexistente() {
        when(service.buscarPorId(9L)).thenThrow(new NotFoundException());
        assertThrows(NotFoundException.class, () -> resource.buscarPorId(9L));
    }

    @Test
    @DisplayName("DTOs do e-commerce não expõem fornecedor nem dados internos do estoque")
    void dtosNaoExpoemDadosInternos() {
        for (Class<?> dto : List.of(ProdutoResumoDTO.class, ProdutoDetalheDTO.class)) {
            Set<String> campos = Arrays.stream(dto.getRecordComponents()).map(c -> c.getName())
                    .collect(Collectors.toSet());
            assertFalse(campos.contains("fornecedor") || campos.contains("fornecedorId"), dto.getSimpleName());
            assertFalse(campos.contains("localizacao") || campos.contains("quantidadeMinima"), dto.getSimpleName());
            assertFalse(campos.contains("estoqueId"), dto.getSimpleName());
        }
    }
}
