package br.unitins.tp1.service;

import java.util.List;

import br.unitins.tp1.dto.EnderecoDTO;
import br.unitins.tp1.model.Endereco;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.repository.EnderecoRepository;
import br.unitins.tp1.repository.UsuarioRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;

@ApplicationScoped
public class EnderecoServiceImpl implements EnderecoService {

    @Inject
    EnderecoRepository repository;

    @Inject
    UsuarioRepository usuarioRepository;

    @Override
    public List<Endereco> listar(Long usuarioId) {
        return repository.findByUsuario(usuarioId);
    }

    @Override
    public Endereco buscar(Long usuarioId, Long enderecoId) {
        // endereço de outro usuário é tratado como inexistente (404), sem revelar que ele existe
        Endereco endereco = repository.findByIdAndUsuario(enderecoId, usuarioId);
        if (endereco == null) {
            throw new NotFoundException("Endereço não encontrado");
        }
        return endereco;
    }

    @Override
    @Transactional
    public Endereco adicionar(Long usuarioId, EnderecoDTO dto) {
        Usuario usuario = usuarioRepository.findById(usuarioId);
        if (usuario == null) {
            throw new NotFoundException("Usuário não encontrado");
        }
        Endereco endereco = UsuarioServiceImpl.montarEndereco(new Endereco(), dto);
        endereco.setUsuario(usuario);
        repository.persist(endereco);
        return endereco;
    }

    @Override
    @Transactional
    public Endereco atualizar(Long usuarioId, Long enderecoId, EnderecoDTO dto) {
        return UsuarioServiceImpl.montarEndereco(buscar(usuarioId, enderecoId), dto);
    }

    @Override
    @Transactional
    public void remover(Long usuarioId, Long enderecoId) {
        Endereco endereco = buscar(usuarioId, enderecoId);
        endereco.getUsuario().getEnderecos().remove(endereco);
        repository.delete(endereco);
    }
}
