package br.unitins.tp1.service;

import br.unitins.tp1.model.Usuario;

public interface AuthService {
    /** Valida login e senha; lança 401 se as credenciais forem inválidas. */
    Usuario autenticar(String login, String senha);
}
