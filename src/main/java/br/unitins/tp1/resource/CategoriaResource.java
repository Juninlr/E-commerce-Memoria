package br.unitins.tp1.resource;

import br.unitins.tp1.dto.CategoriaDTO;
import br.unitins.tp1.dto.CategoriaResponseDTO;
import br.unitins.tp1.model.Categoria;
import br.unitins.tp1.service.CategoriaService;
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
@Path("/categorias")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CategoriaResource {

    private static final Logger LOG = Logger.getLogger(CategoriaResource.class);

    @Inject
    CategoriaService service;

    @GET
    public Response listar() {
        LOG.debug("Listagem: Categoria");
        return Response.ok(service.findAll().stream()
                .map(CategoriaResponseDTO::fromEntity)
                .toList()).build();
    }

    @GET
    @Path("/{id}")
    public Response buscarPorId(@PathParam("id") Long id) {
        LOG.debugf("Consulta: Categoria id=%d", id);
        return Response.ok(CategoriaResponseDTO.fromEntity(service.findById(id))).build();
    }

    @POST
    public Response inserir(@NotNull(message = Mensagens.CORPO_OBRIGATORIO) @Valid CategoriaDTO dto) {
        Categoria categoria = new Categoria();
        preencherCategoria(categoria, dto);
        Categoria criada = Recusas.comRetorno(LOG, "Cadastro de Categoria", () -> service.create(categoria));
        LOG.infof("Categoria cadastrada: id=%d", criada.getId());
        return Response.status(Response.Status.CREATED)
                .entity(CategoriaResponseDTO.fromEntity(criada))
                .build();
    }

    @PUT
    @Path("/{id}")
    public Response atualizar(@PathParam("id") Long id, @NotNull(message = Mensagens.CORPO_OBRIGATORIO) @Valid CategoriaDTO dto) {
        Categoria categoria = new Categoria();
        preencherCategoria(categoria, dto);
        Recusas.semRetorno(LOG, "Atualização de Categoria id=" + id, () -> service.update(id, categoria));
        LOG.infof("Categoria atualizada: id=%d", id);
        return Response.noContent().build();
    }

    @DELETE
    @Path("/{id}")
    public Response excluir(@PathParam("id") Long id) {
        Recusas.semRetorno(LOG, "Exclusão de Categoria id=" + id, () -> service.delete(id));
        LOG.infof("Categoria excluída: id=%d", id);
        return Response.noContent().build();
    }

    private void preencherCategoria(Categoria categoria, CategoriaDTO dto) {
        categoria.setNome(dto.nome());
        categoria.setDescricao(dto.descricao());
    }
}
