package br.unitins.tp1.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import br.unitins.tp1.Dados;
import br.unitins.tp1.dto.FiltroProdutoDTO;
import br.unitins.tp1.model.Memoria;
import br.unitins.tp1.repository.MemoriaRepository;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;

class ProdutoServiceImplTest {

    private ProdutoServiceImpl service;
    private MemoriaRepository repository;

    @BeforeEach
    void setUp() {
        repository = mock(MemoriaRepository.class);
        service = new ProdutoServiceImpl();
        service.repository = repository;
    }

    private FiltroProdutoDTO filtro(BigDecimal min, BigDecimal max, int pagina, int tamanho) {
        return new FiltroProdutoDTO("ddr4", 1L, min, max, pagina, tamanho);
    }

    @Test
    @DisplayName("buscar: filtros válidos são repassados ao repositório")
    void buscar_valido() {
        FiltroProdutoDTO filtro = filtro(new BigDecimal("100"), new BigDecimal("300"), 0, 12);
        List<Memoria> resultado = List.of(Dados.memoria(1L, "249.90", 5));
        when(repository.buscarCatalogo(filtro)).thenReturn(resultado);

        assertSame(resultado, service.buscar(filtro));
    }

    @Test
    @DisplayName("buscar: preço mínimo maior que o máximo retorna 400")
    void buscar_faixaPrecoInvalida() {
        assertThrows(BadRequestException.class,
                () -> service.buscar(filtro(new BigDecimal("500"), new BigDecimal("100"), 0, 12)));
        verify(repository, never()).buscarCatalogo(any());
    }

    @Test
    @DisplayName("buscar: página negativa ou tamanho fora de 1..50 retornam 400")
    void buscar_paginacaoInvalida() {
        assertThrows(BadRequestException.class, () -> service.buscar(filtro(null, null, -1, 12)));
        assertThrows(BadRequestException.class, () -> service.buscar(filtro(null, null, 0, 0)));
        assertThrows(BadRequestException.class, () -> service.buscar(filtro(null, null, 0, 51)));
    }

    @Test
    @DisplayName("buscarPorId: produto inexistente retorna 404")
    void buscarPorId_inexistente() {
        when(repository.findById(9L)).thenReturn(null);
        assertThrows(NotFoundException.class, () -> service.buscarPorId(9L));
    }

    @Test
    @DisplayName("buscarPorId: produto existente é retornado")
    void buscarPorId_existente() {
        Memoria memoria = Dados.memoria(1L, "249.90", 5);
        when(repository.findById(1L)).thenReturn(memoria);
        assertEquals(1L, service.buscarPorId(1L).getId());
    }
}
