package br.unitins.tp1.service;

import org.eclipse.microprofile.jwt.JsonWebToken;

import br.unitins.tp1.exception.BusinessValidationException;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.repository.UsuarioRepository;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.Response;

/**
 * Identifica o usuário autenticado a partir do token JWT (claim "sub" = id do usuário).
 * Os endpoints do e-commerce usam somente este id, nunca um id vindo da URL ou do corpo.
 */
@RequestScoped
public class UsuarioLogadoService {

    @Inject
    JsonWebToken jwt;

    @Inject
    UsuarioRepository usuarioRepository;

    public Long getId() {
        String subject = jwt == null ? null : jwt.getSubject();
        if (subject == null) {
            throw new BusinessValidationException(Response.Status.UNAUTHORIZED, "Autenticação obrigatória");
        }
        try {
            return Long.valueOf(subject);
        } catch (NumberFormatException e) {
            throw new BusinessValidationException(Response.Status.UNAUTHORIZED, "Token inválido");
        }
    }

    public Usuario getUsuario() {
        Usuario usuario = usuarioRepository.findById(getId());
        if (usuario == null) {
            // token válido de um usuário que não existe mais
            throw new BusinessValidationException(Response.Status.UNAUTHORIZED, "Usuário do token não encontrado");
        }
        return usuario;
    }
}
