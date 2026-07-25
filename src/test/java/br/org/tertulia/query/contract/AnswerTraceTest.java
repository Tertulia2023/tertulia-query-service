package br.org.tertulia.query.contract;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AnswerTraceTest {

    @Test
    void shouldRepresentOrderedTrace() {

        AnswerTrace.Step process = new AnswerTrace.Step(
                "PROCESS:acao-210v",
                "PROCESS",
                "Execução da Ação 210V"
        );

        AnswerTrace.Step activity = new AnswerTrace.Step(
                "ACTIVITY:capacitacao-agricultores",
                "ACTIVITY",
                "Capacitação dos agricultores"
        );

        AnswerTrace trace =
                new AnswerTrace(List.of(process, activity));

        assertEquals(2, trace.getSteps().size());
        assertEquals(
                "PROCESS:acao-210v",
                trace.getSteps().get(0).getReference()
        );
        assertEquals(
                "Capacitação dos agricultores",
                trace.getSteps().get(1).getLabel()
        );
    }

    @Test
    void shouldExposeImmutableTrace() {

        AnswerTrace trace = new AnswerTrace(
                List.of(
                        new AnswerTrace.Step(
                                "PROCESS:acao-210v",
                                "PROCESS",
                                "Execução da Ação 210V"
                        )
                )
        );

        assertThrows(
                UnsupportedOperationException.class,
                () -> trace.getSteps().add(
                        new AnswerTrace.Step(
                                "ACTIVITY:001",
                                "ACTIVITY",
                                "Activity"
                        )
                )
        );
    }

    @Test
    void shouldRejectInvalidTrace() {

        assertThrows(
                NullPointerException.class,
                () -> new AnswerTrace(null)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new AnswerTrace.Step(
                        "",
                        "PROCESS",
                        "Process"
                )
        );
    }
}