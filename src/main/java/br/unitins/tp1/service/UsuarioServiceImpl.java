package br.unitins.tp1.service;

import java.util.List;
import java.util.Locale;

import br.unitins.tp1.dto.AlterarSenhaDTO;
import br.unitins.tp1.dto.AtualizarUsuarioDTO;
import br.unitins.tp1.dto.CadastroCompletoDTO;
import br.unitins.tp1.dto.CadastroSimplesDTO;
import br.unitins.tp1.dto.EnderecoDTO;
import br.unitins.tp1.exception.BusinessValidationException;
import br.unitins.tp1.exception.ViolationDetail;
import br.unitins.tp1.model.Endereco;
import br.unitins.tp1.model.Perfil;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.repository.UsuarioRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

@ApplicationScoped
public class UsuarioServiceImpl implements UsuarioService {

    @Inject
    UsuarioRepository repository;

    @Inject
    HashService hashService;

    @Override
    @Transactional
    public Usuario cadastrarSimples(CadastroSimplesDTO dto) {
        validarLoginEmail(dto.login(), dto.email(), null);
        Usuario usuario = novoCliente(dto.nome(), dto.email(), dto.login(), dto.senha());
        repository.persist(usuario);
        return usuario;
    }

    @Override
    @Transactional
    public Usuario cadastrarCompleto(CadastroCompletoDTO dto) {
        validarLoginEmail(dto.login(), dto.email(), null);
        validarCpf(dto.cpf(), null);
        Usuario usuario = novoCliente(dto.nome(), dto.email(), dto.login(), dto.senha());
        usuario.setCpf(dto.cpf());
        usuario.setTelefone(dto.telefone());
        usuario.adicionarEndereco(montarEndereco(new Endereco(), dto.endereco()));
        repository.persist(usuario);
        return usuario;
    }

    @Override
    public Usuario findById(Long id) {
        Usuario usuario = repository.findById(id);
        if (usuario == null) {
            throw new NotFoundException("Usuário não encontrado");
        }
        return usuario;
    }

    @Override
    @Transactional
    public Usuario atualizarDados(Long usuarioId, AtualizarUsuarioDTO dto) {
        Usuario usuario = findById(usuarioId);
        validarLoginEmail(null, dto.email(), usuarioId);
        validarCpf(dto.cpf(), usuarioId);
        usuario.setNome(dto.nome().trim());
        usuario.setEmail(dto.email().trim().toLowerCase(Locale.ROOT));
        usuario.setCpf(dto.cpf());
        usuario.setTelefone(dto.telefone());
        return usuario;
    }

    @Override
    @Transactional
    public void alterarSenha(Long usuarioId, AlterarSenhaDTO dto) {
        Usuario usuario = findById(usuarioId);
        if (!hashService.verificar(dto.senhaAtual(), usuario.getSenha())) {
            throw new BusinessValidationException(Response.Status.BAD_REQUEST, "Senha atual incorreta",
                    List.of(new ViolationDetail("senhaAtual", "Senha atual incorreta")));
        }
        if (dto.senhaAtual().equals(dto.novaSenha())) {
            throw new BusinessValidationException(Response.Status.BAD_REQUEST,
                    "A nova senha deve ser diferente da senha atual",
                    List.of(new ViolationDetail("novaSenha", "A nova senha deve ser diferente da senha atual")));
        }
        usuario.setSenha(hashService.gerarHash(dto.novaSenha()));
    }

    /** Todo cadastro público cria um CLIENTE; administradores não são criados por aqui. */
    private Usuario novoCliente(String nome, String email, String login, String senha) {
        Usuario usuario = new Usuario();
        usuario.setNome(nome.trim());
        usuario.setEmail(email.trim().toLowerCase(Locale.ROOT));
        usuario.setLogin(login.trim());
        usuario.setSenha(hashService.gerarHash(senha));
        usuario.setPerfil(Perfil.CLIENTE);
        return usuario;
    }

    static Endereco montarEndereco(Endereco endereco, EnderecoDTO dto) {
        endereco.setCep(dto.cep());
        endereco.setLogradouro(dto.logradouro().trim());
        endereco.setNumero(dto.numero().trim());
        endereco.setComplemento(dto.complemento());
        endereco.setBairro(dto.bairro().trim());
        endereco.setCidade(dto.cidade().trim());
        endereco.setUf(dto.uf().toUpperCase(Locale.ROOT));
        return endereco;
    }

    void validarLoginEmail(String login, String email, Long idIgnorado) {
        if (login != null && repository.existeLogin(login.trim(), idIgnorado)) {
            throw new BusinessValidationException(Response.Status.CONFLICT, "Login já está em uso");
        }
        if (email != null && repository.existeEmail(email.trim(), idIgnorado)) {
            throw new BusinessValidationException(Response.Status.CONFLICT, "E-mail já cadastrado");
        }
    }

    void validarCpf(String cpf, Long idIgnorado) {
        if (cpf != null && repository.existeCpf(cpf, idIgnorado)) {
            throw new BusinessValidationException(Response.Status.CONFLICT, "CPF já cadastrado");
        }
    }
}
