package br.unitins.tp1;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import br.unitins.tp1.model.Categoria;
import br.unitins.tp1.model.Endereco;
import br.unitins.tp1.model.Estoque;
import br.unitins.tp1.model.Fabricante;
import br.unitins.tp1.model.Fornecedor;
import br.unitins.tp1.model.Memoria;
import br.unitins.tp1.model.Perfil;
import br.unitins.tp1.model.Usuario;

/** Fábrica de objetos usados nos testes unitários. */
public final class Dados {

    private Dados() {
    }

    public static Memoria memoria(Long id, String preco, int quantidadeEstoque) {
        Fabricante fabricante = new Fabricante();
        fabricante.setId(3L);
        fabricante.setNome("Kingston");
        fabricante.setPaisOrigem("EUA");

        Fornecedor fornecedor = new Fornecedor();
        fornecedor.setId(1L);
        fornecedor.setNome("Kabum");

        Estoque estoque = new Estoque();
        estoque.setId(id);
        estoque.setQuantidade(quantidadeEstoque);
        estoque.setQuantidadeMinima(2);
        estoque.setLocalizacao("Prateleira A1");

        Categoria categoria = new Categoria();
        categoria.setId(1L);
        categoria.setNome("Desktop");

        Memoria memoria = new Memoria();
        memoria.setId(id);
        memoria.setModelo("DDR4");
        memoria.setGigas("16GB");
        memoria.setVelocidade("3600Mhz");
        memoria.setPreco(new BigDecimal(preco));
        memoria.setFabricante(fabricante);
        memoria.setFornecedor(fornecedor);
        memoria.setEstoque(estoque);
        memoria.setCategorias(new ArrayList<>(List.of(categoria)));
        return memoria;
    }

    public static Usuario cliente(Long id) {
        Usuario usuario = new Usuario();
        usuario.setId(id);
        usuario.setNome("Cliente " + id);
        usuario.setEmail("cliente" + id + "@email.com");
        usuario.setLogin("cliente" + id);
        usuario.setSenha("$2a$12$hash");
        usuario.setPerfil(Perfil.CLIENTE);
        return usuario;
    }

    public static Endereco endereco(Long id, Usuario usuario) {
        Endereco endereco = new Endereco();
        endereco.setId(id);
        endereco.setCep("77000000");
        endereco.setLogradouro("Quadra 104 Norte");
        endereco.setNumero("10");
        endereco.setBairro("Centro");
        endereco.setCidade("Palmas");
        endereco.setUf("TO");
        if (usuario != null) {
            usuario.adicionarEndereco(endereco);
        }
        return endereco;
    }
}
