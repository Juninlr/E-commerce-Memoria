package br.unitins.tp1.dto;

import br.unitins.tp1.model.Perfil;
import br.unitins.tp1.model.Usuario;

/** Dados da conta do usuário (nunca inclui a senha). */
public record UsuarioResponseDTO(
        Long id,
        String nome,
        String email,
        String login,
        String cpf,
        String telefone,
        Perfil perfil) {

    public static UsuarioResponseDTO fromEntity(Usuario usuario) {
        return new UsuarioResponseDTO(
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getLogin(),
                usuario.getCpf(),
                usuario.getTelefone(),
                usuario.getPerfil());
    }
}
