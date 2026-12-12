package br.unitins.tp1.model;

import java.util.List;

import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;

@Entity
public class Fabricante extends Empresa {

    private String paisOrigem;
    private String site;

    @OneToMany(mappedBy = "fabricante")
    private List<Memoria> memorias;

    public String getPaisOrigem() {
        return paisOrigem;
    }
    public void setPaisOrigem(String paisOrigem) {
        this.paisOrigem = paisOrigem;
    }
    public String getSite() {
        return site;
    }
    public void setSite(String site) {
        this.site = site;
    }
    public List<Memoria> getMemorias() {
        return memorias;
    }
    public void setMemorias(List<Memoria> memorias) {
        this.memorias = memorias;
    }
}
