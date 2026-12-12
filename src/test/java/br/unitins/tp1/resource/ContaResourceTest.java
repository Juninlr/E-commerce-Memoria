package br.unitins.tp1.resource;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import br.unitins.tp1.Dados;
import br.unitins.tp1.dto.AlterarSenhaDTO;
import br.unitins.tp1.dto.AtualizarUsuarioDTO;
import br.unitins.tp1.dto.UsuarioResponseDTO;
import br.unitins.tp1.exception.BusinessValidationException;
import br.unitins.tp1.service.UsuarioLogadoService;
import br.unitins.tp1.service.UsuarioService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.ws.rs.core.Response;

class ContaResourceTest {

    private ContaResource resource;
    private UsuarioService service;
    private UsuarioLogadoService usuarioLogado;

    @BeforeEach
    void setUp() {
        service = mock(UsuarioService.class);
        usuarioLogado = mock(UsuarioLogadoService.class);
        when(usuarioLogado.getId()).thenReturn(5L);
        resource = new ContaResource();
        resource.service = service;
        resource.usuarioLogado = usuarioLogado;
    }

    @Test
    @DisplayName("conta exige token de CLIENTE ou ADM")
    void exigeJwt() {
        assertArrayEquals(new String[] { "CLIENTE", "ADM" },
                ContaResource.class.getAnnotation(RolesAllowed.class).value());
    }

    @Test
    @DisplayName("meusDados: usa o id do token")
    void meusDados_usaIdDoToken() {
        when(service.findById(5L)).thenReturn(Dados.cliente(5L));

        Response response = resource.meusDados();

        assertEquals(200, response.getStatus());
        assertEquals(5L, assertInstanceOf(UsuarioResponseDTO.class, response.getEntity()).id());
    }

    @Test
    @DisplayName("atualizar: altera os dados do usuário do token")
    void atualizar_usaIdDoToken() {
        AtualizarUsuarioDTO dto = new AtualizarUsuarioDTO("Novo", "novo@e.com", null, null);
        when(service.atualizarDados(5L, dto)).thenReturn(Dados.cliente(5L));

        assertEquals(200, resource.atualizar(dto).getStatus());
        verify(service).atualizarDados(5L, dto);
    }

    @Test
    @DisplayName("alterarSenha: retorna 204 para o usuário do token")
    void alterarSenha_204() {
        AlterarSenhaDTO dto = new AlterarSenhaDTO("a", "novaSenha");

        assertEquals(204, resource.alterarSenha(dto).getStatus());
        verify(service).alterarSenha(5L, dto);
    }

    @Test
    @DisplayName("sem token válido: 401 e o service não é chamado")
    void semToken_401() {
        when(usuarioLogado.getId())
                .thenThrow(new BusinessValidationException(Response.Status.UNAUTHORIZED, "Autenticação obrigatória"));

        assertThrows(BusinessValidationException.class, () -> resource.meusDados());
        verify(service, never()).findById(any());
        verify(service, never()).alterarSenha(eq(5L), any());
    }

    @Test
    @DisplayName("AlterarSenhaDTO.toString não expõe senhas")
    void dtoSenhaMascarado() {
        String texto = new AlterarSenhaDTO("antiga123", "nova123").toString();
        assertFalse(texto.contains("antiga123") || texto.contains("nova123"));
    }
}
