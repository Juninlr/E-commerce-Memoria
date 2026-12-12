package br.unitins.tp1.service;

import br.unitins.tp1.dto.AlterarSenhaDTO;
import br.unitins.tp1.dto.AtualizarUsuarioDTO;
import br.unitins.tp1.dto.CadastroCompletoDTO;
import br.unitins.tp1.dto.CadastroSimplesDTO;
import br.unitins.tp1.model.Usuario;

public interface UsuarioService {
    Usuario cadastrarSimples(CadastroSimplesDTO dto);
    Usuario cadastrarCompleto(CadastroCompletoDTO dto);
    Usuario findById(Long id);
    Usuario atualizarDados(Long usuarioId, AtualizarUsuarioDTO dto);
    void alterarSenha(Long usuarioId, AlterarSenhaDTO dto);
}
