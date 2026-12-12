package br.unitins.tp1.service;

import java.util.List;

import br.unitins.tp1.exception.BusinessValidationException;
import br.unitins.tp1.model.Memoria;
import br.unitins.tp1.repository.MemoriaRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

@ApplicationScoped
public class MemoriaServiceImpl implements MemoriaService {

    // Um "produto" é identificado por fabricante + modelo + gigas + velocidade
    static final String FILTRO_PRODUTO = "upper(modelo) = upper(?1) and upper(gigas) = upper(?2) "
            + "and upper(velocidade) = upper(?3) and fabricante.id = ?4";
    static final String FILTRO_PRODUTO_DE_OUTRA = FILTRO_PRODUTO + " and id <> ?5";

    @Inject
    MemoriaRepository repository;

    @Override
    @Transactional
    public Memoria create(Memoria memoria) {
        // Relacionamento 1:1: um estoque só pode pertencer a uma memória
        if (repository.count("estoque.id", memoria.getEstoque().getId()) > 0) {
            throw new BusinessValidationException(Response.Status.CONFLICT,
                    "Estoque já vinculado a outra memória");
        }
        if (repository.count(FILTRO_PRODUTO, memoria.getModelo(), memoria.getGigas(), memoria.getVelocidade(),
                memoria.getFabricante().getId()) > 0) {
            throw new BusinessValidationException(Response.Status.CONFLICT,
                    "Já existe uma memória igual deste fabricante (modelo, gigas e velocidade)");
        }
        repository.persist(memoria);
        return memoria;
    }

    @Override
    @Transactional
    public void update(Long id, Memoria memoria) {
        Memoria memoriaBanco = findById(id); // lança 404 se não existir

        // Ignora a própria memória na contagem
        if (repository.count("estoque.id = ?1 and id <> ?2", memoria.getEstoque().getId(), id) > 0) {
            throw new BusinessValidationException(Response.Status.CONFLICT,
                    "Estoque já vinculado a outra memória");
        }
        if (repository.count(FILTRO_PRODUTO_DE_OUTRA, memoria.getModelo(), memoria.getGigas(),
                memoria.getVelocidade(), memoria.getFabricante().getId(), id) > 0) {
            throw new BusinessValidationException(Response.Status.CONFLICT,
                    "Já existe uma memória igual deste fabricante (modelo, gigas e velocidade)");
        }

        memoriaBanco.setModelo(memoria.getModelo());
        memoriaBanco.setGigas(memoria.getGigas());
        memoriaBanco.setVelocidade(memoria.getVelocidade());
        memoriaBanco.setPreco(memoria.getPreco());
        memoriaBanco.setFabricante(memoria.getFabricante());
        memoriaBanco.setFornecedor(memoria.getFornecedor());
        memoriaBanco.setEstoque(memoria.getEstoque());
        memoriaBanco.setCategorias(memoria.getCategorias());
    }

    @Override
    @Transactional
    public void delete(Long id) {
        // memória já comprada não pode ser excluída: o histórico de compras a referencia
        if (repository.countItensPedido(id) > 0) {
            throw new BusinessValidationException(Response.Status.CONFLICT, "Memória possui compras vinculadas");
        }
        // lista de desejos não impede a exclusão: o produto apenas sai das listas
        repository.removerDasListasDesejos(id);
        if (!repository.deleteById(id)) {
            throw new NotFoundException("Memoria não encontrada");
        }
    }

    @Override
    public Memoria findById(Long id) {
       Memoria memoria = repository.findById(id);
         if (memoria == null) {
            throw new NotFoundException("Memoria não encontrada");
         }
         return memoria;
    }

    @Override
    public List<Memoria> findByFabricante(String fabricante) {
        return repository.findByFabricante(fabricante);
    }

    @Override
    public List<Memoria> findByModelo(String modelo) {
        return repository.findByModelo(modelo);
    }

    @Override
    public List<Memoria> findAll() {
        return repository.listAll();
    }

    @Override
    public List<Memoria> findByGigas(String gigas) {
        return repository.findByGigas(gigas);
    }

    @Override
    public List<Memoria> findByVelocidade(String velocidade) {
        return repository.findByVelocidade(velocidade);
    }
    
}
