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
import br.org.tertulia.query.contract.QueryContext;
import br.org.tertulia.query.contract.QueryIntent;
import br.org.tertulia.query.contract.QueryRequest;
import br.org.tertulia.query.contract.QueryResponse;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FindEvidenceQueryServiceTest {

    @Test
    void shouldFindEvidenceAndSourceUsingKernel() {

        InMemoryKnowledgeGraph graph =
                graphWithEvidence();

        QueryResponse response =
                service(graph).execute(
                        request(
                                "capacitacao-agricultores",
                                "acao-210v"
                        )
                );

        assertEquals(1, response.getEvidences().size());

        assertEquals(
                "EVIDENCE:evidencia-capacitacao-001",
                response.getEvidences()
                        .get(0)
                        .getReference()
        );

        assertEquals(
                "ATTENDANCE_LIST",
                response.getEvidences()
                        .get(0)
                        .getType()
        );

        assertEquals(1, response.getSources().size());

        assertEquals(
                "ACPRM",
                response.getSources()
                        .get(0)
                        .getOrigin()
        );

        assertFalse(
                response.getConfidence().isEvaluated()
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

        assertTrue(response.getLimitations().isEmpty());
    }

    @Test
    void shouldReturnValidResponseWhenEvidenceDoesNotExist() {

        InMemoryKnowledgeGraph graph =
                graphWithoutEvidence();

        QueryResponse response =
                service(graph).execute(
                        request(
                                "capacitacao-agricultores",
                                "acao-210v"
                        )
                );

        assertTrue(response.getEvidences().isEmpty());
        assertTrue(response.getSources().isEmpty());
        assertFalse(response.getLimitations().isEmpty());

        assertEquals(
                2,
                response.getTrace()
                        .getSteps()
                        .size()
        );
    }

    @Test
    void shouldNotResolveEvidenceFromDifferentProcess() {

        InMemoryKnowledgeGraph graph =
                graphWithEvidence();

        QueryResponse response =
                service(graph).execute(
                        request(
                                "capacitacao-agricultores",
                                "outro-processo"
                        )
                );

        assertTrue(response.getEvidences().isEmpty());
        assertFalse(response.getLimitations().isEmpty());
    }

    @Test
    void shouldRequireProcessReference() {

        InMemoryKnowledgeGraph graph =
                graphWithEvidence();

        QueryRequest request =
                new QueryRequest(
                        "query-evidence-001",
                        "capacitacao-agricultores",
                        QueryIntent.FIND_EVIDENCE,
                        null
                );

        QueryResponse response =
                service(graph).execute(request);

        assertTrue(response.getEvidences().isEmpty());
        assertFalse(response.getLimitations().isEmpty());
    }

    @Test
    void shouldRejectUnsupportedIntent() {

        InMemoryKnowledgeGraph graph =
                graphWithEvidence();

        QueryRequest request =
                new QueryRequest(
                        "query-evidence-001",
                        "capacitacao-agricultores",
                        QueryIntent.VERIFY_OCCURRENCE,
                        new QueryContext(
                                "acao-210v",
                                null
                        )
                );

        assertThrows(
                IllegalArgumentException.class,
                () -> service(graph).execute(request)
        );
    }

    private static FindEvidenceQueryService service(
            InMemoryKnowledgeGraph graph
    ) {
        return new FindEvidenceQueryService(
                graph,
                new DefaultKnowledgeProcessReconstructor(
                        graph
                )
        );
    }

    private static QueryRequest request(
            String subject,
            String processReference
    ) {
        return new QueryRequest(
                "query-evidence-001",
                subject,
                QueryIntent.FIND_EVIDENCE,
                new QueryContext(
                        processReference,
                        null
                )
        );
    }

    private static InMemoryKnowledgeGraph
    graphWithoutEvidence() {

        KnowledgeDomain domain = domain();
        KnowledgeProcess process = process(domain);
        KnowledgeActivity activity = activity(process);

        InMemoryKnowledgeGraph graph =
                new InMemoryKnowledgeGraph();

        graph.addLink(
                new DefaultKnowledgeLink(
                        process,
                        KnowledgeLinkType.HAS_ACTIVITY,
                        activity
                )
        );

        return graph;
    }

    private static InMemoryKnowledgeGraph
    graphWithEvidence() {

        KnowledgeDomain domain = domain();
        KnowledgeProcess process = process(domain);
        KnowledgeActivity activity = activity(process);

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

    private static KnowledgeDomain domain() {
        return new KnowledgeDomain(
                "Desenvolvimento Rural",
                "Comunidade da Uruba - Mataraca/PB",
                "desenvolvimento-rural/acao-210v",
                "ACTIVE",
                "1.0"
        );
    }

    private static KnowledgeProcess process(
            KnowledgeDomain domain
    ) {
        return new DefaultKnowledgeProcess(
                "acao-210v",
                "Execução da Ação 210V",
                "Estruturação produtiva da comunidade da Uruba",
                domain
        );
    }

    private static KnowledgeActivity activity(
            KnowledgeProcess process
    ) {
        return new DefaultKnowledgeActivity(
                "capacitacao-agricultores",
                "Capacitação dos agricultores",
                "Capacitação prevista no processo",
                process
        );
    }
}