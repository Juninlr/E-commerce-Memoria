package br.unitins.tp1.resource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import br.unitins.tp1.Dados;
import br.unitins.tp1.Validacao;
import br.unitins.tp1.dto.CadastroCompletoDTO;
import br.unitins.tp1.dto.CadastroSimplesDTO;
import br.unitins.tp1.dto.EnderecoDTO;
import br.unitins.tp1.dto.UsuarioResponseDTO;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.service.UsuarioService;
import jakarta.annotation.security.PermitAll;
import jakarta.ws.rs.core.Response;

class CadastroResourceTest {

    private CadastroResource resource;
    private UsuarioService service;

    @BeforeEach
    void setUp() {
        service = mock(UsuarioService.class);
        resource = new CadastroResource();
        resource.service = service;
    }

    @Test
    @DisplayName("cadastro é público")
    void cadastroPublico() {
        assertNotNull(CadastroResource.class.getAnnotation(PermitAll.class));
    }

    @Test
    @DisplayName("cadastrarSimples: retorna 201 com os dados da conta, sem a senha")
    void cadastrarSimples_201() {
        when(service.cadastrarSimples(any())).thenReturn(Dados.cliente(7L));

        Response response = resource.cadastrarSimples(
                new CadastroSimplesDTO("Cliente 7", "cliente7@email.com", "cliente7", "segredo123"));

        assertEquals(201, response.getStatus());
        UsuarioResponseDTO corpo = assertInstanceOf(UsuarioResponseDTO.class, response.getEntity());
        assertEquals(7L, corpo.id());
        assertFalse(Arrays.stream(UsuarioResponseDTO.class.getRecordComponents())
                .anyMatch(c -> c.getName().equals("senha")));
    }

    @Test
    @DisplayName("cadastrarCompleto: retorna 201")
    void cadastrarCompleto_201() {
        Usuario usuario = Dados.cliente(8L);
        Dados.endereco(1L, usuario);
        when(service.cadastrarCompleto(any())).thenReturn(usuario);

        Response response = resource.cadastrarCompleto(new CadastroCompletoDTO("Cliente 8", "c8@email.com",
                "cliente8", "segredo123", "12345678901", "63999998888",
                new EnderecoDTO("77000000", "Rua 1", "10", null, "Centro", "Palmas", "TO")));

        assertEquals(201, response.getStatus());
    }

    @Test
    @DisplayName("validação: cadastro simples rejeita e-mail inválido, login curto e senha curta")
    void validacao_simples() {
        Set<String> invalidos = Validacao.camposInvalidos(new CadastroSimplesDTO("", "nao-e-email", "ab", "123"));
        assertEquals(Set.of("nome", "email", "login", "senha"), invalidos);
        assertTrue(Validacao.camposInvalidos(
                new CadastroSimplesDTO("Maria", "maria@email.com", "maria", "segredo123")).isEmpty());
    }

    @Test
    @DisplayName("validação: cadastro completo exige CPF, telefone e endereço válidos")
    void validacao_completo() {
        Set<String> invalidos = Validacao.camposInvalidos(new CadastroCompletoDTO("Maria", "maria@email.com",
                "maria", "segredo123", "123", "abc",
                new EnderecoDTO("7700", "Rua 1", "10", null, "Centro", "Palmas", "TOC")));
        assertEquals(Set.of("cpf", "telefone", "endereco.cep", "endereco.uf"), invalidos);

        assertTrue(Validacao.camposInvalidos(new CadastroCompletoDTO("Maria", "maria@email.com", "maria",
                "segredo123", "12345678901", "63999998888", null)).contains("endereco"));
    }

    @Test
    @DisplayName("toString dos DTOs de cadastro não expõe a senha")
    void dtoNaoExpoeSenha() {
        assertFalse(new CadastroSimplesDTO("M", "m@e.com", "maria", "segredo123").toString().contains("segredo123"));
    }
}
