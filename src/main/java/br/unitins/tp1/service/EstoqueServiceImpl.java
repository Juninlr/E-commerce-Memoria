package br.unitins.tp1.service;

import java.util.List;

import br.unitins.tp1.exception.BusinessValidationException;
import br.unitins.tp1.model.Estoque;
import br.unitins.tp1.repository.EstoqueRepository;
import br.unitins.tp1.repository.MemoriaRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

@ApplicationScoped 
public class EstoqueServiceImpl implements EstoqueService {

    @Inject
    EstoqueRepository estoqueRepository;
    @Inject 
    MemoriaRepository memoriaRepository;

    @Override
    @Transactional
    public Estoque create(Estoque estoque) {
        estoqueRepository.persist(estoque);
        return estoque;
    }

    @Override
    @Transactional
    public void update(Long id, Estoque estoque) {
        Estoque estoqueBanco = findById(id);
        estoqueBanco.setQuantidade(estoque.getQuantidade());
        estoqueBanco.setQuantidadeMinima(estoque.getQuantidadeMinima());
        estoqueBanco.setLocalizacao(estoque.getLocalizacao());
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (memoriaRepository.count("estoque.id", id) > 0) {
            throw new BusinessValidationException(Response.Status.CONFLICT, "Estoque está vinculado a uma memória");
        }
        if (!estoqueRepository.deleteById(id)) {
            throw new NotFoundException("Estoque não encontrado");
        }
    }

    @Override
    public Estoque findById(Long id) {
        Estoque estoque = estoqueRepository.findById(id);
        if (estoque == null) {
            throw new NotFoundException("Estoque não encontrado");
        }
        return estoque;
    }

    @Override
    public List<Estoque> findAll() {
        return estoqueRepository.listAll();
    }
}
