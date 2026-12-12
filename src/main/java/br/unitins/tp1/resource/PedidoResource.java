package br.unitins.tp1.resource;

import java.net.URI;

import org.jboss.logging.Logger;

import br.unitins.tp1.dto.CompraDTO;
import br.unitins.tp1.dto.PedidoResponseDTO;
import br.unitins.tp1.dto.PedidoResumoDTO;
import br.unitins.tp1.exception.BusinessValidationException;
import br.unitins.tp1.model.Pedido;
import br.unitins.tp1.service.PedidoService;
import br.unitins.tp1.service.UsuarioLogadoService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/** Compras do cliente autenticado (identificado pelo token). */
@Path("/pedidos")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RolesAllowed({ "CLIENTE", "ADM" })
public class PedidoResource {

    private static final Logger LOG = Logger.getLogger(PedidoResource.class);

    @Inject
    PedidoService service;

    @Inject
    UsuarioLogadoService usuarioLogado;

    /** Histórico de compras do usuário do token, do mais recente para o mais antigo. */
    @GET
    public Response historico() {
        Long usuarioId = usuarioLogado.getId();
        LOG.debugf("Consulta do histórico de compras: usuario id=%d", usuarioId);
        return Response.ok(service.historico(usuarioId).stream().map(PedidoResumoDTO::fromEntity).toList()).build();
    }

    @GET
    @Path("/{id}")
    public Response buscar(@PathParam("id") Long id) {
        Long usuarioId = usuarioLogado.getId();
        LOG.debugf("Consulta do pedido id=%d: usuario id=%d", id, usuarioId);
        return Response.ok(PedidoResponseDTO.fromEntity(service.buscar(usuarioId, id))).build();
    }

    @POST
    public Response comprar(@NotNull(message = Mensagens.CORPO_OBRIGATORIO) @Valid CompraDTO dto) {
        Long usuarioId = usuarioLogado.getId();
        LOG.infof("Compra iniciada: usuario id=%d, itens=%d, forma de pagamento=%s",
                usuarioId, dto.itens().size(), dto.formaPagamento());
        Pedido pedido;
        try {
            pedido = service.comprar(usuarioId, dto);
        } catch (BusinessValidationException e) {
            LOG.warnf("Compra recusada: usuario id=%d, motivo=%s", usuarioId, e.getMessage());
            throw e;
        }
        LOG.infof("Pedido id=%d criado: usuario id=%d, total=%s", pedido.getId(), usuarioId, pedido.getValorTotal());
        return Response.created(URI.create("/pedidos/" + pedido.getId()))
                .entity(PedidoResponseDTO.fromEntity(pedido)).build();
    }
}
