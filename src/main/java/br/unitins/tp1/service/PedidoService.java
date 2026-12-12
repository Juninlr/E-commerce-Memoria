package br.unitins.tp1.service;

import java.util.List;

import br.unitins.tp1.dto.CompraDTO;
import br.unitins.tp1.model.Pedido;

/** Compras do usuário autenticado. O usuarioId sempre vem do token. */
public interface PedidoService {
    Pedido comprar(Long usuarioId, CompraDTO dto);
    List<Pedido> historico(Long usuarioId);
    Pedido buscar(Long usuarioId, Long pedidoId);
}
