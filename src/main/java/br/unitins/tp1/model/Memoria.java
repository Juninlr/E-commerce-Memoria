package br.unitins.tp1.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;

@Entity
public class Memoria extends DefaultEntity {
    
    private String modelo;
    private String gigas;
    private String velocidade;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal preco;

    @ManyToOne
    @JoinColumn (name = "fabricante_id", nullable = false)
    private Fabricante fabricante;

    @ManyToOne
    @JoinColumn (name = "fornecedor_id", nullable = false)
    private Fornecedor fornecedor;

    @OneToOne
    @JoinColumn (name = "estoque_id", nullable = false, unique = true)
    private Estoque estoque;

    @ManyToMany
    @JoinTable (
        name = "memoria_categoria",
        joinColumns = @JoinColumn(name = "memoria_id"),
        inverseJoinColumns = @JoinColumn(name = "categoria_id"))
    private List<Categoria> categorias = new ArrayList<>();

    public String getModelo() {
        return modelo;
    }
    public void setModelo(String modelo) {
        this.modelo = modelo;
    }
    public String getGigas() {
        return gigas;
    }
    public void setGigas(String gigas) {
        this.gigas = gigas;
    }
    public String getVelocidade() {
        return velocidade;
    }
    public void setVelocidade(String velocidade) {
        this.velocidade = velocidade;
    }  
    public Fornecedor getFornecedor() {
        return fornecedor;
    }
    public void setFornecedor(Fornecedor fornecedor) {
        this.fornecedor = fornecedor;
    }
    public Fabricante getFabricante() {
        return fabricante;
    }
    public void setFabricante(Fabricante fabricante) {
        this.fabricante = fabricante;
    }
    public Estoque getEstoque() {
        return estoque;
    }
    public void setEstoque(Estoque estoque) {
        this.estoque = estoque;
    }
    public List<Categoria> getCategorias() {
        return categorias;
    }
    public void setCategorias(List<Categoria> categorias) {
        this.categorias = categorias;
    }
    /** Nome exibido no e-commerce. Ex.: "Memória Kingston DDR4 16GB 3600Mhz" */
    public String getNomeComercial() {
        String marca = fabricante == null ? "" : fabricante.getNome();
        return "Memória %s %s %s %s".formatted(marca, modelo, gigas, velocidade);
    }
    public BigDecimal getPreco() {
        return preco;
    }
    public void setPreco(BigDecimal preco) {
        this.preco = preco;
    }
}
