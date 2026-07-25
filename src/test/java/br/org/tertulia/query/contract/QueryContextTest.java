package br.org.tertulia.query.contract;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class QueryContextTest {

    @Test
    void shouldRepresentOptionalQueryContext() {

        QueryContext context = new QueryContext(
                "acao-210v",
                "desenvolvimento-rural/acao-210v"
        );

        assertEquals(
                "acao-210v",
                context.getProcessReference().orElseThrow()
        );

        assertEquals(
                "desenvolvimento-rural/acao-210v",
                context.getDomainReference().orElseThrow()
        );
    }

    @Test
    void shouldAllowAbsentContextReferences() {

        QueryContext context =
                new QueryContext(null, null);

        assertFalse(
                context.getProcessReference().isPresent()
        );

        assertFalse(
                context.getDomainReference().isPresent()
        );
    }

    @Test
    void shouldRejectBlankContextReference() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new QueryContext(" ", null)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new QueryContext(null, "")
        );
    }
}