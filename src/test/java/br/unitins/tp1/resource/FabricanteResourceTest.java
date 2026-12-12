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

import br.unitins.tp1.dto.FabricanteDTO;
import br.unitins.tp1.dto.FabricanteResponseDTO;
import br.unitins.tp1.exception.BusinessValidationException;
import br.unitins.tp1.model.Fabricante;
import br.unitins.tp1.service.FabricanteService;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

class FabricanteResourceTest {

    private FabricanteResource resource;
    private FabricanteService service;

    @BeforeEach
    void setUp() {
        service = mock(FabricanteService.class);
        resource = new FabricanteResource();
        resource.service = service;
    }

    private FabricanteDTO dto() {
        return new FabricanteDTO("Kingston", "45678901234567", "11977777777", "kingston@example.com", "EUA",
                "https://www.kingston.com");
    }

    private Fabricante fabricante(Long id) {
        Fabricante fabricante = new Fabricante();
        fabricante.setId(id);
        fabricante.setNome("Kingston");
        fabricante.setCnpj("45678901234567");
        fabricante.setTelefone("11977777777");
        fabricante.setEmail("kingston@example.com");
        fabricante.setPaisOrigem("EUA");
        fabricante.setSite("https://www.kingston.com");
        return fabricante;
    }

    @Test
    @DisplayName("listar: retorna 200 com todos os fabricantes")
    void listar_retorna200() {
        when(service.findAll()).thenReturn(List.of(fabricante(1L), fabricante(2L)));

        Response response = resource.listar();

        assertEquals(200, response.getStatus());
        assertEquals(2, ((List<?>) response.getEntity()).size());
    }

    @Test
    @DisplayName("buscarPorId: fabricante existente retorna 200")
    void buscarPorId_existente_retorna200() {
        when(service.findById(1L)).thenReturn(fabricante(1L));

        Response response = resource.buscarPorId(1L);

        assertEquals(200, response.getStatus());
        FabricanteResponseDTO corpo = assertInstanceOf(FabricanteResponseDTO.class, response.getEntity());
        assertEquals("Kingston", corpo.nome());
        assertEquals("EUA", corpo.paisOrigem());
    }

    @Test
    @DisplayName("buscarPorId: fabricante inexistente propaga NotFound (404)")
    void buscarPorId_inexistente_propagaNotFound() {
        when(service.findById(99L)).thenThrow(new NotFoundException("Fabricante não encontrado"));

        assertThrows(NotFoundException.class, () -> resource.buscarPorId(99L));
    }

    @Test
    @DisplayName("inserir: dados válidos retornam 201 e enviam todos os campos ao service")
    void inserir_dadosValidos_retorna201() {
        when(service.create(any(Fabricante.class))).thenAnswer(invocation -> {
            Fabricante criado = invocation.getArgument(0);
            criado.setId(7L);
            return criado;
        });

        Response response = resource.inserir(dto());

        assertEquals(201, response.getStatus());
        FabricanteResponseDTO corpo = assertInstanceOf(FabricanteResponseDTO.class, response.getEntity());
        assertEquals(7L, corpo.id().longValue());

        ArgumentCaptor<Fabricante> captor = ArgumentCaptor.forClass(Fabricante.class);
        verify(service).create(captor.capture());
        Fabricante enviado = captor.getValue();
        assertEquals("Kingston", enviado.getNome());
        assertEquals("45678901234567", enviado.getCnpj());
        assertEquals("11977777777", enviado.getTelefone());
        assertEquals("kingston@example.com", enviado.getEmail());
        assertEquals("EUA", enviado.getPaisOrigem());
        assertEquals("https://www.kingston.com", enviado.getSite());
    }

    @Test
    @DisplayName("inserir: CNPJ já cadastrado propaga conflito (409)")
    void inserir_cnpjDuplicado_propagaConflito() {
        when(service.create(any(Fabricante.class)))
                .thenThrow(new BusinessValidationException(Response.Status.CONFLICT,
                        "Já existe um fabricante com este CNPJ"));

        BusinessValidationException erro = assertThrows(BusinessValidationException.class,
                () -> resource.inserir(dto()));

        assertEquals(Response.Status.CONFLICT, erro.getStatus());
    }

    @Test
    @DisplayName("atualizar: retorna 204 e chama update com o id da URL")
    void atualizar_retorna204() {
        Response response = resource.atualizar(2L, dto());

        assertEquals(204, response.getStatus());
        verify(service).update(eq(2L), any(Fabricante.class));
    }

    @Test
    @DisplayName("atualizar: fabricante inexistente propaga NotFound (404)")
    void atualizar_inexistente_propagaNotFound() {
        doThrow(new NotFoundException("Fabricante não encontrado")).when(service).update(eq(99L), any(Fabricante.class));

        assertThrows(NotFoundException.class, () -> resource.atualizar(99L, dto()));
    }

    @Test
    @DisplayName("atualizar: CNPJ de outro fabricante propaga conflito (409)")
    void atualizar_cnpjDeOutro_propagaConflito() {
        doThrow(new BusinessValidationException(Response.Status.CONFLICT, "Já existe um fabricante com este CNPJ"))
                .when(service).update(eq(2L), any(Fabricante.class));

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
    @DisplayName("excluir: fabricante com memórias propaga conflito (409)")
    void excluir_fabricanteEmUso_propagaConflito() {
        doThrow(new BusinessValidationException(Response.Status.CONFLICT, "Fabricante possui memórias vinculadas"))
                .when(service).delete(1L);

        BusinessValidationException erro = assertThrows(BusinessValidationException.class,
                () -> resource.excluir(1L));

        assertEquals(Response.Status.CONFLICT, erro.getStatus());
    }

    @Test
    @DisplayName("excluir: fabricante inexistente propaga NotFound (404)")
    void excluir_inexistente_propagaNotFound() {
        doThrow(new NotFoundException("Fabricante não encontrado")).when(service).delete(99L);

        assertThrows(NotFoundException.class, () -> resource.excluir(99L));
    }
}
