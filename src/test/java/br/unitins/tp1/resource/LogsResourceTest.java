package br.unitins.tp1.resource;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import br.unitins.tp1.Dados;
import br.unitins.tp1.dto.AlterarSenhaDTO;
import br.unitins.tp1.dto.AtualizarUsuarioDTO;
import br.unitins.tp1.dto.CadastroCompletoDTO;
import br.unitins.tp1.dto.CadastroSimplesDTO;
import br.unitins.tp1.dto.EsqueciSenhaDTO;
import br.unitins.tp1.dto.LoginDTO;
import br.unitins.tp1.dto.RedefinirSenhaDTO;
import br.unitins.tp1.exception.BusinessValidationException;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.service.AuthService;
import br.unitins.tp1.service.JwtService;
import br.unitins.tp1.service.ProdutoService;
import br.unitins.tp1.service.RecuperacaoSenhaService;
import br.unitins.tp1.service.UsuarioLogadoService;
import br.unitins.tp1.service.UsuarioService;
import jakarta.ws.rs.core.Response;

/** Verifica os logs da camada Resource: níveis adequados e nenhuma informação sensível. */
class LogsResourceTest {

    private static final String SENHA = "SenhaSecreta#123";
    private static final String NOVA_SENHA = "NovaSecreta#456";
    private static final String TOKEN = "TokenSecretoDeRecuperacao";
    private static final String EMAIL = "pessoa.secreta@email.com";
    private static final String JWT = "eyJ.jwt.secreto";

    private final List<LogRecord> registros = new ArrayList<>();
    private final Logger logger = Logger.getLogger("br.unitins.tp1.resource");
    private Level nivelOriginal;
    private final Handler handler = new Handler() {
        @Override
        public void publish(LogRecord record) {
            registros.add(record);
        }

        @Override
        public void flush() {
        }

        @Override
        public void close() {
        }
    };

    @BeforeEach
    void capturarLogs() {
        nivelOriginal = logger.getLevel();
        logger.setLevel(Level.ALL);
        handler.setLevel(Level.ALL);
        logger.addHandler(handler);
    }

    @AfterEach
    void soltarLogs() {
        logger.removeHandler(handler);
        logger.setLevel(nivelOriginal);
    }

    private String texto(LogRecord r) {
        return new SimpleFormatter().formatMessage(r) + " " + r.getMessage();
    }

    private boolean houveLog(Level nivel, String trecho) {
        return registros.stream().anyMatch(r -> r.getLevel().intValue() == nivel.intValue() && texto(r).contains(trecho));
    }

    private void assertSemDadosSensiveis() {
        assertFalse(registros.isEmpty(), "nenhum log capturado");
        for (LogRecord r : registros) {
            String t = texto(r);
            for (String segredo : List.of(SENHA, NOVA_SENHA, TOKEN, EMAIL, JWT)) {
                assertFalse(t.contains(segredo), "log expõe dado sensível: " + t);
            }
        }
    }

    @Test
    @DisplayName("login, cadastro, senha e recuperação: logs sem senha, token, JWT ou e-mail")
    void fluxosSensiveis_naoRegistramSegredos() {
        Usuario usuario = Dados.cliente(5L);
        UsuarioLogadoService logado = mock(UsuarioLogadoService.class);
        when(logado.getId()).thenReturn(5L);

        AuthResource auth = new AuthResource();
        auth.authService = mock(AuthService.class);
        auth.jwtService = mock(JwtService.class);
        auth.recuperacaoSenhaService = mock(RecuperacaoSenhaService.class);
        when(auth.authService.autenticar("cliente5", SENHA)).thenReturn(usuario);
        when(auth.authService.autenticar("cliente5", "errada"))
                .thenThrow(new BusinessValidationException(Response.Status.UNAUTHORIZED, "Login ou senha inválidos"));
        when(auth.jwtService.gerarToken(usuario)).thenReturn(JWT);

        auth.login(new LoginDTO("cliente5", SENHA));
        assertThrows(BusinessValidationException.class, () -> auth.login(new LoginDTO("cliente5", "errada")));
        auth.esqueciSenha(new EsqueciSenhaDTO(EMAIL));
        auth.redefinirSenha(new RedefinirSenhaDTO(TOKEN, NOVA_SENHA));

        CadastroResource cadastro = new CadastroResource();
        cadastro.service = mock(UsuarioService.class);
        when(cadastro.service.cadastrarSimples(any())).thenReturn(usuario);
        cadastro.cadastrarSimples(new CadastroSimplesDTO("Pessoa", EMAIL, "cliente5", SENHA));

        ContaResource conta = new ContaResource();
        conta.service = mock(UsuarioService.class);
        conta.usuarioLogado = logado;
        conta.alterarSenha(new AlterarSenhaDTO(SENHA, NOVA_SENHA));

        assertSemDadosSensiveis();
        assertTrue(houveLog(Level.INFO, "Login realizado"), "login bem-sucedido deve ser INFO");
        assertTrue(houveLog(Level.WARNING, "Login recusado"), "login recusado deve ser WARN");
        assertTrue(houveLog(Level.INFO, "Senha alterada"), "alteração de senha deve ser INFO");
        assertTrue(houveLog(Level.INFO, "recuperação de senha"), "recuperação deve ser INFO");
    }

