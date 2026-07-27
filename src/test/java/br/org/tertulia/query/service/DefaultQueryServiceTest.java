package br.org.tertulia.query.service;

import br.org.tertulia.kernel.DefaultKnowledgeActivity;
import br.org.tertulia.kernel.DefaultKnowledgeEvidence;
import br.org.tertulia.kernel.DefaultKnowledgeLink;
import br.org.tertulia.kernel.DefaultKnowledgeProcess;
import br.org.tertulia.kernel.DefaultKnowledgeProcessReconstructor;
import br.org.tertulia.kernel.DefaultKnowledgeSource;
import br.org.tertulia.kernel.EvidenceType;
import br.org.tertulia.kernel.InMemoryKnowledgeGraph;
import br.org.tertulia.kernel.KnowledgeActivity;
import br.org.tertulia.kernel.KnowledgeDomain;
import br.org.tertulia.kernel.KnowledgeEvidence;
import br.org.tertulia.kernel.KnowledgeLinkType;
import br.org.tertulia.kernel.KnowledgeProcess;
import br.org.tertulia.kernel.KnowledgeSource;
import br.org.tertulia.query.contract.AnswerConfidence;
import br.org.tertulia.query.contract.AnswerTrace;
import br.org.tertulia.query.contract.QueryContext;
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
    void shouldRouteSupportedIntentsToRealHandlers() {

        InMemoryKnowledgeGraph graph =
                graphWithEvidence();

        DefaultQueryService service =
                new DefaultQueryService(
                        graph,
                        new DefaultKnowledgeProcessReconstructor(
                                graph
                        )
                );

        QueryResponse occurrence =
                service.execute(
                        request(
                                QueryIntent.VERIFY_OCCURRENCE,
                                "capacitacao-agricultores",
                                "acao-210v"
                        )
                );

        QueryResponse evidence =
                service.execute(
                        request(
                                QueryIntent.FIND_EVIDENCE,
                                "capacitacao-agricultores",
                                "acao-210v"
                        )
                );

        assertEquals(
                1,
                occurrence.getEvidences().size()
        );

        assertEquals(
                1,
                evidence.getEvidences().size()
        );

        assertEquals(
                "EVIDENCE:evidencia-capacitacao-001",
                occurrence.getEvidences()
                        .get(0)
                        .getReference()
        );

        assertEquals(
                "EVIDENCE:evidencia-capacitacao-001",
                evidence.getEvidences()
                        .get(0)
                        .getReference()
        );
    }

    @Test
    void shouldResolveHumanReadableReferencesThroughGenericEntryPoint() {

        InMemoryKnowledgeGraph graph =
                graphWithEvidence();

        DefaultQueryService service =
                new DefaultQueryService(
                        graph,
                        new DefaultKnowledgeProcessReconstructor(
                                graph
                        )
                );

        QueryResponse occurrence =
                service.execute(
                        request(
                                QueryIntent.VERIFY_OCCURRENCE,
                                "  CAPACITAÇÃO dos agricultores  ",
                                "  EXECUÇÃO da ação 210v  "
                        )
                );

        QueryResponse evidence =
                service.execute(
                        request(
                                QueryIntent.FIND_EVIDENCE,
                                "Capacitação dos agricultores",
                                "Execução da Ação 210V"
                        )
                );

        QueryResponse source =
                service.execute(
                        request(
                                QueryIntent.IDENTIFY_SOURCE,
                                "Capacitação dos agricultores",
                                "Execução da Ação 210V"
                        )
                );

        assertEquals(
                1,
                occurrence.getEvidences().size()
        );

        assertEquals(
                1,
                evidence.getEvidences().size()
        );

        assertEquals(
                1,
                source.getSources().size()
        );

        assertEquals(
                "EVIDENCE:evidencia-capacitacao-001",
                occurrence.getEvidences()
                        .get(0)
                        .getReference()
        );

        assertEquals(
                "EVIDENCE:evidencia-capacitacao-001",
                evidence.getEvidences()
                        .get(0)
                        .getReference()
        );

        assertEquals(
                "SOURCE:lista-presenca-001",
                source.getSources()
                        .get(0)
                        .getReference()
        );
    }

    @Test
    void shouldRouteIdentifySourceThroughGenericEntryPoint() {

        InMemoryKnowledgeGraph graph =
                graphWithEvidence();

        DefaultQueryService service =
                new DefaultQueryService(
                        graph,
                        new DefaultKnowledgeProcessReconstructor(
                                graph
                        )
                );

        QueryResponse response =
                service.execute(
                        request(
                                QueryIntent.IDENTIFY_SOURCE,
                                "capacitacao-agricultores",
                                "acao-210v"
                        )
                );

        assertEquals(
                1,
                response.getEvidences().size()
        );

        assertEquals(
                1,
                response.getSources().size()
        );

        assertEquals(
                "SOURCE:lista-presenca-001",
                response.getSources()
                        .get(0)
                        .getReference()
        );

        assertEquals(
                List.of(
                        "PROCESS",
                        "ACTIVITY",
                        "EVIDENCE",
                        "SOURCE"
                ),
                response.getTrace()
                        .getSteps()
                        .stream()
                        .map(step -> step.getType())
                        .toList()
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

    private static QueryRequest request(
            QueryIntent intent,
            String subject,
            String processReference
    ) {
        return new QueryRequest(
                "query-integration-001",
                subject,
                intent,
                new QueryContext(
                        processReference,
                        null
                )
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

    private static InMemoryKnowledgeGraph
    graphWithEvidence() {

        KnowledgeDomain domain =
                new KnowledgeDomain(
                        "Desenvolvimento Rural",
                        "Comunidade da Uruba - Mataraca/PB",
                        "desenvolvimento-rural/acao-210v",
                        "ACTIVE",
                        "1.0"
                );

        KnowledgeProcess process =
                new DefaultKnowledgeProcess(
                        "acao-210v",
                        "Execução da Ação 210V",
                        "Estruturação produtiva da comunidade da Uruba",
                        domain
                );

        KnowledgeActivity activity =
                new DefaultKnowledgeActivity(
                        "capacitacao-agricultores",
                        "Capacitação dos agricultores",
                        "Capacitação prevista no processo",
                        process
                );

        KnowledgeSource source =
                new DefaultKnowledgeSource(
                        "lista-presenca-001",
                        "Lista de presença da capacitação",
                        "Equipe técnica",
                        "ACPRM",
                        "2026",
                        "Desenvolvimento Rural",
                        "DOCUMENT"
                );

        KnowledgeEvidence evidence =
                new DefaultKnowledgeEvidence(
                        "evidencia-capacitacao-001",
                        "Participação dos agricultores",
                        "Lista que comprova a realização da capacitação",
                        EvidenceType.ATTENDANCE_LIST,
                        activity,
                        source
                );

        InMemoryKnowledgeGraph graph =
                new InMemoryKnowledgeGraph();

        graph.addLink(
                new DefaultKnowledgeLink(
                        process,
                        KnowledgeLinkType.HAS_ACTIVITY,
                        activity
                )
        );

        graph.addLink(
                new DefaultKnowledgeLink(
                        activity,
                        KnowledgeLinkType.PRODUCES_EVIDENCE,
                        evidence
                )
        );

        graph.addLink(
                new DefaultKnowledgeLink(
                        evidence,
                        KnowledgeLinkType.USES_SOURCE,
                        source
                )
        );

        return graph;
    }
}