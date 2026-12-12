package br.unitins.tp1.service;

import br.unitins.tp1.exception.BusinessValidationException;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.repository.UsuarioRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.Response;

@ApplicationScoped
public class AuthServiceImpl implements AuthService {

    // mesma mensagem para login inexistente e senha errada: não revela quais logins existem
    static final String CREDENCIAIS_INVALIDAS = "Login ou senha inválidos";

    @Inject
    UsuarioRepository usuarioRepository;

    @Inject
    HashService hashService;

    @Override
    public Usuario autenticar(String login, String senha) {
        Usuario usuario = usuarioRepository.findByLogin(login).orElse(null);
        if (usuario == null || !hashService.verificar(senha, usuario.getSenha())) {
            throw new BusinessValidationException(Response.Status.UNAUTHORIZED, CREDENCIAIS_INVALIDAS);
        }
        return usuario;
    }
}
