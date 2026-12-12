package br.unitins.tp1.service;

import java.time.Instant;
import java.util.Set;

import org.eclipse.microprofile.config.inject.ConfigProperty;

import br.unitins.tp1.model.Usuario;
import io.smallrye.jwt.build.Jwt;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class JwtService {

    @ConfigProperty(name = "mp.jwt.verify.issuer")
    String issuer;

    @ConfigProperty(name = "ecommerce.jwt.duracao", defaultValue = "3600")
    long duracaoSegundos;

    public String gerarToken(Usuario usuario) {
        Instant agora = Instant.now();
        return Jwt.issuer(issuer)
                .subject(usuario.getId().toString())
                .upn(usuario.getLogin())
                .groups(Set.of(usuario.getPerfil().name()))
                .issuedAt(agora)
                .expiresAt(agora.plusSeconds(duracaoSegundos))
                .sign();
    }

    public long getDuracaoSegundos() {
        return duracaoSegundos;
    }
}
