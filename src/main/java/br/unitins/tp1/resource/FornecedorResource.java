package br.unitins.tp1.resource;

import br.unitins.tp1.dto.FornecedorDTO;
import br.unitins.tp1.dto.FornecedorResponseDTO;
import br.unitins.tp1.model.Fornecedor;
import br.unitins.tp1.service.FornecedorService;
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
@Path("/fornecedores")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class FornecedorResource {

    private static final Logger LOG = Logger.getLogger(FornecedorResource.class);

    @Inject
    FornecedorService service;

    @GET
    public Response listar() {
        LOG.debug("Listagem: Fornecedor");
        return Response.ok(service.findAll().stream()
                .map(FornecedorResponseDTO::fromEntity)
                .toList()).build();
    }

    @GET
    @Path("/{id}")
    public Response buscarPorId(@PathParam("id") Long id) {
        LOG.debugf("Consulta: Fornecedor id=%d", id);
        return Response.ok(FornecedorResponseDTO.fromEntity(service.findById(id))).build();
    }

    @POST
    public Response inserir(@NotNull(message = Mensagens.CORPO_OBRIGATORIO) @Valid FornecedorDTO dto) {
        Fornecedor fornecedor = new Fornecedor();
        preencherFornecedor(fornecedor, dto);
        Fornecedor criado = Recusas.comRetorno(LOG, "Cadastro de Fornecedor", () -> service.create(fornecedor));
        LOG.infof("Fornecedor cadastrado: id=%d", criado.getId());
        return Response.status(Response.Status.CREATED)
                .entity(FornecedorResponseDTO.fromEntity(criado))
                .build();
    }

    @PUT
    @Path("/{id}")
    public Response atualizar(@PathParam("id") Long id, @NotNull(message = Mensagens.CORPO_OBRIGATORIO) @Valid FornecedorDTO dto) {
        Fornecedor fornecedor = new Fornecedor();
        preencherFornecedor(fornecedor, dto);
        Recusas.semRetorno(LOG, "Atualização de Fornecedor id=" + id, () -> service.update(id, fornecedor));
        LOG.infof("Fornecedor atualizado: id=%d", id);
        return Response.noContent().build();
    }

    @DELETE
    @Path("/{id}")
    public Response excluir(@PathParam("id") Long id) {
        Recusas.semRetorno(LOG, "Exclusão de Fornecedor id=" + id, () -> service.delete(id));
        LOG.infof("Fornecedor excluído: id=%d", id);
        return Response.noContent().build();
    }

    private void preencherFornecedor(Fornecedor fornecedor, FornecedorDTO dto) {
        fornecedor.setNome(dto.nome());
        fornecedor.setCnpj(dto.cnpj());
        fornecedor.setTelefone(dto.telefone());
        fornecedor.setEmail(dto.email());
        fornecedor.setPrazoEntrega(dto.prazoEntrega());
    }
}