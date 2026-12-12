package br.unitins.tp1.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/**
 * Cópia do endereço no momento da compra. Assim o histórico do pedido não muda
 * se o cliente editar ou excluir o endereço depois.
 */
@Embeddable
public class EnderecoEntrega {

    @Column(name = "entrega_cep", nullable = false)
    private String cep;
    @Column(name = "entrega_logradouro", nullable = false)
    private String logradouro;
    @Column(name = "entrega_numero", nullable = false)
    private String numero;
    @Column(name = "entrega_complemento")
    private String complemento;
    @Column(name = "entrega_bairro", nullable = false)
    private String bairro;
    @Column(name = "entrega_cidade", nullable = false)
    private String cidade;
    @Column(name = "entrega_uf", nullable = false, length = 2)
    private String uf;

    public static EnderecoEntrega copiar(Endereco endereco) {
        EnderecoEntrega entrega = new EnderecoEntrega();
        entrega.cep = endereco.getCep();
        entrega.logradouro = endereco.getLogradouro();
        entrega.numero = endereco.getNumero();
        entrega.complemento = endereco.getComplemento();
        entrega.bairro = endereco.getBairro();
        entrega.cidade = endereco.getCidade();
        entrega.uf = endereco.getUf();
        return entrega;
    }

    public String getCep() {
        return cep;
    }

    public String getLogradouro() {
        return logradouro;
    }

    public String getNumero() {
        return numero;
    }

    public String getComplemento() {
        return complemento;
    }

    public String getBairro() {
        return bairro;
    }

    public String getCidade() {
        return cidade;
    }

    public String getUf() {
        return uf;
    }
}
