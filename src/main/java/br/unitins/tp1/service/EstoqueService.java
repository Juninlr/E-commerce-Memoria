package br.unitins.tp1.service;

import java.util.List;

import br.unitins.tp1.model.Estoque;

public interface EstoqueService {
    Estoque create(Estoque estoque);
    void update(Long id, Estoque estoque);
    void delete(Long id);
    Estoque findById(Long id);
    List<Estoque> findAll();
}
