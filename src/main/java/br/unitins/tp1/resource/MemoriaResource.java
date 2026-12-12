package br.unitins.tp1.resource;

import java.util.ArrayList;
import java.util.stream.Collectors;

import br.unitins.tp1.dto.MemoriaDTO;
import br.unitins.tp1.dto.MemoriaResponseDTO;
import br.unitins.tp1.model.Memoria;
import br.unitins.tp1.service.CategoriaService;
import br.unitins.tp1.service.EstoqueService;
import br.unitins.tp1.service.FabricanteService;
import br.unitins.tp1.service.FornecedorService;
import br.unitins.tp1.service.MemoriaService;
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
@Path("/memorias")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class MemoriaResource {

    private static final Logger LOG = Logger.getLogger(MemoriaResource.class);

    @Inject
    MemoriaService service;
    @Inject
    FornecedorService fornecedorService;
    @Inject
    FabricanteService fabricanteService;
    @Inject 
    EstoqueService estoqueService;
    @Inject 
    CategoriaService categoriaService;

    @GET
    public Response listar() {
        LOG.debug("Listagem: Memória");
        return Response.ok(service.findAll().stream()
        .map(MemoriaResponseDTO::fromEntity)
        .toList()).build();
    }

    @GET
    @Path("/{id}")
    public Response buscarPorId(@PathParam("id") Long id) {
        LOG.debugf("Consulta: Memória id=%d", id);
        return Response.ok(MemoriaResponseDTO.fromEntity(service.findById(id))).build();
    }

    @GET
    @Path("/fabricante/{fabricante}")
    public Response buscarPorFabricante(@PathParam("fabricante") String fabricante) {
        LOG.debugf("Busca de memórias por fabricante: %s", fabricante);
        return Response.ok(service.findByFabricante(fabricante).stream().map
        (MemoriaResponseDTO::fromEntity).toList()).build();
    }

    @GET
    @Path("/modelo/{modelo}")
    public Response buscarPorModelo(@PathParam("modelo") String modelo) {
        LOG.debugf("Busca de memórias por modelo: %s", modelo);
        return Response.ok(service.findByModelo(modelo).stream().map(MemoriaResponseDTO::fromEntity).toList()).build();
    }

    @GET
    @Path("/gigas/{gigas}")
    public Response buscarPorGigas(@PathParam("gigas") String gigas) {
        LOG.debugf("Busca de memórias por gigas: %s", gigas);
        return Response.ok(service.findByGigas(gigas).stream().map(MemoriaResponseDTO::fromEntity).toList()).build();
    }

    @GET
    @Path("/velocidade/{velocidade}")
    public Response buscarPorVelocidade(@PathParam("velocidade") String velocidade) {
        LOG.debugf("Busca de memórias por velocidade: %s", velocidade);
        return Response.ok(service.findByVelocidade(velocidade).stream().map(MemoriaResponseDTO::fromEntity).toList()).build();
    }

    @POST
    public Response inserir(@NotNull(message = Mensagens.CORPO_OBRIGATORIO) @Valid MemoriaDTO dto) {
        Memoria criada = Recusas.comRetorno(LOG, "Cadastro de Memória", () -> service.create(montar(dto)));
        LOG.infof("Memória cadastrada: id=%d", criada.getId());
        return Response.status(Response.Status.CREATED)
                .entity(MemoriaResponseDTO.fromEntity(criada))
                .build();
    } 

    @PUT
    @Path("/{id}")
    public Response atualizar(@PathParam("id") Long id, @NotNull(message = Mensagens.CORPO_OBRIGATORIO) @Valid MemoriaDTO dto) {
        Recusas.semRetorno(LOG, "Atualização de Memória id=" + id, () -> service.update(id, montar(dto)));
        LOG.infof("Memória atualizada: id=%d", id);
        return Response.noContent().build();
    } 

    @DELETE
    @Path("/{id}")
    public Response excluir(@PathParam("id") Long id) {
        Recusas.semRetorno(LOG, "Exclusão de Memória id=" + id, () -> service.delete(id));
        LOG.infof("Memória excluída: id=%d", id);
        return Response.noContent().build();
    }

    private Memoria montar(MemoriaDTO dto) {
        Memoria memoria = new Memoria();
        memoria.setModelo(dto.modelo());
        memoria.setGigas(dto.gigas());
        memoria.setVelocidade(dto.velocidade());
        memoria.setPreco(dto.preco());
        memoria.setFornecedor(fornecedorService.findById(dto.fornecedorId()));
        memoria.setFabricante(fabricanteService.findById(dto.fabricanteId()));
        memoria.setEstoque(estoqueService.findById(dto.estoqueId()));
        memoria.setCategorias(dto.categoriaIds().stream()
            .map(categoriaService::findById)
            .collect(Collectors.toCollection(ArrayList::new)));
        return memoria;
    }

}
