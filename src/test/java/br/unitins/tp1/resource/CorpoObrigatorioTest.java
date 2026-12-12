package br.unitins.tp1.resource;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.lang.reflect.Method;
import java.lang.reflect.Parameter;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

/** Sem @NotNull, uma requisição sem corpo passa pelo @Valid e termina em erro 500. */
class CorpoObrigatorioTest {

    @ParameterizedTest
    @ValueSource(classes = { AuthResource.class, CadastroResource.class, ContaResource.class, EnderecoResource.class,
            PedidoResource.class, CategoriaResource.class, EstoqueResource.class, FabricanteResource.class,
            FornecedorResource.class, MemoriaResource.class })
    @DisplayName("todo corpo validado com @Valid também é obrigatório")
    void corpoValidadoEObrigatorio(Class<?> resource) {
        for (Method metodo : resource.getDeclaredMethods()) {
            for (Parameter parametro : metodo.getParameters()) {
                if (parametro.isAnnotationPresent(Valid.class)) {
                    assertNotNull(parametro.getAnnotation(NotNull.class),
                            resource.getSimpleName() + "." + metodo.getName() + " aceita corpo ausente");
                }
            }
        }
    }
}
