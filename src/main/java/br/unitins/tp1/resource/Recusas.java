package br.unitins.tp1.resource;

import java.util.function.Supplier;

import org.jboss.logging.Logger;

import br.unitins.tp1.exception.BusinessValidationException;

/** Registra em WARN as operações recusadas por regra de negócio, no logger do próprio resource. */
final class Recusas {

    private Recusas() {
    }

    static <T> T comRetorno(Logger log, String operacao, Supplier<T> acao) {
        try {
            return acao.get();
        } catch (BusinessValidationException e) {
            log.warnf("Operação recusada (%s): motivo=%s", operacao, e.getMessage());
            throw e;
        }
    }

    static void semRetorno(Logger log, String operacao, Runnable acao) {
        comRetorno(log, operacao, () -> {
            acao.run();
            return null;
        });
    }
}
