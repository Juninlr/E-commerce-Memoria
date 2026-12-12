package br.unitins.tp1.service;

import java.util.List;

import br.unitins.tp1.model.Fabricante;

public interface FabricanteService {
    Fabricante create(Fabricante fabricante);
    void update(Long id, Fabricante fabricante);
    void delete(Long id);
    Fabricante findById(Long id);
    List<Fabricante> findAll();
}
