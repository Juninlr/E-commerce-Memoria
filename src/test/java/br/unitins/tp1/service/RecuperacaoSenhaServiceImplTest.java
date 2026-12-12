package br.unitins.tp1.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import br.unitins.tp1.Dados;
import br.unitins.tp1.exception.BusinessValidationException;
import br.unitins.tp1.model.RecuperacaoSenha;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.repository.RecuperacaoSenhaRepository;
import br.unitins.tp1.repository.UsuarioRepository;
import io.quarkus.mailer.Mail;
import io.quarkus.mailer.Mailer;

class RecuperacaoSenhaServiceImplTest {

    private static final HashService HASH = new HashService();

    private RecuperacaoSenhaServiceImpl service;
    private UsuarioRepository usuarioRepository;
    private RecuperacaoSenhaRepository repository;
    private Mailer mailer;
    private Usuario cliente;
    private RecuperacaoSenha salva;

    @BeforeEach
    void setUp() {
        usuarioRepository = mock(UsuarioRepository.class);
        repository = mock(RecuperacaoSenhaRepository.class);
        mailer = mock(Mailer.class);
        service = new RecuperacaoSenhaServiceImpl();
        service.usuarioRepository = usuarioRepository;
        service.repository = repository;
        service.hashService = HASH;
        service.mailer = mailer;
        service.validadeMinutos = 30;

        cliente = Dados.cliente(5L);
        cliente.setSenha(HASH.gerarHash("senhaAntiga"));
        when(usuarioRepository.findByEmail("cliente5@email.com")).thenReturn(Optional.of(cliente));
        when(usuarioRepository.findByEmail("ninguem@email.com")).thenReturn(Optional.empty());

        // simula o banco: guarda a solicitação persistida e a encontra pelo hash
        doAnswer(i -> salva = i.getArgument(0)).when(repository).persist(any(RecuperacaoSenha.class));
        when(repository.findByTokenHash(anyString()))
                .thenAnswer(i -> salva != null && salva.getTokenHash().equals(i.getArgument(0)) ? salva : null);
    }

    /** Lê o token do e-mail enviado. */
    private String tokenEnviado() {
        ArgumentCaptor<Mail> mail = ArgumentCaptor.forClass(Mail.class);
        verify(mailer).send(mail.capture());
        assertEquals("cliente5@email.com", mail.getValue().getTo().get(0));
        Matcher m = Pattern.compile("^([A-Za-z0-9_-]{43})$", Pattern.MULTILINE).matcher(mail.getValue().getText());
        assertTrue(m.find(), "o e-mail deveria conter o token");
        return m.group(1);
    }

    @Test
    @DisplayName("solicitar: e-mail cadastrado recebe token; banco guarda só o hash, com validade de 30 min")
    void solicitar_emailCadastrado() {
        service.solicitar(" cliente5@email.com ");

        String token = tokenEnviado();
        assertNotNull(salva);
        assertFalse(salva.getTokenHash().contains(token));
        assertEquals(RecuperacaoSenhaServiceImpl.sha256(token), salva.getTokenHash());
        assertTrue(salva.getExpiraEm().isAfter(LocalDateTime.now().plusMinutes(29)));
        verify(repository).invalidarAbertos(any(), any());
    }

    @Test
    @DisplayName("solicitar: e-mail não cadastrado não envia nada e não lança erro")
    void solicitar_emailInexistente() {
        service.solicitar("ninguem@email.com");

        verify(mailer, never()).send(any(Mail[].class));
        verify(repository, never()).persist(any(RecuperacaoSenha.class));
    }

    @Test
    @DisplayName("redefinir: token válido troca a senha e não pode ser usado de novo")
    void redefinir_tokenValido() {
        service.solicitar("cliente5@email.com");
        String token = tokenEnviado();

        service.redefinir(token, "senhaNova1");

        assertTrue(HASH.verificar("senhaNova1", cliente.getSenha()));
        assertNotNull(salva.getUtilizadoEm());
        assertThrows(BusinessValidationException.class, () -> service.redefinir(token, "outraSenha"));
    }

    @Test
    @DisplayName("redefinir: token expirado retorna 400 e mantém a senha")
    void redefinir_tokenExpirado() {
        service.solicitar("cliente5@email.com");
        String token = tokenEnviado();
        salva.setExpiraEm(LocalDateTime.now().minusMinutes(1));

        BusinessValidationException ex = assertThrows(BusinessValidationException.class,
                () -> service.redefinir(token, "senhaNova1"));
        assertEquals(RecuperacaoSenhaServiceImpl.TOKEN_INVALIDO, ex.getMessage());
        assertTrue(HASH.verificar("senhaAntiga", cliente.getSenha()));
    }

    @Test
    @DisplayName("redefinir: token inventado retorna 400")
    void redefinir_tokenInexistente() {
        assertThrows(BusinessValidationException.class, () -> service.redefinir("token-falso", "senhaNova1"));
    }
}
