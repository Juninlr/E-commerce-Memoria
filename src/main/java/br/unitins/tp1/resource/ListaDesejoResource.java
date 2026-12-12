package br.unitins.tp1.resource;

import java.util.List;

import org.jboss.logging.Logger;

import br.unitins.tp1.dto.ProdutoResumoDTO;
import br.unitins.tp1.model.Memoria;
import br.unitins.tp1.service.ListaDesejoService;
import br.unitins.tp1.service.UsuarioLogadoService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/** Lista de desejos do cliente autenticado. */
@Path("/conta/lista-desejos")
@Produces(MediaType.APPLICATION_JSON)
@RolesAllowed({ "CLIENTE", "ADM" })
public class ListaDesejoResource {

    private static final Logger LOG = Logger.getLogger(ListaDesejoResource.class);

    @Inject
    ListaDesejoService service;

    @Inject
    UsuarioLogadoService usuarioLogado;

    @GET
    public Response listar() {
        Long usuarioId = usuarioLogado.getId();
        LOG.debugf("Consulta da lista de desejos: usuario id=%d", usuarioId);
        return Response.ok(dto(service.listar(usuarioId))).build();
    }

    /** PUT porque a operação é idempotente: o produto fica na lista uma única vez. */
    @PUT
    @Path("/{produtoId}")
    public Response adicionar(@PathParam("produtoId") Long produtoId) {
        Long usuarioId = usuarioLogado.getId();
        List<Memoria> lista = service.adicionar(usuarioId, produtoId);
        LOG.infof("Produto id=%d adicionado à lista de desejos: usuario id=%d", produtoId, usuarioId);
        return Response.ok(dto(lista)).build();
    }

    @DELETE
    @Path("/{produtoId}")
    public Response remover(@PathParam("produtoId") Long produtoId) {
        Long usuarioId = usuarioLogado.getId();
        List<Memoria> lista = service.remover(usuarioId, produtoId);
        LOG.infof("Produto id=%d removido da lista de desejos: usuario id=%d", produtoId, usuarioId);
        return Response.ok(dto(lista)).build();
    }

    private List<ProdutoResumoDTO> dto(List<Memoria> lista) {
        return lista.stream().map(ProdutoResumoDTO::fromEntity).toList();
    }
}
