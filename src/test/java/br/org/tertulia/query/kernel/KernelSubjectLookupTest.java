package br.org.tertulia.query.kernel;

import br.org.tertulia.kernel.EvidenceType;
import br.org.tertulia.kernel.InMemoryKnowledgeGraph;
import br.org.tertulia.kernel.IndicatorUnit;
import br.org.tertulia.kernel.KnowledgeActivity;
import br.org.tertulia.kernel.KnowledgeDecision;
import br.org.tertulia.kernel.KnowledgeEvidence;
import br.org.tertulia.kernel.KnowledgeIndicator;
import br.org.tertulia.kernel.KnowledgeLesson;
import br.org.tertulia.kernel.KnowledgeNode;
import br.org.tertulia.kernel.KnowledgeNodeType;
import br.org.tertulia.kernel.KnowledgeProcess;
import br.org.tertulia.kernel.KnowledgeSource;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class KernelSubjectLookupTest {

    @Test
    void shouldFindSubjectByExactNodeId() {

        InMemoryKnowledgeGraph graph =
                new InMemoryKnowledgeGraph();

        KnowledgeNode activity =
                activity(
                        "capacitacao-agricultores",
                        "Capacitação dos agricultores"
                );

        graph.addNode(activity);

        KernelSubjectLookup lookup =
                new KernelSubjectLookup(graph);

        List<KnowledgeNode> result =
                lookup.findCandidates(
                        "capacitacao-agricultores"
                );

        assertEquals(1, result.size());
        assertEquals(
                activity.getNodeKey(),
                result.get(0).getNodeKey()
        );
    }

    @Test
    void shouldResolveHumanReadableActivityName() {

        InMemoryKnowledgeGraph graph =
                new InMemoryKnowledgeGraph();

        KnowledgeNode activity =
                activity(
                        "capacitacao-agricultores",
                        "Capacitação dos agricultores"
                );

        graph.addNode(activity);

        KernelSubjectLookup lookup =
                new KernelSubjectLookup(graph);

        List<KnowledgeNode> result =
                lookup.findCandidates(
                        "Capacitação dos agricultores"
                );

        assertEquals(1, result.size());
        assertEquals(
                activity.getNodeKey(),
                result.get(0).getNodeKey()
        );
    }

    @Test
    void shouldNormalizeCaseAndWhitespaceForHumanReadableSubject() {

        InMemoryKnowledgeGraph graph =
                new InMemoryKnowledgeGraph();

        KnowledgeNode activity =
                activity(
                        "capacitacao-agricultores",
                        "Capacitação   dos Agricultores"
                );

        graph.addNode(activity);

        KernelSubjectLookup lookup =
                new KernelSubjectLookup(graph);

        List<KnowledgeNode> result =
                lookup.findCandidates(
                        "  CAPACITAÇÃO dos agricultores  "
                );

        assertEquals(1, result.size());
        assertEquals(
                activity.getNodeKey(),
                result.get(0).getNodeKey()
        );
    }

    @Test
    void shouldPreferExactNodeIdOverHumanReadableLabel() {

        InMemoryKnowledgeGraph graph =
                new InMemoryKnowledgeGraph();

        KnowledgeNode exactId =
                activity(
                        "canonical-reference",
                        "First activity"
                );

        KnowledgeNode labelMatch =
                activity(
                        "other-reference",
                        "canonical-reference"
                );

        graph.addNode(exactId);
        graph.addNode(labelMatch);

        KernelSubjectLookup lookup =
                new KernelSubjectLookup(graph);

        List<KnowledgeNode> result =
                lookup.findCandidates(
                        "canonical-reference"
                );

        assertEquals(1, result.size());
        assertEquals(
                exactId.getNodeKey(),
                result.get(0).getNodeKey()
        );
    }

    @Test
    void shouldPreserveAmbiguousHumanReadableCandidates() {

        InMemoryKnowledgeGraph graph =
                new InMemoryKnowledgeGraph();

        graph.addNode(
                activity(
                        "activity-one",
                        "Shared Activity"
                )
        );

        graph.addNode(
                activity(
                        "activity-two",
                        "shared   activity"
                )
        );

        KernelSubjectLookup lookup =
                new KernelSubjectLookup(graph);

        assertEquals(
                2,
                lookup.findCandidates(
                        " SHARED ACTIVITY "
                ).size()
        );
    }

    @Test
    void shouldPreserveAmbiguousExactIdCandidates() {

        InMemoryKnowledgeGraph graph =
                new InMemoryKnowledgeGraph();

        graph.addNode(
                node(
                        "shared-id",
                        KnowledgeNodeType.ACTIVITY
                )
        );

        graph.addNode(
                node(
                        "shared-id",
                        KnowledgeNodeType.EVIDENCE
                )
        );

        KernelSubjectLookup lookup =
                new KernelSubjectLookup(graph);

        assertEquals(
                2,
                lookup.findCandidates(
                        "shared-id"
                ).size()
        );
    }

    @Test
    void shouldResolveHumanReadableLabelsAcrossSupportedKnowledgeTypes() {

        InMemoryKnowledgeGraph graph =
                new InMemoryKnowledgeGraph();

        KnowledgeNode process =
                process(
                        "process-001",
                        "Human Process"
                );

        KnowledgeNode activity =
                activity(
                        "activity-001",
                        "Human Activity"
                );

        KnowledgeNode evidence =
                evidence(
                        "evidence-001",
                        "Human Evidence"
                );

        KnowledgeNode source =
                source(
                        "source-001",
                        "Human Source"
                );

        KnowledgeNode decision =
                new KnowledgeDecision(
                        UUID.randomUUID(),
                        "Human Decision",
                        "Description",
                        "Rationale",
                        LocalDate.of(2026, 7, 27)
                );

        KnowledgeNode indicator =
                new KnowledgeIndicator(
                        UUID.randomUUID(),
                        "Human Indicator",
                        "Description",
                        IndicatorUnit.values()[0],
                        BigDecimal.ONE
                );

        KnowledgeNode lesson =
                new KnowledgeLesson(
                        UUID.randomUUID(),
                        "Human Lesson",
                        "Description",
                        "Context",
                        LocalDate.of(2026, 7, 27)
                );

        graph.addNode(process);
        graph.addNode(activity);
        graph.addNode(evidence);
        graph.addNode(source);
        graph.addNode(decision);
        graph.addNode(indicator);
        graph.addNode(lesson);

        KernelSubjectLookup lookup =
                new KernelSubjectLookup(graph);

        assertResolvesTo(
                lookup,
                "Human Process",
                process
        );

        assertResolvesTo(
                lookup,
                "Human Activity",
                activity
        );

        assertResolvesTo(
                lookup,
                "Human Evidence",
                evidence
        );

        assertResolvesTo(
                lookup,
                "Human Source",
                source
        );

        assertResolvesTo(
                lookup,
                "Human Decision",
                decision
        );

        assertResolvesTo(
                lookup,
                "Human Indicator",
                indicator
        );

        assertResolvesTo(
                lookup,
                "Human Lesson",
                lesson
        );
    }

    @Test
    void shouldReturnEmptyWhenSubjectDoesNotExist() {

        KernelSubjectLookup lookup =
                new KernelSubjectLookup(
                        new InMemoryKnowledgeGraph()
                );

        assertTrue(
                lookup.findCandidates(
                        "unknown-subject"
                ).isEmpty()
        );
    }

    @Test
    void shouldRejectBlankSubject() {

        KernelSubjectLookup lookup =
                new KernelSubjectLookup(
                        new InMemoryKnowledgeGraph()
                );

        assertThrows(
                IllegalArgumentException.class,
                () -> lookup.findCandidates(" ")
        );
    }

    private static void assertResolvesTo(
            KernelSubjectLookup lookup,
            String reference,
            KnowledgeNode expected
    ) {
        List<KnowledgeNode> result =
                lookup.findCandidates(reference);

        assertEquals(1, result.size());
        assertEquals(
                expected.getNodeKey(),
                result.get(0).getNodeKey()
        );
    }

    private static KnowledgeActivity activity(
            String id,
            String name
    ) {
        return new KnowledgeActivity() {

            @Override
            public String getId() {
                return id;
            }

            @Override
            public String getName() {
                return name;
            }

            @Override
            public String getDescription() {
                return name;
            }

            @Override
            public KnowledgeProcess getProcess() {
                return null;
            }
        };
    }

    private static KnowledgeProcess process(
            String id,
            String name
    ) {
        return new KnowledgeProcess() {

            @Override
            public String getId() {
                return id;
            }

            @Override
            public String getName() {
                return name;
            }

            @Override
            public String getDescription() {
                return name;
            }

            @Override
            public br.org.tertulia.kernel.KnowledgeDomain getDomain() {
                return null;
            }
        };
    }

    private static KnowledgeEvidence evidence(
            String id,
            String title
    ) {
        return new KnowledgeEvidence() {

            @Override
            public String getId() {
                return id;
            }

            @Override
            public String getTitle() {
                return title;
            }

            @Override
            public String getDescription() {
                return title;
            }

            @Override
            public EvidenceType getType() {
                return EvidenceType.values()[0];
            }

            @Override
            public KnowledgeActivity getActivity() {
                return null;
            }

            @Override
            public KnowledgeSource getSource() {
                return null;
            }
        };
    }

    private static KnowledgeSource source(
            String id,
            String title
    ) {
        return new KnowledgeSource() {

            @Override
            public String getId() {
                return id;
            }

            @Override
            public String getTitle() {
                return title;
            }

            @Override
            public String getAuthor() {
                return null;
            }

            @Override
            public String getOrganization() {
                return null;
            }

            @Override
            public String getYear() {
                return null;
            }

            @Override
            public String getDomain() {
                return null;
            }

            @Override
            public String getType() {
                return null;
            }
        };
    }

    private static KnowledgeNode node(
            String id,
            KnowledgeNodeType type
    ) {
        return new KnowledgeNode() {

            @Override
            public String getNodeId() {
                return id;
            }

            @Override
            public KnowledgeNodeType getNodeType() {
                return type;
            }
        };
    }
}