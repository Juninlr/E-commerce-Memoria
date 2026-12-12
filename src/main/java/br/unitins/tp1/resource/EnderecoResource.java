package br.unitins.tp1.resource;

import java.net.URI;

import org.jboss.logging.Logger;

import br.unitins.tp1.dto.EnderecoDTO;
import br.unitins.tp1.dto.EnderecoResponseDTO;
import br.unitins.tp1.model.Endereco;
import br.unitins.tp1.service.EnderecoService;
import br.unitins.tp1.service.UsuarioLogadoService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/** Endereços do cliente autenticado (identificado pelo token). */
@Path("/conta/enderecos")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RolesAllowed({ "CLIENTE", "ADM" })
public class EnderecoResource {

    private static final Logger LOG = Logger.getLogger(EnderecoResource.class);

    @Inject
    EnderecoService service;

    @Inject
    UsuarioLogadoService usuarioLogado;

    @GET
    public Response listar() {
        Long usuarioId = usuarioLogado.getId();
        LOG.debugf("Listagem de endereços: usuario id=%d", usuarioId);
        return Response.ok(service.listar(usuarioId).stream().map(EnderecoResponseDTO::fromEntity).toList()).build();
    }

    @GET
    @Path("/{id}")
    public Response buscar(@PathParam("id") Long id) {
        Long usuarioId = usuarioLogado.getId();
        LOG.debugf("Consulta de endereço id=%d: usuario id=%d", id, usuarioId);
        return Response.ok(EnderecoResponseDTO.fromEntity(service.buscar(usuarioId, id))).build();
    }

    @POST
    public Response adicionar(@NotNull(message = Mensagens.CORPO_OBRIGATORIO) @Valid EnderecoDTO dto) {
        Long usuarioId = usuarioLogado.getId();
        Endereco endereco = service.adicionar(usuarioId, dto);
        LOG.infof("Endereço id=%d cadastrado: usuario id=%d", endereco.getId(), usuarioId);
        return Response.created(URI.create("/conta/enderecos/" + endereco.getId()))
                .entity(EnderecoResponseDTO.fromEntity(endereco)).build();
    }

    @PUT
    @Path("/{id}")
    public Response atualizar(@PathParam("id") Long id, @NotNull(message = Mensagens.CORPO_OBRIGATORIO) @Valid EnderecoDTO dto) {
        Long usuarioId = usuarioLogado.getId();
        Endereco endereco = service.atualizar(usuarioId, id, dto);
        LOG.infof("Endereço id=%d atualizado: usuario id=%d", id, usuarioId);
        return Response.ok(EnderecoResponseDTO.fromEntity(endereco)).build();
    }

    @DELETE
    @Path("/{id}")
    public Response remover(@PathParam("id") Long id) {
        Long usuarioId = usuarioLogado.getId();
        service.remover(usuarioId, id);
        LOG.infof("Endereço id=%d removido: usuario id=%d", id, usuarioId);
        return Response.noContent().build();
    }
}
