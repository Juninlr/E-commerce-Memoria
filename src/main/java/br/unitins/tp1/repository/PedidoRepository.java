package br.unitins.tp1.repository;

import java.util.List;

import br.unitins.tp1.model.Pedido;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class PedidoRepository implements PanacheRepository<Pedido> {

    /** Histórico do usuário, do pedido mais recente para o mais antigo. */
    public List<Pedido> findByUsuario(Long usuarioId) {
        return list("usuario.id", Sort.descending("dataHora", "id"), usuarioId);
    }

    /** Só encontra o pedido se ele pertencer ao usuário informado. */
    public Pedido findByIdAndUsuario(Long id, Long usuarioId) {
        return find("id = ?1 and usuario.id = ?2", id, usuarioId).firstResult();
    }
}
