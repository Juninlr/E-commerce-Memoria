package br.unitins.tp1.service;

import java.util.List;

import br.unitins.tp1.model.Memoria;

/** Lista de desejos do usuário autenticado (id vindo do token). */
public interface ListaDesejoService {
    List<Memoria> listar(Long usuarioId);
    List<Memoria> adicionar(Long usuarioId, Long produtoId);
    List<Memoria> remover(Long usuarioId, Long produtoId);
}
