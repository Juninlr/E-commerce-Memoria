package br.unitins.tp1.model;

public enum Perfil {
    ADM(1, "Administrador"),
    CLIENTE(2, "Cliente");

    private final int id;
    private final String descricao;

    Perfil(int id, String descricao) {
        this.id = id;
        this.descricao = descricao;
    }

    public int getId() {
        return id;
    }

    public String getDescricao() {
        return descricao;
    }

    public static Perfil fromId(Integer id) {
        if (id == null) {
            return null;
        }
        for (Perfil perfil : values()) {
            if (perfil.id == id) {
                return perfil;
            }
        }
        throw new IllegalArgumentException("Perfil inválido: " + id);
    }
}
