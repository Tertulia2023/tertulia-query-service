package br.org.tertulia.query.contract;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class QueryResponseTest {

    @Test
    void shouldRepresentStructuredQueryResponse() {

        AnswerEvidence evidence = new AnswerEvidence(
                "EVIDENCE:evidencia-capacitacao-001",
                "Participação dos agricultores",
                "Lista que comprova a realização da capacitação",
                "ATTENDANCE_LIST"
        );

        AnswerSource source = new AnswerSource(
                "SOURCE:lista-presenca-001",
                "Lista de presença da capacitação",
                "ACPRM",
                "DOCUMENT"
        );

        AnswerConfidence confidence = new AnswerConfidence(
                true,
                "HIGH",
                "Evidência documental diretamente vinculada à atividade."
        );

        AnswerTrace trace = new AnswerTrace(
                List.of(
                        new AnswerTrace.Step(
                                "PROCESS:acao-210v",
                                "PROCESS",
                                "Execução da Ação 210V"
                        ),
                        new AnswerTrace.Step(
                                "ACTIVITY:capacitacao-agricultores",
                                "ACTIVITY",
                                "Capacitação dos agricultores"
                        )
                )
        );

        QueryResponse response = new QueryResponse(
                "query-210v-001",
                "A capacitação possui registro de realização.",
                List.of(evidence),
                List.of(source),
                confidence,
                trace,
                List.of(),
                List.of()
        );

        assertEquals(
                "query-210v-001",
                response.getRequestId()
        );
        assertEquals(
                "A capacitação possui registro de realização.",
                response.getAnswer()
        );
        assertSame(
                evidence,
                response.getEvidences().get(0)
        );
        assertSame(
                source,
                response.getSources().get(0)
        );
        assertSame(
                confidence,
                response.getConfidence()
        );
        assertSame(
                trace,
                response.getTrace()
        );
    }

    @Test
    void shouldExposeImmutableCollections() {

        QueryResponse response = new QueryResponse(
                "query-001",
                "Knowledge found.",
                List.of(),
                List.of(),
                new AnswerConfidence(false, null, null),
                new AnswerTrace(List.of()),
                List.of(),
                List.of()
        );

        assertThrows(
                UnsupportedOperationException.class,
                () -> response.getEvidences().add(
                        new AnswerEvidence(
                                "EVIDENCE:001",
                                "Evidence",
                                "Description",
                                "DOCUMENT"
                        )
                )
        );
    }

    @Test
    void shouldRejectInvalidResponse() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new QueryResponse(
                        "",
                        "Answer",
                        List.of(),
                        List.of(),
                        new AnswerConfidence(false, null, null),
                        new AnswerTrace(List.of()),
                        List.of(),
                        List.of()
                )
        );

        assertThrows(
                NullPointerException.class,
                () -> new QueryResponse(
                        "query-001",
                        "Answer",
                        null,
                        List.of(),
                        new AnswerConfidence(false, null, null),
                        new AnswerTrace(List.of()),
                        List.of(),
                        List.of()
                )
        );
    }
}