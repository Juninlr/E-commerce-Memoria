package br.unitins.tp1.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record EnderecoDTO(
        @NotBlank(message = "O CEP deve ser informado")
        @Pattern(regexp = "\\d{8}", message = "O CEP deve conter 8 dígitos (somente números)")
        String cep,
        @NotBlank(message = "O logradouro deve ser informado")
        @Size(max = 150, message = "O logradouro deve ter no máximo 150 caracteres")
        String logradouro,
        @NotBlank(message = "O número deve ser informado")
        @Size(max = 10, message = "O número deve ter no máximo 10 caracteres")
        String numero,
        @Size(max = 100, message = "O complemento deve ter no máximo 100 caracteres")
        String complemento,
        @NotBlank(message = "O bairro deve ser informado")
        String bairro,
        @NotBlank(message = "A cidade deve ser informada")
        String cidade,
        @NotBlank(message = "A UF deve ser informada")
        @Pattern(regexp = "[A-Za-z]{2}", message = "A UF deve conter 2 letras")
        String uf) {
}
