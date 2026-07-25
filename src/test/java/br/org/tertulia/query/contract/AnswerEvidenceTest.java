package br.org.tertulia.query.contract;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AnswerEvidenceTest {

    @Test
    void shouldRepresentEvidenceProjection() {

        AnswerEvidence evidence = new AnswerEvidence(
                "EVIDENCE:evidencia-capacitacao-001",
                "Participação dos agricultores",
                "Lista que comprova a realização da capacitação",
                "ATTENDANCE_LIST"
        );

        assertEquals(
                "EVIDENCE:evidencia-capacitacao-001",
                evidence.getReference()
        );
        assertEquals(
                "Participação dos agricultores",
                evidence.getTitle()
        );
        assertEquals(
                "Lista que comprova a realização da capacitação",
                evidence.getDescription()
        );
        assertEquals(
                "ATTENDANCE_LIST",
                evidence.getType()
        );
    }

    @Test
    void shouldRejectInvalidEvidenceProjection() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new AnswerEvidence(
                        "",
                        "Evidence",
                        "Description",
                        "DOCUMENT"
                )
        );
    }
}