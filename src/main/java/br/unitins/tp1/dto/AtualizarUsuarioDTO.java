package br.unitins.tp1.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Dados que o próprio usuário pode alterar. Login, perfil e senha não são alterados por aqui. */
public record AtualizarUsuarioDTO(
        @NotBlank(message = "O nome deve ser informado")
        @Size(max = 100, message = "O nome deve ter no máximo 100 caracteres")
        String nome,
        @NotBlank(message = "O e-mail deve ser informado")
        @Email(message = "O e-mail informado é inválido")
        String email,
        @Pattern(regexp = "\\d{11}", message = "O CPF deve conter 11 dígitos (somente números)")
        String cpf,
        @Pattern(regexp = "\\d{10,11}", message = "O telefone deve conter DDD + número (10 ou 11 dígitos)")
        String telefone) {
}
