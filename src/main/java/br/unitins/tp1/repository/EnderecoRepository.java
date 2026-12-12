package br.unitins.tp1.repository;

import java.util.List;

import br.unitins.tp1.model.Endereco;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class EnderecoRepository implements PanacheRepository<Endereco> {

    public List<Endereco> findByUsuario(Long usuarioId) {
        return list("usuario.id", Sort.by("id"), usuarioId);
    }

    /** Só encontra o endereço se ele pertencer ao usuário informado. */
    public Endereco findByIdAndUsuario(Long id, Long usuarioId) {
        return find("id = ?1 and usuario.id = ?2", id, usuarioId).firstResult();
    }
}
