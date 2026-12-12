package br.unitins.tp1.repository;

import java.time.LocalDateTime;

import br.unitins.tp1.model.RecuperacaoSenha;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class RecuperacaoSenhaRepository implements PanacheRepository<RecuperacaoSenha> {

    public RecuperacaoSenha findByTokenHash(String tokenHash) {
        return find("tokenHash", tokenHash).firstResult();
    }

    /** Invalida os tokens ainda não usados do usuário (só o último pedido de recuperação vale). */
    public void invalidarAbertos(Long usuarioId, LocalDateTime agora) {
        update("utilizadoEm = ?1 where usuario.id = ?2 and utilizadoEm is null", agora, usuarioId);
    }
}
