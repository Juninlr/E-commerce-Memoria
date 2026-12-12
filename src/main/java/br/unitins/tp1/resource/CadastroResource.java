package br.unitins.tp1.resource;

import org.jboss.logging.Logger;

import br.unitins.tp1.dto.CadastroCompletoDTO;
import br.unitins.tp1.dto.CadastroSimplesDTO;
import br.unitins.tp1.dto.UsuarioResponseDTO;
import br.unitins.tp1.exception.BusinessValidationException;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.service.UsuarioService;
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

/** Cadastro público de clientes do e-commerce. */
@Path("/cadastro")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@PermitAll
public class CadastroResource {

    private static final Logger LOG = Logger.getLogger(CadastroResource.class);

    @Inject
    UsuarioService service;

    @POST
    @Path("/simples")
    public Response cadastrarSimples(@NotNull(message = Mensagens.CORPO_OBRIGATORIO) @Valid CadastroSimplesDTO dto) {
        LOG.info("Cadastro simples solicitado");
        Usuario usuario;
        try {
            usuario = service.cadastrarSimples(dto);
        } catch (BusinessValidationException e) {
            LOG.warnf("Cadastro simples recusado: motivo=%s", e.getMessage());
            throw e;
        }
        LOG.infof("Cliente cadastrado (simples): id=%d", usuario.getId());
        return Response.status(Response.Status.CREATED).entity(UsuarioResponseDTO.fromEntity(usuario)).build();
    }

    @POST
    @Path("/completo")
    public Response cadastrarCompleto(@NotNull(message = Mensagens.CORPO_OBRIGATORIO) @Valid CadastroCompletoDTO dto) {
        LOG.info("Cadastro completo solicitado");
        Usuario usuario;
        try {
            usuario = service.cadastrarCompleto(dto);
        } catch (BusinessValidationException e) {
            LOG.warnf("Cadastro completo recusado: motivo=%s", e.getMessage());
            throw e;
        }
        LOG.infof("Cliente cadastrado (completo): id=%d, enderecos=%d", usuario.getId(), usuario.getEnderecos().size());
        return Response.status(Response.Status.CREATED).entity(UsuarioResponseDTO.fromEntity(usuario)).build();
    }
}
