package br.unitins.tp1.resource;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import jakarta.annotation.security.RolesAllowed;

/** Os 5 CRUDs são administrativos: toda a classe exige o perfil ADM no token. */
class AutorizacaoCrudTest {

    @ParameterizedTest
    @ValueSource(classes = { CategoriaResource.class, EstoqueResource.class, FabricanteResource.class,
            FornecedorResource.class, MemoriaResource.class })
    void crudExigePerfilAdm(Class<?> resource) {
        RolesAllowed roles = resource.getAnnotation(RolesAllowed.class);
        assertNotNull(roles, resource.getSimpleName() + " deveria exigir autenticação");
        assertArrayEquals(new String[] { "ADM" }, roles.value());
    }
}
