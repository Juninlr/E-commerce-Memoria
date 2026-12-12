package br.unitins.tp1.resource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import org.jboss.logging.Logger;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import br.unitins.tp1.exception.BusinessValidationException;
import jakarta.ws.rs.core.Response;

class RecusasCrudLogTest {

    private final Logger log = mock(Logger.class);

    @Test
    @DisplayName("recusa de regra de negócio gera WARN e a exceção continua a mesma")
    void recusa_geraWarn() {
        BusinessValidationException recusa = new BusinessValidationException(Response.Status.CONFLICT, "CNPJ repetido");

        BusinessValidationException lancada = assertThrows(BusinessValidationException.class,
                () -> Recusas.semRetorno(log, "Cadastro de Fabricante", () -> {
                    throw recusa;
                }));

        assertSame(recusa, lancada);
        verify(log).warnf(anyString(), any(Object.class), any(Object.class));
    }

    @Test
    @DisplayName("operação aceita devolve o resultado e não gera WARN")
    void sucesso_naoGeraWarn() {
        assertEquals("ok", Recusas.comRetorno(log, "Cadastro de Categoria", () -> "ok"));
        verifyNoInteractions(log);
    }
}
