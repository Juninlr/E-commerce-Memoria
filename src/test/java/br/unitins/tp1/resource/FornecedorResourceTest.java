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

import br.unitins.tp1.dto.FornecedorDTO;
import br.unitins.tp1.dto.FornecedorResponseDTO;
import br.unitins.tp1.exception.BusinessValidationException;
import br.unitins.tp1.model.Fornecedor;
import br.unitins.tp1.service.FornecedorService;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

class FornecedorResourceTest {

    private FornecedorResource resource;
    private FornecedorService service;

    @BeforeEach
    void setUp() {
        service = mock(FornecedorService.class);
        resource = new FornecedorResource();
        resource.service = service;
    }

    private FornecedorDTO dto() {
        return new FornecedorDTO("Kabum", "12345678901234", "11999999999", "kabum@example.com", 7);
    }

    private Fornecedor fornecedor(Long id) {
        Fornecedor fornecedor = new Fornecedor();
        fornecedor.setId(id);
        fornecedor.setNome("Kabum");
        fornecedor.setCnpj("12345678901234");
        fornecedor.setTelefone("11999999999");
        fornecedor.setEmail("kabum@example.com");
        fornecedor.setPrazoEntrega(7);
        return fornecedor;
    }

    @Test
    @DisplayName("listar: retorna 200 com todos os fornecedores")
    void listar_retorna200() {
        when(service.findAll()).thenReturn(List.of(fornecedor(1L), fornecedor(2L)));

        Response response = resource.listar();

        assertEquals(200, response.getStatus());
        assertEquals(2, ((List<?>) response.getEntity()).size());
    }

    @Test
    @DisplayName("buscarPorId: fornecedor existente retorna 200 com o prazo de entrega")
    void buscarPorId_existente_retorna200() {
        when(service.findById(1L)).thenReturn(fornecedor(1L));

        Response response = resource.buscarPorId(1L);

        assertEquals(200, response.getStatus());
        FornecedorResponseDTO corpo = assertInstanceOf(FornecedorResponseDTO.class, response.getEntity());
        assertEquals("Kabum", corpo.nome());
        assertEquals(7, corpo.prazoEntrega().intValue());
    }

    @Test
    @DisplayName("buscarPorId: fornecedor inexistente propaga NotFound (404)")
    void buscarPorId_inexistente_propagaNotFound() {
        when(service.findById(99L)).thenThrow(new NotFoundException("Fornecedor não encontrado"));

        assertThrows(NotFoundException.class, () -> resource.buscarPorId(99L));
    }

    @Test
    @DisplayName("inserir: dados válidos retornam 201 e enviam todos os campos ao service")
    void inserir_dadosValidos_retorna201() {
        when(service.create(any(Fornecedor.class))).thenAnswer(invocation -> {
            Fornecedor criado = invocation.getArgument(0);
            criado.setId(9L);
            return criado;
        });

        Response response = resource.inserir(dto());

        assertEquals(201, response.getStatus());
        FornecedorResponseDTO corpo = assertInstanceOf(FornecedorResponseDTO.class, response.getEntity());
        assertEquals(9L, corpo.id().longValue());

        ArgumentCaptor<Fornecedor> captor = ArgumentCaptor.forClass(Fornecedor.class);
        verify(service).create(captor.capture());
        Fornecedor enviado = captor.getValue();
        assertEquals("Kabum", enviado.getNome());
        assertEquals("12345678901234", enviado.getCnpj());
        assertEquals("11999999999", enviado.getTelefone());
        assertEquals("kabum@example.com", enviado.getEmail());
        assertEquals(7, enviado.getPrazoEntrega().intValue());
    }

    @Test
    @DisplayName("inserir: CNPJ já cadastrado propaga conflito (409)")
    void inserir_cnpjDuplicado_propagaConflito() {
        when(service.create(any(Fornecedor.class)))
                .thenThrow(new BusinessValidationException(Response.Status.CONFLICT,
                        "Já existe um fornecedor com este CNPJ"));

        BusinessValidationException erro = assertThrows(BusinessValidationException.class,
                () -> resource.inserir(dto()));

        assertEquals(Response.Status.CONFLICT, erro.getStatus());
    }

    @Test
    @DisplayName("atualizar: retorna 204 e chama update com o id da URL")
    void atualizar_retorna204() {
        Response response = resource.atualizar(2L, dto());

        assertEquals(204, response.getStatus());
        verify(service).update(eq(2L), any(Fornecedor.class));
    }

    @Test
    @DisplayName("atualizar: fornecedor inexistente propaga NotFound (404)")
    void atualizar_inexistente_propagaNotFound() {
        doThrow(new NotFoundException("Fornecedor não encontrado")).when(service).update(eq(99L), any(Fornecedor.class));

        assertThrows(NotFoundException.class, () -> resource.atualizar(99L, dto()));
    }

    @Test
    @DisplayName("atualizar: CNPJ de outro fornecedor propaga conflito (409)")
    void atualizar_cnpjDeOutro_propagaConflito() {
        doThrow(new BusinessValidationException(Response.Status.CONFLICT, "Já existe um fornecedor com este CNPJ"))
                .when(service).update(eq(2L), any(Fornecedor.class));

        assertThrows(BusinessValidationException.class, () -> resource.atualizar(2L, dto()));
    }

    @Test
    @DisplayName("excluir: retorna 204")
    void excluir_retorna204() {
        Response response = resource.excluir(1L);

        assertEquals(204, response.getStatus());
        verify(service).delete(1L);
    }

    @Test
    @DisplayName("excluir: fornecedor com memórias propaga conflito (409)")
    void excluir_fornecedorEmUso_propagaConflito() {
        doThrow(new BusinessValidationException(Response.Status.CONFLICT, "Fornecedor possui memórias vinculadas"))
                .when(service).delete(1L);

        BusinessValidationException erro = assertThrows(BusinessValidationException.class,
                () -> resource.excluir(1L));

        assertEquals(Response.Status.CONFLICT, erro.getStatus());
    }

    @Test
    @DisplayName("excluir: fornecedor inexistente propaga NotFound (404)")
    void excluir_inexistente_propagaNotFound() {
        doThrow(new NotFoundException("Fornecedor não encontrado")).when(service).delete(99L);

        assertThrows(NotFoundException.class, () -> resource.excluir(99L));
    }
}
