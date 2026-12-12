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

import br.unitins.tp1.dto.CategoriaDTO;
import br.unitins.tp1.dto.CategoriaResponseDTO;
import br.unitins.tp1.exception.BusinessValidationException;
import br.unitins.tp1.model.Categoria;
import br.unitins.tp1.service.CategoriaService;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

class CategoriaResourceTest {

    private CategoriaResource resource;
    private CategoriaService service;

    @BeforeEach
    void setUp() {
        service = mock(CategoriaService.class);
        resource = new CategoriaResource();
        resource.service = service;
    }

    private Categoria categoria(Long id, String nome, String descricao) {
        Categoria categoria = new Categoria();
        categoria.setId(id);
        categoria.setNome(nome);
        categoria.setDescricao(descricao);
        return categoria;
    }

    @Test
    @DisplayName("listar: retorna 200 com todas as categorias")
    void listar_retorna200() {
        when(service.findAll()).thenReturn(List.of(categoria(1L, "Desktop", "PC"), categoria(2L, "Gamer", "Alta")));

        Response response = resource.listar();

        assertEquals(200, response.getStatus());
        assertEquals(2, ((List<?>) response.getEntity()).size());
    }

    @Test
    @DisplayName("buscarPorId: categoria existente retorna 200")
    void buscarPorId_existente_retorna200() {
        when(service.findById(1L)).thenReturn(categoria(1L, "Desktop", "PC"));

        Response response = resource.buscarPorId(1L);

        assertEquals(200, response.getStatus());
        CategoriaResponseDTO corpo = assertInstanceOf(CategoriaResponseDTO.class, response.getEntity());
        assertEquals("Desktop", corpo.nome());
    }

    @Test
    @DisplayName("buscarPorId: categoria inexistente propaga NotFound (404)")
    void buscarPorId_inexistente_propagaNotFound() {
        when(service.findById(99L)).thenThrow(new NotFoundException("Categoria não encontrada"));

        assertThrows(NotFoundException.class, () -> resource.buscarPorId(99L));
    }

    @Test
    @DisplayName("inserir: dados válidos retornam 201 e enviam os campos ao service")
    void inserir_dadosValidos_retorna201() {
        when(service.create(any(Categoria.class))).thenAnswer(invocation -> {
            Categoria criada = invocation.getArgument(0);
            criada.setId(3L);
            return criada;
        });

        Response response = resource.inserir(new CategoriaDTO("Notebook", "Memórias SODIMM"));

        assertEquals(201, response.getStatus());
        CategoriaResponseDTO corpo = assertInstanceOf(CategoriaResponseDTO.class, response.getEntity());
        assertEquals(3L, corpo.id().longValue());

        ArgumentCaptor<Categoria> captor = ArgumentCaptor.forClass(Categoria.class);
        verify(service).create(captor.capture());
        assertEquals("Notebook", captor.getValue().getNome());
        assertEquals("Memórias SODIMM", captor.getValue().getDescricao());
    }

    @Test
    @DisplayName("inserir: nome de categoria já existente propaga conflito (409)")
    void inserir_nomeDuplicado_propagaConflito() {
        when(service.create(any(Categoria.class)))
                .thenThrow(new BusinessValidationException(Response.Status.CONFLICT,
                        "Já existe uma categoria com este nome"));

        BusinessValidationException erro = assertThrows(BusinessValidationException.class,
                () -> resource.inserir(new CategoriaDTO("Desktop", "PC")));

        assertEquals(Response.Status.CONFLICT, erro.getStatus());
    }

    @Test
    @DisplayName("atualizar: retorna 204 e chama update com o id da URL")
    void atualizar_retorna204() {
        Response response = resource.atualizar(2L, new CategoriaDTO("Gamer", "Alta performance"));

        assertEquals(204, response.getStatus());
        ArgumentCaptor<Categoria> captor = ArgumentCaptor.forClass(Categoria.class);
        verify(service).update(eq(2L), captor.capture());
        assertEquals("Gamer", captor.getValue().getNome());
    }

    @Test
    @DisplayName("atualizar: categoria inexistente propaga NotFound (404)")
    void atualizar_inexistente_propagaNotFound() {
        doThrow(new NotFoundException("Categoria não encontrada")).when(service).update(eq(99L), any(Categoria.class));

        assertThrows(NotFoundException.class, () -> resource.atualizar(99L, new CategoriaDTO("Gamer", "x")));
    }

    @Test
    @DisplayName("atualizar: nome usado por outra categoria propaga conflito (409)")
    void atualizar_nomeDeOutra_propagaConflito() {
        doThrow(new BusinessValidationException(Response.Status.CONFLICT, "Já existe uma categoria com este nome"))
                .when(service).update(eq(2L), any(Categoria.class));

        assertThrows(BusinessValidationException.class,
                () -> resource.atualizar(2L, new CategoriaDTO("Desktop", "PC")));
    }

    @Test
    @DisplayName("excluir: retorna 204")
    void excluir_retorna204() {
        Response response = resource.excluir(1L);

        assertEquals(204, response.getStatus());
        verify(service).delete(1L);
    }

    @Test
    @DisplayName("excluir: categoria usada por memórias propaga conflito (409)")
    void excluir_categoriaEmUso_propagaConflito() {
        doThrow(new BusinessValidationException(Response.Status.CONFLICT, "Categoria possui memórias vinculadas"))
                .when(service).delete(1L);

        BusinessValidationException erro = assertThrows(BusinessValidationException.class,
                () -> resource.excluir(1L));

        assertEquals(Response.Status.CONFLICT, erro.getStatus());
    }

    @Test
    @DisplayName("excluir: categoria inexistente propaga NotFound (404)")
    void excluir_inexistente_propagaNotFound() {
        doThrow(new NotFoundException("Categoria não encontrada")).when(service).delete(99L);

        assertThrows(NotFoundException.class, () -> resource.excluir(99L));
    }
}
