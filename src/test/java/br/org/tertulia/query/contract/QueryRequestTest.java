package br.org.tertulia.query.contract;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class QueryRequestTest {

    @Test
    void shouldRepresentStructuredQueryRequest() {

        QueryContext context = new QueryContext(
                "acao-210v",
                "desenvolvimento-rural/acao-210v"
        );

        QueryRequest request = new QueryRequest(
                "query-210v-001",
                "capacitacao-agricultores",
                QueryIntent.VERIFY_OCCURRENCE,
                context
        );

        assertEquals(
                "query-210v-001",
                request.getId()
        );

        assertEquals(
                "capacitacao-agricultores",
                request.getSubject()
        );

        assertEquals(
                QueryIntent.VERIFY_OCCURRENCE,
                request.getIntent()
        );

        assertSame(
                context,
                request.getContext().orElseThrow()
        );
    }

    @Test
    void shouldAllowRequestWithoutContext() {

        QueryRequest request = new QueryRequest(
                "query-001",
                "atividade-001",
                QueryIntent.FIND_EVIDENCE,
                null
        );

        assertFalse(
                request.getContext().isPresent()
        );
    }

    @Test
    void shouldRejectInvalidRequiredFields() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new QueryRequest(
                        "",
                        "atividade-001",
                        QueryIntent.FIND_EVIDENCE,
                        null
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new QueryRequest(
                        "query-001",
                        " ",
                        QueryIntent.FIND_EVIDENCE,
                        null
                )
        );

        assertThrows(
                NullPointerException.class,
                () -> new QueryRequest(
                        "query-001",
                        "atividade-001",
                        null,
                        null
                )
        );
    }
}