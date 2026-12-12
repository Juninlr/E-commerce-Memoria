package br.unitins.tp1.service;

public interface RecuperacaoSenhaService {
    /** Envia o token por e-mail se o e-mail existir; não informa se existe ou não. */
    void solicitar(String email);

    /** Troca a senha usando o token recebido por e-mail. */
    void redefinir(String token, String novaSenha);
}
