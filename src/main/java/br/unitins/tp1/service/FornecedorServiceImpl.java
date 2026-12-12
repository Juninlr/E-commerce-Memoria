package br.unitins.tp1.service;

import java.util.List;

import br.unitins.tp1.exception.BusinessValidationException;
import br.unitins.tp1.model.Fornecedor;
import br.unitins.tp1.repository.FornecedorRepository;
import br.unitins.tp1.repository.MemoriaRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

@ApplicationScoped 
public class FornecedorServiceImpl implements FornecedorService {
    
    @Inject
    FornecedorRepository fornecedorRepository;
    @Inject
    MemoriaRepository memoriaRepository;

    @Override
    @Transactional
    public Fornecedor create(Fornecedor fornecedor) {
        if (fornecedorRepository.count("cnpj", fornecedor.getCnpj()) > 0) {
            throw new BusinessValidationException(Response.Status.CONFLICT,
                    "Já existe um fornecedor com este CNPJ");
        }
        fornecedorRepository.persist(fornecedor);
        return fornecedor;
    }

    @Override
    @Transactional
    public void update(Long id, Fornecedor fornecedor) {
        Fornecedor fornecedorBanco = findById(id);
        if (fornecedorRepository.count("cnpj = ?1 and id <> ?2", fornecedor.getCnpj(), id) > 0) {
            throw new BusinessValidationException(Response.Status.CONFLICT,
                    "Já existe um fornecedor com este CNPJ");
        }
        fornecedorBanco.setNome(fornecedor.getNome());
        fornecedorBanco.setCnpj(fornecedor.getCnpj());
        fornecedorBanco.setTelefone(fornecedor.getTelefone());
        fornecedorBanco.setEmail(fornecedor.getEmail());
        fornecedorBanco.setPrazoEntrega(fornecedor.getPrazoEntrega());
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (memoriaRepository.count("fornecedor.id", id) > 0) {
            throw new BusinessValidationException(Response.Status.CONFLICT, "Fornecedor possui memórias vinculadas");
        }
        if (!fornecedorRepository.deleteById(id)) {
            throw new NotFoundException("Fornecedor não encontrado");
        }
    }

    @Override
    public Fornecedor findById(Long id) {
        Fornecedor fornecedor = fornecedorRepository.findById(id);
        if (fornecedor == null) {
            throw new NotFoundException("Fornecedor não encontrado");
        }
        return fornecedor;
    }

    @Override
    public List<Fornecedor> findAll() {
        return fornecedorRepository.listAll();
    }

}