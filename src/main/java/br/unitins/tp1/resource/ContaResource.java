package br.unitins.tp1.resource;

import org.jboss.logging.Logger;

import br.unitins.tp1.dto.AlterarSenhaDTO;
import br.unitins.tp1.dto.AtualizarUsuarioDTO;
import br.unitins.tp1.dto.UsuarioResponseDTO;
import br.unitins.tp1.exception.BusinessValidationException;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.service.UsuarioLogadoService;
import br.unitins.tp1.service.UsuarioService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/** Conta do usuário autenticado: o usuário é sempre o do token, nunca um id informado na requisição. */
@Path("/conta")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RolesAllowed({ "CLIENTE", "ADM" })
public class ContaResource {

    private static final Logger LOG = Logger.getLogger(ContaResource.class);

    @Inject
    UsuarioService service;

    @Inject
    UsuarioLogadoService usuarioLogado;

    @GET
    public Response meusDados() {
        Long id = usuarioLogado.getId();
        LOG.debugf("Consulta dos dados da conta: usuario id=%d", id);
        return Response.ok(UsuarioResponseDTO.fromEntity(service.findById(id))).build();
    }

    @PUT
    public Response atualizar(@NotNull(message = Mensagens.CORPO_OBRIGATORIO) @Valid AtualizarUsuarioDTO dto) {
        Long id = usuarioLogado.getId();
        LOG.infof("Atualização dos dados da conta: usuario id=%d", id);
        Usuario usuario;
        try {
            usuario = service.atualizarDados(id, dto);
        } catch (BusinessValidationException e) {
            LOG.warnf("Atualização da conta recusada: usuario id=%d, motivo=%s", id, e.getMessage());
            throw e;
        }
        return Response.ok(UsuarioResponseDTO.fromEntity(usuario)).build();
    }

    @PATCH
    @Path("/senha")
    public Response alterarSenha(@NotNull(message = Mensagens.CORPO_OBRIGATORIO) @Valid AlterarSenhaDTO dto) {
        Long id = usuarioLogado.getId();
        LOG.infof("Alteração de senha solicitada: usuario id=%d", id);
        try {
            service.alterarSenha(id, dto);
        } catch (BusinessValidationException e) {
            LOG.warnf("Alteração de senha recusada: usuario id=%d, motivo=%s", id, e.getMessage());
            throw e;
        }
        LOG.infof("Senha alterada: usuario id=%d", id);
        return Response.noContent().build();
    }
}
