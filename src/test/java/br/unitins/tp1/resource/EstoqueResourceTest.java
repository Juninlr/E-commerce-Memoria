package br.unitins.tp1.resource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import br.unitins.tp1.dto.EstoqueDTO;
import br.unitins.tp1.dto.EstoqueResponseDTO;
import br.unitins.tp1.exception.BusinessValidationException;
import br.unitins.tp1.model.Estoque;
import br.unitins.tp1.service.EstoqueService;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

class EstoqueResourceTest {

    private EstoqueResource resource;
    private EstoqueService service;

    @BeforeEach
    void setUp() {
        service = mock(EstoqueService.class);
        resource = new EstoqueResource();
        resource.service = service;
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
    @DisplayName("listar: retorna 200 com todos os estoques")
    void listar_retorna200() {
        when(service.findAll()).thenReturn(List.of(estoque(1L, 50, 10, "A1"), estoque(2L, 30, 5, "A2")));

        Response response = resource.listar();

        assertEquals(200, response.getStatus());
        assertEquals(2, ((List<?>) response.getEntity()).size());
    }

    @Test
    @DisplayName("buscarPorId: estoque existente retorna 200")
    void buscarPorId_existente_retorna200() {
        when(service.findById(1L)).thenReturn(estoque(1L, 50, 10, "Prateleira A1"));

        Response response = resource.buscarPorId(1L);

        assertEquals(200, response.getStatus());
        EstoqueResponseDTO corpo = assertInstanceOf(EstoqueResponseDTO.class, response.getEntity());
        assertEquals(50, corpo.quantidade().intValue());
        assertEquals("Prateleira A1", corpo.localizacao());
    }

    @Test
    @DisplayName("buscarPorId: estoque inexistente propaga NotFound (404)")
    void buscarPorId_inexistente_propagaNotFound() {
        when(service.findById(99L)).thenThrow(new NotFoundException("Estoque não encontrado"));

        assertThrows(NotFoundException.class, () -> resource.buscarPorId(99L));
    }

    @Test
    @DisplayName("inserir: dados válidos retornam 201 e enviam os campos ao service")
    void inserir_dadosValidos_retorna201() {
        when(service.create(any(Estoque.class))).thenAnswer(invocation -> {
            Estoque criado = invocation.getArgument(0);
            criado.setId(5L);
            return criado;
        });

        Response response = resource.inserir(new EstoqueDTO(40, 10, "Prateleira C1"));

        assertEquals(201, response.getStatus());
        EstoqueResponseDTO corpo = assertInstanceOf(EstoqueResponseDTO.class, response.getEntity());
        assertEquals(5L, corpo.id().longValue());

        ArgumentCaptor<Estoque> captor = ArgumentCaptor.forClass(Estoque.class);
        verify(service).create(captor.capture());
        assertEquals(40, captor.getValue().getQuantidade().intValue());
        assertEquals(10, captor.getValue().getQuantidadeMinima().intValue());
        assertEquals("Prateleira C1", captor.getValue().getLocalizacao());
    }

    @Test
    @DisplayName("atualizar: retorna 204 e chama update com o id da URL")
    void atualizar_retorna204() {
        Response response = resource.atualizar(2L, new EstoqueDTO(20, 5, "B2"));

        assertEquals(204, response.getStatus());
        ArgumentCaptor<Estoque> captor = ArgumentCaptor.forClass(Estoque.class);
        verify(service).update(eq(2L), captor.capture());
        assertEquals("B2", captor.getValue().getLocalizacao());
    }

    @Test
    @DisplayName("atualizar: estoque inexistente propaga NotFound (404)")
    void atualizar_inexistente_propagaNotFound() {
        doThrow(new NotFoundException("Estoque não encontrado")).when(service).update(eq(99L), any(Estoque.class));

        assertThrows(NotFoundException.class, () -> resource.atualizar(99L, new EstoqueDTO(1, 1, "X")));
    }

    @Test
    @DisplayName("excluir: retorna 204")
    void excluir_retorna204() {
        Response response = resource.excluir(1L);

        assertEquals(204, response.getStatus());
        verify(service).delete(1L);
    }

    @Test
    @DisplayName("excluir: estoque vinculado a uma memória propaga conflito (409)")
    void excluir_estoqueEmUso_propagaConflito() {
        doThrow(new BusinessValidationException(Response.Status.CONFLICT, "Estoque está vinculado a uma memória"))
                .when(service).delete(1L);

        BusinessValidationException erro = assertThrows(BusinessValidationException.class,
                () -> resource.excluir(1L));

        assertEquals(Response.Status.CONFLICT, erro.getStatus());
    }

    @Test
    @DisplayName("excluir: estoque inexistente propaga NotFound (404)")
    void excluir_inexistente_propagaNotFound() {
        doThrow(new NotFoundException("Estoque não encontrado")).when(service).delete(99L);

        assertThrows(NotFoundException.class, () -> resource.excluir(99L));
    }
}
