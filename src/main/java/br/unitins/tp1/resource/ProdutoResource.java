package br.unitins.tp1.resource;

import java.math.BigDecimal;

import org.jboss.logging.Logger;

import br.unitins.tp1.dto.FiltroProdutoDTO;
import br.unitins.tp1.dto.ProdutoDetalheDTO;
import br.unitins.tp1.dto.ProdutoResumoDTO;
import br.unitins.tp1.service.ProdutoService;
import jakarta.annotation.security.PermitAll;
import jakarta.inject.Inject;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/** Vitrine pública do e-commerce (não exige login). */
@Path("/produtos")
@Produces(MediaType.APPLICATION_JSON)
@PermitAll
public class ProdutoResource {

    private static final Logger LOG = Logger.getLogger(ProdutoResource.class);

    @Inject
    ProdutoService service;

    @GET
    public Response buscar(
            @QueryParam("termo") String termo,
            @QueryParam("categoriaId") Long categoriaId,
            @QueryParam("precoMin") BigDecimal precoMin,
            @QueryParam("precoMax") BigDecimal precoMax,
            @QueryParam("pagina") @DefaultValue("0") int pagina,
            @QueryParam("tamanho") @DefaultValue("12") int tamanho) {
        LOG.debugf("Busca de produtos: termo=%s, categoriaId=%s, precoMin=%s, precoMax=%s, pagina=%d, tamanho=%d",
                termo, categoriaId, precoMin, precoMax, pagina, tamanho);
        var produtos = service.buscar(new FiltroProdutoDTO(termo, categoriaId, precoMin, precoMax, pagina, tamanho))
                .stream()
                .map(ProdutoResumoDTO::fromEntity)
                .toList();
        LOG.debugf("Busca de produtos retornou %d itens", produtos.size());
        return Response.ok(produtos).build();
    }

    @GET
    @Path("/{id}")
    public Response buscarPorId(@PathParam("id") Long id) {
        LOG.debugf("Detalhe do produto id=%d", id);
        return Response.ok(ProdutoDetalheDTO.fromEntity(service.buscarPorId(id))).build();
    }
}
