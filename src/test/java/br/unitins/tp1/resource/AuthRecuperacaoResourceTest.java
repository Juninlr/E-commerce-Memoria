package br.unitins.tp1.resource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import br.unitins.tp1.dto.EsqueciSenhaDTO;
import br.unitins.tp1.dto.MensagemDTO;
import br.unitins.tp1.dto.RedefinirSenhaDTO;
import br.unitins.tp1.exception.BusinessValidationException;
import br.unitins.tp1.service.RecuperacaoSenhaService;
import jakarta.ws.rs.core.Response;

class AuthRecuperacaoResourceTest {

    private AuthResource resource;
    private RecuperacaoSenhaService service;

    @BeforeEach
    void setUp() {
        service = mock(RecuperacaoSenhaService.class);
        resource = new AuthResource();
        resource.recuperacaoSenhaService = service;
    }

    @Test
    @DisplayName("esqueciSenha: responde 202 com a mesma mensagem, exista ou não o e-mail")
    void esqueciSenha_202() {
        Response r1 = resource.esqueciSenha(new EsqueciSenhaDTO("cliente@email.com"));
        Response r2 = resource.esqueciSenha(new EsqueciSenhaDTO("ninguem@email.com"));

        assertEquals(202, r1.getStatus());
        assertEquals(assertInstanceOf(MensagemDTO.class, r1.getEntity()), r2.getEntity());
        verify(service).solicitar("cliente@email.com");
    }

    @Test
    @DisplayName("redefinirSenha: token válido retorna 204")
    void redefinir_204() {
        assertEquals(204, resource.redefinirSenha(new RedefinirSenhaDTO("tok", "senhaNova1")).getStatus());
        verify(service).redefinir("tok", "senhaNova1");
    }

    @Test
    @DisplayName("redefinirSenha: token inválido propaga 400")
    void redefinir_400() {
        doThrow(new BusinessValidationException(Response.Status.BAD_REQUEST, "Token inválido ou expirado"))
                .when(service).redefinir("x", "senhaNova1");
        assertThrows(BusinessValidationException.class,
                () -> resource.redefinirSenha(new RedefinirSenhaDTO("x", "senhaNova1")));
    }

    @Test
    @DisplayName("RedefinirSenhaDTO.toString não expõe token nem senha")
    void dtoMascarado() {
        String texto = new RedefinirSenhaDTO("meu-token", "senhaNova1").toString();
        assertFalse(texto.contains("meu-token") || texto.contains("senhaNova1"));
    }
}
