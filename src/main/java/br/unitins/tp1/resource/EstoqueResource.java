package br.unitins.tp1.resource;

import br.unitins.tp1.dto.EstoqueDTO;
import br.unitins.tp1.dto.EstoqueResponseDTO;
import br.unitins.tp1.model.Estoque;
import br.unitins.tp1.service.EstoqueService;
import org.jboss.logging.Logger;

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

@RolesAllowed("ADM")
@Path ("/estoques")
@Produces (MediaType.APPLICATION_JSON)
@Consumes (MediaType.APPLICATION_JSON)
public class EstoqueResource {

    private static final Logger LOG = Logger.getLogger(EstoqueResource.class);

    @Inject 
    EstoqueService service;

    @GET
    public Response listar() {
        LOG.debug("Listagem: Estoque");
        return Response.ok(service.findAll().stream()
                .map(EstoqueResponseDTO::fromEntity)
                .toList()).build();
    }

    @GET
    @Path("/{id}")
    public Response buscarPorId(@PathParam("id") Long id) {
        LOG.debugf("Consulta: Estoque id=%d", id);
        return Response.ok(EstoqueResponseDTO.fromEntity(service.findById(id))).build();
    }

    @POST
    public Response inserir(@NotNull(message = Mensagens.CORPO_OBRIGATORIO) @Valid EstoqueDTO dto) {
        Estoque estoque = new Estoque();
        preencherEstoque(estoque, dto);
        Estoque criado = service.create(estoque);
        LOG.infof("Estoque cadastrado: id=%d", criado.getId());
        return Response.status(Response.Status.CREATED)
                .entity(EstoqueResponseDTO.fromEntity(criado))
                .build();
    }

    @PUT
    @Path("/{id}")
    public Response atualizar(@PathParam("id") Long id, @NotNull(message = Mensagens.CORPO_OBRIGATORIO) @Valid EstoqueDTO dto) {
        Estoque estoque = new Estoque();
        preencherEstoque(estoque, dto);
        service.update(id, estoque);
        LOG.infof("Estoque atualizado: id=%d", id);
        return Response.noContent().build();
    }

    @DELETE
    @Path("/{id}")
    public Response excluir(@PathParam("id") Long id) {
        Recusas.semRetorno(LOG, "Exclusão de Estoque id=" + id, () -> service.delete(id));
        LOG.infof("Estoque excluído: id=%d", id);
        return Response.noContent().build();
    }

    private void preencherEstoque(Estoque estoque, EstoqueDTO dto) {
        estoque.setQuantidade(dto.quantidade());
        estoque.setQuantidadeMinima(dto.quantidadeMinima());
        estoque.setLocalizacao(dto.localizacao());
    }
}
