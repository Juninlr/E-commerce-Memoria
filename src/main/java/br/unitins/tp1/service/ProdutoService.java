package br.unitins.tp1.service;

import java.util.List;

import br.unitins.tp1.dto.FiltroProdutoDTO;
import br.unitins.tp1.model.Memoria;

/** Consultas do catálogo do e-commerce (somente leitura). */
public interface ProdutoService {
    List<Memoria> buscar(FiltroProdutoDTO filtro);
    Memoria buscarPorId(Long id);
}