    @Test
    @DisplayName("o texto digitado no campo login (e-mail ou senha) não vai para o log")
    void campoLogin_naoERegistrado() {
        AuthResource auth = new AuthResource();
        auth.authService = mock(AuthService.class);
        when(auth.authService.autenticar(any(), any()))
                .thenThrow(new BusinessValidationException(Response.Status.UNAUTHORIZED, "Login ou senha inválidos"));

        assertThrows(BusinessValidationException.class, () -> auth.login(new LoginDTO(EMAIL, "errada")));
        assertThrows(BusinessValidationException.class, () -> auth.login(new LoginDTO(SENHA, "errada")));

        assertSemDadosSensiveis();
        assertTrue(houveLog(Level.WARNING, "Login recusado"), "login recusado deve continuar em WARN");
    }

    @Test
    @DisplayName("recusas de cadastro, edição e troca de senha são WARN, sem dados sensíveis")
    void recusas_emWarn() {
        BusinessValidationException recusa = new BusinessValidationException(Response.Status.CONFLICT, "motivo-teste");

        CadastroResource cadastro = new CadastroResource();
        cadastro.service = mock(UsuarioService.class);
        when(cadastro.service.cadastrarSimples(any())).thenThrow(recusa);
        when(cadastro.service.cadastrarCompleto(any())).thenThrow(recusa);

        ContaResource conta = new ContaResource();
        conta.service = mock(UsuarioService.class);
        conta.usuarioLogado = mock(UsuarioLogadoService.class);
        when(conta.usuarioLogado.getId()).thenReturn(5L);
        when(conta.service.atualizarDados(any(), any())).thenThrow(recusa);
        doThrow(recusa).when(conta.service).alterarSenha(any(), any());

        assertThrows(BusinessValidationException.class,
                () -> cadastro.cadastrarSimples(new CadastroSimplesDTO("Pessoa", EMAIL, "cliente5", SENHA)));
        assertThrows(BusinessValidationException.class, () -> cadastro.cadastrarCompleto(
                new CadastroCompletoDTO("Pessoa", EMAIL, "cliente5", SENHA, "12345678901", "63999990000", null)));
        assertThrows(BusinessValidationException.class,
                () -> conta.atualizar(new AtualizarUsuarioDTO("Pessoa", EMAIL, null, null)));
        assertThrows(BusinessValidationException.class,
                () -> conta.alterarSenha(new AlterarSenhaDTO(SENHA, NOVA_SENHA)));

        assertSemDadosSensiveis();
        for (String trecho : List.of("Cadastro simples recusado", "Cadastro completo recusado",
                "Atualização da conta recusada", "Alteração de senha recusada")) {
            assertTrue(houveLog(Level.WARNING, trecho), "faltou WARN: " + trecho);
        }
    }

    @Test
    @DisplayName("consultas são registradas em DEBUG")
    void consultas_emDebug() {
        ProdutoResource produtos = new ProdutoResource();
        produtos.service = mock(ProdutoService.class);
        when(produtos.service.buscar(any())).thenReturn(List.of());

        produtos.buscar("ddr4", null, null, null, 0, 12);

        assertTrue(houveLog(Level.FINE, "Busca de produtos"));
    }

    @ParameterizedTest
    @ValueSource(classes = { AuthResource.class, CadastroResource.class, ContaResource.class, EnderecoResource.class,
            ListaDesejoResource.class, PedidoResource.class, ProdutoResource.class, CategoriaResource.class,
            EstoqueResource.class, FabricanteResource.class, FornecedorResource.class, MemoriaResource.class })
    @DisplayName("todo resource tem um logger estático")
    void todoResourceTemLogger(Class<?> resource) throws Exception {
        Field log = resource.getDeclaredField("LOG");
        assertNotNull(log);
        assertTrue(Modifier.isStatic(log.getModifiers()));
    }
}
