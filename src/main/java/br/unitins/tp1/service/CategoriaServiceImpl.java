package br.unitins.tp1.service;

import java.util.List;

import br.unitins.tp1.exception.BusinessValidationException;
import br.unitins.tp1.model.Categoria;
import br.unitins.tp1.repository.CategoriaRepository;
import br.unitins.tp1.repository.MemoriaRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

@ApplicationScoped 
public class CategoriaServiceImpl implements CategoriaService {

    @Inject
    CategoriaRepository categoriaRepository;
    @Inject 
    MemoriaRepository memoriaRepository;

    @Override
    @Transactional
    public Categoria create(Categoria categoria) {
        if (categoriaRepository.count("upper(nome) = upper(?1)", categoria.getNome()) > 0) {
            throw new BusinessValidationException(Response.Status.CONFLICT,
                    "Já existe uma categoria com este nome");
        }
        categoriaRepository.persist(categoria);
        return categoria;
    }

    @Override
    @Transactional
    public void update(Long id, Categoria categoria) {
        Categoria categoriaBanco = findById(id);
        if (categoriaRepository.count("upper(nome) = upper(?1) and id <> ?2", categoria.getNome(), id) > 0) {
            throw new BusinessValidationException(Response.Status.CONFLICT,
                    "Já existe uma categoria com este nome");
        }
        categoriaBanco.setNome(categoria.getNome());
        categoriaBanco.setDescricao(categoria.getDescricao());
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (memoriaRepository.countByCategoria(id) > 0) {
            throw new BusinessValidationException(Response.Status.CONFLICT, "Categoria possui memórias vinculadas");
        }
        if (!categoriaRepository.deleteById(id)) {
            throw new NotFoundException("Categoria não encontrada");
        }
    }

    @Override
    public Categoria findById(Long id) {
        Categoria categoria = categoriaRepository.findById(id);
        if (categoria == null) {
            throw new NotFoundException("Categoria não encontrada");
        }
        return categoria;
    }

    @Override
    public List<Categoria> findAll() {
        return categoriaRepository.listAll();
    }
}
