package br.unitins.tp1.dto;

import br.unitins.tp1.model.Perfil;
import br.unitins.tp1.model.Usuario;

public record TokenResponseDTO(
        String token,
        String tipo,
        long expiraEmSegundos,
        Long usuarioId,
        String nome,
        String login,
        Perfil perfil) {

    public static TokenResponseDTO of(String token, long expiraEmSegundos, Usuario usuario) {
        return new TokenResponseDTO(token, "Bearer", expiraEmSegundos, usuario.getId(), usuario.getNome(),
                usuario.getLogin(), usuario.getPerfil());
    }
}
