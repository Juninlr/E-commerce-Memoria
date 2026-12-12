package br.unitins.tp1.dto;

import br.unitins.tp1.model.Fabricante;

public record FabricanteResponseDTO(
        Long id,
        String nome,
        String cnpj,
        String telefone,
        String email,
        String paisOrigem,
        String site) {

    public static FabricanteResponseDTO fromEntity(Fabricante fabricante) {
        return new FabricanteResponseDTO(
                fabricante.getId(),
                fabricante.getNome(),
                fabricante.getCnpj(),
                fabricante.getTelefone(),
                fabricante.getEmail(),
                fabricante.getPaisOrigem(),
                fabricante.getSite());
    }
}
