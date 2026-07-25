package br.org.tertulia.query.service;

import br.org.tertulia.query.contract.AnswerConfidence;
import br.org.tertulia.query.contract.AnswerTrace;
import br.org.tertulia.query.contract.QueryIntent;
import br.org.tertulia.query.contract.QueryRequest;
import br.org.tertulia.query.contract.QueryResponse;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DefaultQueryServiceTest {

    @Test
    void shouldDispatchRequestByIntent() {

        QueryResponse expected =
                response("query-001");

        QueryService verifyOccurrence =
                request -> expected;

        DefaultQueryService service =
                new DefaultQueryService(
                        Map.of(
                                QueryIntent.VERIFY_OCCURRENCE,
                                verifyOccurrence
                        )
                );

        QueryResponse actual =
                service.execute(
                        request(
                                QueryIntent.VERIFY_OCCURRENCE
                        )
                );

        assertSame(expected, actual);
    }

    @Test
    void shouldSupportIndependentIntentHandlers() {

        QueryResponse occurrence =
                response("occurrence");

        QueryResponse evidence =
                response("evidence");

        DefaultQueryService service =
                new DefaultQueryService(
                        Map.of(
                                QueryIntent.VERIFY_OCCURRENCE,
                                request -> occurrence,
                                QueryIntent.FIND_EVIDENCE,
                                request -> evidence
                        )
                );

        assertSame(
                occurrence,
                service.execute(
                        request(
                                QueryIntent.VERIFY_OCCURRENCE
                        )
                )
        );

        assertSame(
                evidence,
                service.execute(
                        request(
                                QueryIntent.FIND_EVIDENCE
                        )
                )
        );
    }

    @Test
    void shouldRejectUnsupportedIntent() {

        DefaultQueryService service =
                new DefaultQueryService(
                        Map.of()
                );

        assertThrows(
                IllegalArgumentException.class,
                () -> service.execute(
                        request(
                                QueryIntent.FIND_EVIDENCE
                        )
                )
        );
    }

    @Test
    void shouldRejectNullRequest() {

        DefaultQueryService service =
                new DefaultQueryService(
                        Map.of()
                );

        assertThrows(
                NullPointerException.class,
                () -> service.execute(null)
        );
    }

    private static QueryRequest request(
            QueryIntent intent
    ) {
        return new QueryRequest(
                "query-001",
                "subject-001",
                intent,
                null
        );
    }

    private static QueryResponse response(
            String requestId
    ) {
        return new QueryResponse(
                requestId,
                "Answer",
                List.of(),
                List.of(),
                new AnswerConfidence(
                        false,
                        null,
                        null
                ),
                new AnswerTrace(List.of()),
                List.of(),
                List.of()
        );
    }
}