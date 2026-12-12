package br.unitins.tp1.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;

import org.eclipse.microprofile.config.inject.ConfigProperty;

import br.unitins.tp1.exception.BusinessValidationException;
import br.unitins.tp1.model.RecuperacaoSenha;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.repository.RecuperacaoSenhaRepository;
import br.unitins.tp1.repository.UsuarioRepository;
import io.quarkus.mailer.Mail;
import io.quarkus.mailer.Mailer;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.core.Response;

@ApplicationScoped
public class RecuperacaoSenhaServiceImpl implements RecuperacaoSenhaService {

    static final String TOKEN_INVALIDO = "Token inválido ou expirado";
    private static final SecureRandom RANDOM = new SecureRandom();

    @Inject
    UsuarioRepository usuarioRepository;

    @Inject
    RecuperacaoSenhaRepository repository;

    @Inject
    HashService hashService;

    @Inject
    Mailer mailer;

    @ConfigProperty(name = "ecommerce.recuperacao-senha.validade-minutos", defaultValue = "30")
    long validadeMinutos;

    @Override
    @Transactional
    public void solicitar(String email) {
        Usuario usuario = usuarioRepository.findByEmail(email.trim()).orElse(null);
        if (usuario == null) {
            return; // mesma resposta para e-mail inexistente: não revela quem é cliente
        }
        LocalDateTime agora = LocalDateTime.now();
        repository.invalidarAbertos(usuario.getId(), agora);

        String token = gerarToken();
        RecuperacaoSenha recuperacao = new RecuperacaoSenha();
        recuperacao.setUsuario(usuario);
        recuperacao.setTokenHash(sha256(token));
        recuperacao.setExpiraEm(agora.plusMinutes(validadeMinutos));
        repository.persist(recuperacao);

        mailer.send(Mail.withText(usuario.getEmail(), "Recuperação de senha - Memórias E-commerce",
                """
                Olá, %s.

                Recebemos um pedido para redefinir a sua senha.
                Use o código abaixo em POST /auth/redefinir-senha (válido por %d minutos):

                %s

                Se você não fez este pedido, ignore este e-mail.
                """.formatted(usuario.getNome(), validadeMinutos, token)));
    }

    @Override
    @Transactional
    public void redefinir(String token, String novaSenha) {
        RecuperacaoSenha recuperacao = repository.findByTokenHash(sha256(token.trim()));
        LocalDateTime agora = LocalDateTime.now();
        if (recuperacao == null || !recuperacao.isValido(agora)) {
            throw new BusinessValidationException(Response.Status.BAD_REQUEST, TOKEN_INVALIDO);
        }
        recuperacao.setUtilizadoEm(agora); // uso único
        recuperacao.getUsuario().setSenha(hashService.gerarHash(novaSenha));
    }

    static String gerarToken() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    static String sha256(String valor) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(valor.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
