package br.unitins.tp1.service;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import br.unitins.tp1.dto.CompraDTO;
import br.unitins.tp1.dto.ItemCompraDTO;
import br.unitins.tp1.exception.BusinessValidationException;
import br.unitins.tp1.model.Endereco;
import br.unitins.tp1.model.EnderecoEntrega;
import br.unitins.tp1.model.Estoque;
import br.unitins.tp1.model.ItemPedido;
import br.unitins.tp1.model.Memoria;
import br.unitins.tp1.model.Pedido;
import br.unitins.tp1.model.StatusPedido;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.repository.EnderecoRepository;
import br.unitins.tp1.repository.EstoqueRepository;
import br.unitins.tp1.repository.MemoriaRepository;
import br.unitins.tp1.repository.PedidoRepository;
import br.unitins.tp1.repository.UsuarioRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.LockModeType;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

@ApplicationScoped
public class PedidoServiceImpl implements PedidoService {

    @Inject
    PedidoRepository repository;

    @Inject
    UsuarioRepository usuarioRepository;

    @Inject
    EnderecoRepository enderecoRepository;

    @Inject
    MemoriaRepository memoriaRepository;

    @Inject
    EstoqueRepository estoqueRepository;

    @Override
    @Transactional
    public Pedido comprar(Long usuarioId, CompraDTO dto) {
        Usuario usuario = usuarioRepository.findById(usuarioId);
        if (usuario == null) {
            throw new NotFoundException("Usuário não encontrado");
        }
        // o endereço precisa ser do próprio comprador
        Endereco endereco = enderecoRepository.findByIdAndUsuario(dto.enderecoId(), usuarioId);
        if (endereco == null) {
            throw new NotFoundException("Endereço de entrega não encontrado");
        }

        Pedido pedido = new Pedido();
        pedido.setUsuario(usuario);
        pedido.setDataHora(LocalDateTime.now());
        pedido.setStatus(StatusPedido.AGUARDANDO_PAGAMENTO);
        pedido.setFormaPagamento(dto.formaPagamento());
        pedido.setEnderecoEntrega(EnderecoEntrega.copiar(endereco));

        Set<Long> produtosInformados = new HashSet<>();
        for (ItemCompraDTO itemDTO : dto.itens()) {
            if (!produtosInformados.add(itemDTO.produtoId())) {
                throw new BadRequestException("O produto " + itemDTO.produtoId()
                        + " aparece mais de uma vez; informe a quantidade total em um único item");
            }
            pedido.adicionarItem(criarItem(itemDTO));
        }

        pedido.setValorTotal(pedido.calcularTotal());
        repository.persist(pedido);
        return pedido;
    }

    private ItemPedido criarItem(ItemCompraDTO itemDTO) {
        Memoria memoria = memoriaRepository.findById(itemDTO.produtoId());
        if (memoria == null) {
            throw new NotFoundException("Produto não encontrado: " + itemDTO.produtoId());
        }
        // lock pessimista: duas compras simultâneas não vendem o mesmo estoque
        Estoque estoque = estoqueRepository.findById(memoria.getEstoque().getId(), LockModeType.PESSIMISTIC_WRITE);
        String nome = memoria.getNomeComercial();
        if (estoque == null || estoque.getQuantidade() < itemDTO.quantidade()) {
            int disponivel = estoque == null ? 0 : estoque.getQuantidade();
            throw new BusinessValidationException(Response.Status.CONFLICT,
                    "A quantidade que você deseja comprar está fora de estoque: " + nome
                            + " (disponível: " + disponivel + ")");
        }
        estoque.setQuantidade(estoque.getQuantidade() - itemDTO.quantidade());

        ItemPedido item = new ItemPedido();
        item.setMemoria(memoria);
        item.setNomeProduto(nome);
        item.setQuantidade(itemDTO.quantidade());
        item.setPrecoUnitario(memoria.getPreco());
        return item;
    }

    @Override
    public List<Pedido> historico(Long usuarioId) {
        return repository.findByUsuario(usuarioId);
    }

    @Override
    public Pedido buscar(Long usuarioId, Long pedidoId) {
        // pedido de outro usuário é tratado como inexistente (404)
        Pedido pedido = repository.findByIdAndUsuario(pedidoId, usuarioId);
        if (pedido == null) {
            throw new NotFoundException("Pedido não encontrado");
        }
        return pedido;
    }
}
