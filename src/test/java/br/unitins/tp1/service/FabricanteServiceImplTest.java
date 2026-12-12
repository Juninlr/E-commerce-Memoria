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
import br.unitins.tp1.model.Fabricante;
import br.unitins.tp1.repository.FabricanteRepository;
import br.unitins.tp1.repository.MemoriaRepository;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

class FabricanteServiceImplTest {

    private FabricanteServiceImpl service;
    private FabricanteRepository fabricanteRepository;
    private MemoriaRepository memoriaRepository;

    @BeforeEach
    void setUp() {
        fabricanteRepository = mock(FabricanteRepository.class);
        memoriaRepository = mock(MemoriaRepository.class);

        service = new FabricanteServiceImpl();
        service.fabricanteRepository = fabricanteRepository;
        service.memoriaRepository = memoriaRepository;
    }

    private Fabricante fabricante(Long id, String nome, String cnpj) {
        Fabricante fabricante = new Fabricante();
        fabricante.setId(id);
        fabricante.setNome(nome);
        fabricante.setCnpj(cnpj);
        fabricante.setTelefone("11977777777");
        fabricante.setEmail("contato@empresa.com");
        fabricante.setPaisOrigem("EUA");
        fabricante.setSite("https://www.empresa.com");
        return fabricante;
    }

    // ---------- create ----------

    @Test
    @DisplayName("create: fabricante com CNPJ novo é persistido e devolvido")
    void create_cnpjNovo_persiste() {
        Fabricante novo = fabricante(null, "Kingston", "45678901234567");

        assertSame(novo, service.create(novo));
        verify(fabricanteRepository).persist(novo);
    }

    @Test
    @DisplayName("create: CNPJ já cadastrado lança conflito (409) e não persiste")
    void create_cnpjDuplicado_lancaConflito() {
        when(fabricanteRepository.count("cnpj", "45678901234567")).thenReturn(1L);

        BusinessValidationException erro = assertThrows(BusinessValidationException.class,
                () -> service.create(fabricante(null, "Kingston", "45678901234567")));

        assertEquals(Response.Status.CONFLICT, erro.getStatus());
        assertEquals("Já existe um fabricante com este CNPJ", erro.getMessage());
        verify(fabricanteRepository, never()).persist(any(Fabricante.class));
    }

    // ---------- update ----------

    @Test
    @DisplayName("update: copia todos os campos para o fabricante persistido")
    void update_atualizaCampos() {
        Fabricante persistido = fabricante(1L, "Antigo", "11111111111111");
        when(fabricanteRepository.findById(1L)).thenReturn(persistido);

        Fabricante novo = fabricante(null, "Corsair", "22222222222222");
        novo.setPaisOrigem("Japão");
        novo.setSite("https://www.corsair.com");
        service.update(1L, novo);

        assertEquals("Corsair", persistido.getNome());
        assertEquals("22222222222222", persistido.getCnpj());
        assertEquals("Japão", persistido.getPaisOrigem());
        assertEquals("https://www.corsair.com", persistido.getSite());
    }

    @Test
    @DisplayName("update: fabricante inexistente lança NotFound (404)")
    void update_inexistente_lancaNotFound() {
        when(fabricanteRepository.findById(99L)).thenReturn(null);

        assertThrows(NotFoundException.class,
                () -> service.update(99L, fabricante(null, "Corsair", "22222222222222")));
    }

    @Test
    @DisplayName("update: CNPJ de outro fabricante lança conflito (409) e não altera")
    void update_cnpjDeOutro_lancaConflito() {
        Fabricante persistido = fabricante(1L, "Antigo", "11111111111111");
        when(fabricanteRepository.findById(1L)).thenReturn(persistido);
        when(fabricanteRepository.count("cnpj = ?1 and id <> ?2", "22222222222222", 1L)).thenReturn(1L);

        assertThrows(BusinessValidationException.class,
                () -> service.update(1L, fabricante(null, "Corsair", "22222222222222")));

        assertEquals("11111111111111", persistido.getCnpj());
    }

    // ---------- delete ----------

    @Test
    @DisplayName("delete: fabricante com memórias lança conflito (409) com a mensagem do fabricante")
    void delete_fabricanteEmUso_lancaConflito() {
        when(memoriaRepository.count("fabricante.id", 1L)).thenReturn(2L);

        BusinessValidationException erro = assertThrows(BusinessValidationException.class,
                () -> service.delete(1L));

        assertEquals(Response.Status.CONFLICT, erro.getStatus());
        assertEquals("Fabricante possui memórias vinculadas", erro.getMessage());
        verify(fabricanteRepository, never()).deleteById(any());
    }

    @Test
    @DisplayName("delete: fabricante inexistente lança NotFound (404)")
    void delete_inexistente_lancaNotFound() {
        when(fabricanteRepository.deleteById(99L)).thenReturn(false);

        assertThrows(NotFoundException.class, () -> service.delete(99L));
    }

    @Test
    @DisplayName("delete: fabricante sem memórias é excluído")
    void delete_semMemorias_exclui() {
        when(fabricanteRepository.deleteById(1L)).thenReturn(true);

        service.delete(1L);

        verify(fabricanteRepository).deleteById(1L);
    }

    // ---------- consultas ----------

    @Test
    @DisplayName("findById: devolve o fabricante existente")
    void findById_existente() {
        Fabricante fabricante = fabricante(1L, "Kingston", "45678901234567");
        when(fabricanteRepository.findById(1L)).thenReturn(fabricante);

        assertSame(fabricante, service.findById(1L));
    }

    @Test
    @DisplayName("findById: inexistente lança NotFound (404)")
    void findById_inexistente_lancaNotFound() {
        when(fabricanteRepository.findById(99L)).thenReturn(null);

        assertThrows(NotFoundException.class, () -> service.findById(99L));
    }

    @Test
    @DisplayName("findAll: devolve todos os fabricantes")
    void findAll_devolveLista() {
        when(fabricanteRepository.listAll()).thenReturn(List.of(
                fabricante(1L, "Kingston", "45678901234567"), fabricante(2L, "Corsair", "56789012345678")));

        assertEquals(2, service.findAll().size());
    }
}
