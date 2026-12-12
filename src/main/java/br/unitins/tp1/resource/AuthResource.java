package br.unitins.tp1.resource;

import org.jboss.logging.Logger;

import br.unitins.tp1.dto.EsqueciSenhaDTO;
import br.unitins.tp1.dto.LoginDTO;
import br.unitins.tp1.dto.MensagemDTO;
import br.unitins.tp1.dto.RedefinirSenhaDTO;
import br.unitins.tp1.dto.TokenResponseDTO;
import br.unitins.tp1.exception.BusinessValidationException;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.service.AuthService;
import br.unitins.tp1.service.JwtService;
import br.unitins.tp1.service.RecuperacaoSenhaService;
import jakarta.annotation.security.PermitAll;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/auth")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@PermitAll
public class AuthResource {

    private static final Logger LOG = Logger.getLogger(AuthResource.class);

    @Inject
    AuthService authService;

    @Inject
    JwtService jwtService;

    @Inject
    RecuperacaoSenhaService recuperacaoSenhaService;

    /** Login único para administradores e clientes; o perfil vai no token (claim groups). */
    @POST
    @Path("/login")
    public Response login(@NotNull(message = Mensagens.CORPO_OBRIGATORIO) @Valid LoginDTO dto) {
        // o texto digitado não é registrado: pode ser um e-mail ou uma senha no campo errado
        LOG.info("Tentativa de login recebida");
        Usuario usuario;
        try {
            usuario = authService.autenticar(dto.login(), dto.senha());
        } catch (BusinessValidationException e) {
            LOG.warn("Login recusado: credenciais inválidas");
            throw e;
        }
        String token = jwtService.gerarToken(usuario);
        LOG.infof("Login realizado: usuario id=%d, perfil=%s", usuario.getId(), usuario.getPerfil());
        return Response.ok(TokenResponseDTO.of(token, jwtService.getDuracaoSegundos(), usuario)).build();
    }

    /** Sempre responde 202 com a mesma mensagem, exista ou não o e-mail. */
    @POST
    @Path("/esqueci-senha")
    public Response esqueciSenha(@NotNull(message = Mensagens.CORPO_OBRIGATORIO) @Valid EsqueciSenhaDTO dto) {
        // o e-mail não é registrado no log (dado pessoal e permitiria descobrir quem é cliente)
        LOG.info("Solicitação de recuperação de senha recebida");
        recuperacaoSenhaService.solicitar(dto.email());
        return Response.accepted(new MensagemDTO(
                "Se o e-mail estiver cadastrado, você receberá as instruções para redefinir a senha.")).build();
    }

    @POST
    @Path("/redefinir-senha")
    public Response redefinirSenha(@NotNull(message = Mensagens.CORPO_OBRIGATORIO) @Valid RedefinirSenhaDTO dto) {
        try {
            recuperacaoSenhaService.redefinir(dto.token(), dto.novaSenha());
        } catch (BusinessValidationException e) {
            LOG.warn("Redefinição de senha recusada: token inválido ou expirado");
            throw e;
        }
        LOG.info("Senha redefinida por token de recuperação");
        return Response.noContent().build();
    }
}
