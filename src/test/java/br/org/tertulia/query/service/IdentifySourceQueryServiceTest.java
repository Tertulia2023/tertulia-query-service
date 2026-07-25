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

class IdentifySourceQueryServiceTest {

    @Test
    void shouldIdentifySourceThroughEvidence() {

        InMemoryKnowledgeGraph graph =
                graphWithSource();

        QueryResponse response =
                service(graph).execute(
                        request(
                                "capacitacao-agricultores",
                                "acao-210v"
                        )
                );

        assertEquals(1, response.getEvidences().size());
        assertEquals(1, response.getSources().size());

        assertEquals(
                "SOURCE:lista-presenca-001",
                response.getSources()
                        .get(0)
                        .getReference()
        );

        assertEquals(
                "ACPRM",
                response.getSources()
                        .get(0)
                        .getOrigin()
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

        assertFalse(
                response.getConfidence().isEvaluated()
        );

        assertTrue(
                response.getLimitations().isEmpty()
        );
    }

    @Test
    void shouldRepresentEvidenceWithoutInventingSource() {

        InMemoryKnowledgeGraph graph =
                graphWithEvidenceWithoutSource();

        QueryResponse response =
                service(graph).execute(
                        request(
                                "capacitacao-agricultores",
                                "acao-210v"
                        )
                );

        assertEquals(1, response.getEvidences().size());
        assertTrue(response.getSources().isEmpty());
        assertFalse(response.getLimitations().isEmpty());

        assertEquals(
                List.of(
                        "PROCESS",
                        "ACTIVITY",
                        "EVIDENCE"
                ),
                response.getTrace()
                        .getSteps()
                        .stream()
                        .map(step -> step.getType())
                        .toList()
        );
    }

    @Test
    void shouldNotResolveSourceFromDifferentProcess() {

        InMemoryKnowledgeGraph graph =
                graphWithSource();

        QueryResponse response =
                service(graph).execute(
                        request(
                                "capacitacao-agricultores",
                                "outro-processo"
                        )
                );

        assertTrue(response.getSources().isEmpty());
        assertFalse(response.getLimitations().isEmpty());
    }

    @Test
    void shouldRequireProcessReference() {

        InMemoryKnowledgeGraph graph =
                graphWithSource();

        QueryRequest request =
                new QueryRequest(
                        "query-source-001",
                        "capacitacao-agricultores",
                        QueryIntent.IDENTIFY_SOURCE,
                        null
                );

        QueryResponse response =
                service(graph).execute(request);

        assertTrue(response.getSources().isEmpty());
        assertFalse(response.getLimitations().isEmpty());
    }

    @Test
    void shouldRejectUnsupportedIntent() {

        InMemoryKnowledgeGraph graph =
                graphWithSource();

        QueryRequest request =
                new QueryRequest(
                        "query-source-001",
                        "capacitacao-agricultores",
                        QueryIntent.FIND_EVIDENCE,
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

    private static IdentifySourceQueryService service(
            InMemoryKnowledgeGraph graph
    ) {
        return new IdentifySourceQueryService(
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
                "query-source-001",
                subject,
                QueryIntent.IDENTIFY_SOURCE,
                new QueryContext(
                        processReference,
                        null
                )
        );
    }

    private static InMemoryKnowledgeGraph
    graphWithEvidenceWithoutSource() {

        KnowledgeDomain domain = domain();
        KnowledgeProcess process = process(domain);
        KnowledgeActivity activity = activity(process);

        KnowledgeEvidence evidence =
                new DefaultKnowledgeEvidence(
                        "evidencia-capacitacao-001",
                        "Participação dos agricultores",
                        "Registro da realização da capacitação",
                        EvidenceType.ATTENDANCE_LIST,
                        activity,
                        null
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

        return graph;
    }

    private static InMemoryKnowledgeGraph
    graphWithSource() {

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