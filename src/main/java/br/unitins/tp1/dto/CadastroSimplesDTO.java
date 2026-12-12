package br.unitins.tp1.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Cadastro rápido: apenas o necessário para criar a conta e fazer login. */
public record CadastroSimplesDTO(
        @NotBlank(message = "O nome deve ser informado")
        @Size(max = 100, message = "O nome deve ter no máximo 100 caracteres")
        String nome,
        @NotBlank(message = "O e-mail deve ser informado")
        @Email(message = "O e-mail informado é inválido")
        String email,
        @NotBlank(message = "O login deve ser informado")
        @Pattern(regexp = "[A-Za-z0-9._-]{3,30}",
                message = "O login deve ter de 3 a 30 caracteres (letras, números, ponto, hífen ou sublinhado)")
        String login,
        @NotBlank(message = "A senha deve ser informada")
        @Size(min = 6, max = 72, message = "A senha deve ter entre 6 e 72 caracteres")
        String senha) {

    @Override
    public String toString() {
        return "CadastroSimplesDTO[nome=" + nome + ", email=" + email + ", login=" + login + ", senha=***]";
    }
}
