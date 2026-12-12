package br.unitins.tp1.service;

import at.favre.lib.crypto.bcrypt.BCrypt;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class HashService {

    private static final int CUSTO = 12;

    public String gerarHash(String senha) {
        return BCrypt.withDefaults().hashToString(CUSTO, senha.toCharArray());
    }

    public boolean verificar(String senha, String hash) {
        if (senha == null || hash == null) {
            return false;
        }
        return BCrypt.verifyer().verify(senha.toCharArray(), hash).verified;
    }
}
