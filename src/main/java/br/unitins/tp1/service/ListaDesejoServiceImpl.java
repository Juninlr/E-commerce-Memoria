package br.unitins.tp1.service;

import java.util.Comparator;
import java.util.List;

import br.unitins.tp1.model.Memoria;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.repository.MemoriaRepository;
import br.unitins.tp1.repository.UsuarioRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;

@ApplicationScoped
public class ListaDesejoServiceImpl implements ListaDesejoService {

    @Inject
    UsuarioRepository usuarioRepository;

    @Inject
    MemoriaRepository memoriaRepository;

    @Override
    public List<Memoria> listar(Long usuarioId) {
        return ordenada(usuario(usuarioId));
    }

    /** Idempotente: adicionar um produto que já está na lista não duplica. */
    @Override
    @Transactional
    public List<Memoria> adicionar(Long usuarioId, Long produtoId) {
        Usuario usuario = usuario(usuarioId);
        Memoria produto = memoriaRepository.findById(produtoId);
        if (produto == null) {
            throw new NotFoundException("Produto não encontrado");
        }
        usuario.getListaDesejos().add(produto);
        return ordenada(usuario);
    }

    @Override
    @Transactional
    public List<Memoria> remover(Long usuarioId, Long produtoId) {
        Usuario usuario = usuario(usuarioId);
        boolean removido = usuario.getListaDesejos().removeIf(m -> m.getId().equals(produtoId));
        if (!removido) {
            throw new NotFoundException("Produto não está na lista de desejos");
        }
        return ordenada(usuario);
    }

    private Usuario usuario(Long usuarioId) {
        Usuario usuario = usuarioRepository.findById(usuarioId);
        if (usuario == null) {
            throw new NotFoundException("Usuário não encontrado");
        }
        return usuario;
    }

    private List<Memoria> ordenada(Usuario usuario) {
        return usuario.getListaDesejos().stream().sorted(Comparator.comparing(Memoria::getId)).toList();
    }
}
