package br.org.tertulia.query.contract;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AnswerSourceTest {

    @Test
    void shouldRepresentSourceProjection() {

        AnswerSource source = new AnswerSource(
                "SOURCE:lista-presenca-001",
                "Lista de presença da capacitação",
                "ACPRM",
                "DOCUMENT"
        );

        assertEquals(
                "SOURCE:lista-presenca-001",
                source.getReference()
        );
        assertEquals(
                "Lista de presença da capacitação",
                source.getTitle()
        );
        assertEquals(
                "ACPRM",
                source.getOrigin()
        );
        assertEquals(
                "DOCUMENT",
                source.getType()
        );
    }

    @Test
    void shouldRejectInvalidSourceProjection() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new AnswerSource(
                        "SOURCE:001",
                        " ",
                        "ACPRM",
                        "DOCUMENT"
                )
        );
    }
}