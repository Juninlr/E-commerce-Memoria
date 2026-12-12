package br.unitins.tp1.repository;

import java.util.Optional;

import br.unitins.tp1.model.Usuario;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class UsuarioRepository implements PanacheRepository<Usuario> {

    public Optional<Usuario> findByLogin(String login) {
        return find("lower(login) = lower(?1)", login).firstResultOptional();
    }

    public Optional<Usuario> findByEmail(String email) {
        return find("lower(email) = lower(?1)", email).firstResultOptional();
    }

    /** Conta outros usuários (diferentes de idIgnorado) com o mesmo valor no campo. Use idIgnorado = null no cadastro. */
    public boolean existeLogin(String login, Long idIgnorado) {
        return count("lower(login) = lower(?1) and id <> ?2", login, idIgnorado == null ? -1L : idIgnorado) > 0;
    }

    public boolean existeEmail(String email, Long idIgnorado) {
        return count("lower(email) = lower(?1) and id <> ?2", email, idIgnorado == null ? -1L : idIgnorado) > 0;
    }

    public boolean existeCpf(String cpf, Long idIgnorado) {
        return count("cpf = ?1 and id <> ?2", cpf, idIgnorado == null ? -1L : idIgnorado) > 0;
    }
}
