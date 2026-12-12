package br.unitins.tp1.service;

import java.util.List;

import br.unitins.tp1.exception.BusinessValidationException;
import br.unitins.tp1.model.Fabricante;
import br.unitins.tp1.repository.FabricanteRepository;
import br.unitins.tp1.repository.MemoriaRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

@ApplicationScoped 
public class FabricanteServiceImpl implements FabricanteService {

    @Inject
    FabricanteRepository fabricanteRepository;
    @Inject 
    MemoriaRepository memoriaRepository;

    @Override
    @Transactional
    public Fabricante create(Fabricante fabricante) {
        if (fabricanteRepository.count("cnpj", fabricante.getCnpj()) > 0) {
            throw new BusinessValidationException(Response.Status.CONFLICT,
                    "Já existe um fabricante com este CNPJ");
        }
        fabricanteRepository.persist(fabricante);
        return fabricante;
    }

    @Override
    @Transactional 
    public void update(Long id, Fabricante fabricante) {
        Fabricante fabricanteBanco = findById(id);
        if (fabricanteRepository.count("cnpj = ?1 and id <> ?2", fabricante.getCnpj(), id) > 0) {
            throw new BusinessValidationException(Response.Status.CONFLICT,
                    "Já existe um fabricante com este CNPJ");
        }
        fabricanteBanco.setNome(fabricante.getNome());
        fabricanteBanco.setCnpj(fabricante.getCnpj());
        fabricanteBanco.setTelefone(fabricante.getTelefone());
        fabricanteBanco.setEmail(fabricante.getEmail());
        fabricanteBanco.setPaisOrigem(fabricante.getPaisOrigem());
        fabricanteBanco.setSite(fabricante.getSite());
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (memoriaRepository.count("fabricante.id", id) > 0) {
            throw new BusinessValidationException(Response.Status.CONFLICT, "Fabricante possui memórias vinculadas");
        }
        if (!fabricanteRepository.deleteById(id)) {
            throw new NotFoundException("Fabricante não encontrado");
    }
    }

    @Override
    public Fabricante findById(Long id) {
        Fabricante fabricante = fabricanteRepository.findById(id);
        if (fabricante == null) {
            throw new NotFoundException("Fabricante não encontrado");
        }
        return fabricante;
    }

    @Override
    public List<Fabricante> findAll() {
        return fabricanteRepository.listAll();
    }

}
