package br.unitins.tp1.resource;

import br.unitins.tp1.dto.FabricanteDTO;
import br.unitins.tp1.dto.FabricanteResponseDTO;
import br.unitins.tp1.model.Fabricante;
import br.unitins.tp1.service.FabricanteService;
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
@Path ("/fabricantes")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class FabricanteResource {

    private static final Logger LOG = Logger.getLogger(FabricanteResource.class);

    @Inject 
    FabricanteService service;

    @GET
    public Response listar() {
        LOG.debug("Listagem: Fabricante");
        return Response.ok(service.findAll().stream()
                .map(FabricanteResponseDTO::fromEntity)
                .toList()).build();
    }

    @GET
    @Path("/{id}")
    public Response buscarPorId(@PathParam("id") Long id) {
        LOG.debugf("Consulta: Fabricante id=%d", id);
        return Response.ok(FabricanteResponseDTO.fromEntity(service.findById(id))).build();
    }

    @POST
    public Response inserir(@NotNull(message = Mensagens.CORPO_OBRIGATORIO) @Valid FabricanteDTO dto) {
        Fabricante fabricante = new Fabricante();
        preencherFabricante(fabricante, dto);
        Fabricante criado = Recusas.comRetorno(LOG, "Cadastro de Fabricante", () -> service.create(fabricante));
        LOG.infof("Fabricante cadastrado: id=%d", criado.getId());
        return Response.status(Response.Status.CREATED)
                .entity(FabricanteResponseDTO.fromEntity(criado))
                .build();
    }

    @PUT
    @Path("/{id}")
    public Response atualizar(@PathParam("id") Long id, @NotNull(message = Mensagens.CORPO_OBRIGATORIO) @Valid FabricanteDTO dto) {
        Fabricante fabricante = new Fabricante();
        preencherFabricante(fabricante, dto);
        Recusas.semRetorno(LOG, "Atualização de Fabricante id=" + id, () -> service.update(id, fabricante));
        LOG.infof("Fabricante atualizado: id=%d", id);
        return Response.noContent().build();
    }

    @DELETE
    @Path("/{id}")
    public Response excluir(@PathParam("id") Long id) {
        Recusas.semRetorno(LOG, "Exclusão de Fabricante id=" + id, () -> service.delete(id));
        LOG.infof("Fabricante excluído: id=%d", id);
        return Response.noContent().build();
    }

    private void preencherFabricante(Fabricante fabricante, FabricanteDTO dto) {
        fabricante.setNome(dto.nome());
        fabricante.setCnpj(dto.cnpj());
        fabricante.setTelefone(dto.telefone());
        fabricante.setEmail(dto.email());
        fabricante.setPaisOrigem(dto.paisOrigem());
        fabricante.setSite(dto.site());
    }
}
