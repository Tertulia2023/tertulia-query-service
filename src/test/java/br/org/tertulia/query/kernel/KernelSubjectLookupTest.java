package br.org.tertulia.query.kernel;

import br.org.tertulia.kernel.InMemoryKnowledgeGraph;
import br.org.tertulia.kernel.KnowledgeNode;
import br.org.tertulia.kernel.KnowledgeNodeType;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class KernelSubjectLookupTest {

    @Test
    void shouldFindSubjectByExactNodeId() {

        InMemoryKnowledgeGraph graph =
                new InMemoryKnowledgeGraph();

        KnowledgeNode activity = node(
                "capacitacao-agricultores",
                KnowledgeNodeType.ACTIVITY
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
    void shouldPreserveAmbiguousCandidates() {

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