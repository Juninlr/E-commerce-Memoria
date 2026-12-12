package br.unitins.tp1.service;

import java.util.List;

import br.unitins.tp1.dto.EnderecoDTO;
import br.unitins.tp1.model.Endereco;

/** Endereços do usuário autenticado. Todos os métodos recebem o id do usuário vindo do token. */
public interface EnderecoService {
    List<Endereco> listar(Long usuarioId);
    Endereco buscar(Long usuarioId, Long enderecoId);
    Endereco adicionar(Long usuarioId, EnderecoDTO dto);
    Endereco atualizar(Long usuarioId, Long enderecoId, EnderecoDTO dto);
    void remover(Long usuarioId, Long enderecoId);
}
