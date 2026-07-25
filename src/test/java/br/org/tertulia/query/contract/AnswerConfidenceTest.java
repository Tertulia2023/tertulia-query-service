package br.org.tertulia.query.contract;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AnswerConfidenceTest {

    @Test
    void shouldRepresentEvaluatedConfidence() {

        AnswerConfidence confidence = new AnswerConfidence(
                true,
                "HIGH",
                "Evidência documental diretamente vinculada à atividade."
        );

        assertTrue(confidence.isEvaluated());
        assertEquals(
                "HIGH",
                confidence.getLevel().orElseThrow()
        );
        assertEquals(
                "Evidência documental diretamente vinculada à atividade.",
                confidence.getJustification().orElseThrow()
        );
    }

    @Test
    void shouldRepresentNonEvaluatedConfidence() {

        AnswerConfidence confidence =
                new AnswerConfidence(false, null, null);

        assertFalse(confidence.isEvaluated());
        assertFalse(confidence.getLevel().isPresent());
        assertFalse(confidence.getJustification().isPresent());
    }

    @Test
    void shouldRejectInconsistentConfidence() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new AnswerConfidence(
                        true,
                        "",
                        "Justification"
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new AnswerConfidence(
                        false,
                        "HIGH",
                        null
                )
        );
    }
}