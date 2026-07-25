package br.org.tertulia.query.kernel;

import br.org.tertulia.kernel.KnowledgeDomain;
import br.org.tertulia.kernel.KnowledgeNode;
import br.org.tertulia.kernel.KnowledgeNodeType;
import br.org.tertulia.kernel.KnowledgeProcess;
import br.org.tertulia.kernel.KnowledgeProcessSnapshot;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class KernelProcessContextResolverTest {

    @Test
    void shouldResolveCandidateWithinRequestedProcess() {

        KnowledgeNode candidate =
                node("capacitacao-agricultores");

        KernelProcessContextResolver resolver =
                new KernelProcessContextResolver(
                        anchor -> snapshot(
                                anchor,
                                "acao-210v"
                        )
                );

        List<KnowledgeProcessSnapshot> result =
                resolver.resolve(
                        List.of(candidate),
                        "acao-210v"
                );

        assertEquals(1, result.size());
        assertEquals(
                "acao-210v",
                result.get(0)
                        .getProcess()
                        .getId()
        );
    }

    @Test
    void shouldRejectCandidateFromDifferentProcess() {

        KnowledgeNode candidate =
                node("capacitacao-agricultores");

        KernelProcessContextResolver resolver =
                new KernelProcessContextResolver(
                        anchor -> snapshot(
                                anchor,
                                "outro-processo"
                        )
                );

        assertTrue(
                resolver.resolve(
                        List.of(candidate),
                        "acao-210v"
                ).isEmpty()
        );
    }

    @Test
    void shouldPreserveMultipleMatchesWithinSameProcess() {

        KnowledgeNode first =
                node("candidate-one");

        KnowledgeNode second =
                node("candidate-two");

        KernelProcessContextResolver resolver =
                new KernelProcessContextResolver(
                        anchor -> snapshot(
                                anchor,
                                "acao-210v"
                        )
                );

        assertEquals(
                2,
                resolver.resolve(
                        List.of(first, second),
                        "acao-210v"
                ).size()
        );
    }

    @Test
    void shouldIgnoreCandidateWithoutRelatedProcess() {

        KnowledgeNode candidate =
                node("orphan-node");

        KernelProcessContextResolver resolver =
                new KernelProcessContextResolver(
                        anchor -> {
                            throw new IllegalArgumentException(
                                    "No related knowledge process"
                            );
                        }
                );

        assertTrue(
                resolver.resolve(
                        List.of(candidate),
                        "acao-210v"
                ).isEmpty()
        );
    }

    @Test
    void shouldRejectInvalidProcessReference() {

        KernelProcessContextResolver resolver =
                new KernelProcessContextResolver(
                        anchor -> snapshot(
                                anchor,
                                "acao-210v"
                        )
                );

        assertThrows(
                IllegalArgumentException.class,
                () -> resolver.resolve(
                        List.of(node("activity")),
                        " "
                )
        );
    }

    private static KnowledgeProcessSnapshot snapshot(
            KnowledgeNode anchor,
            String processId
    ) {
        return new KnowledgeProcessSnapshot(
                anchor,
                process(processId),
                List.of()
        );
    }

    private static KnowledgeProcess process(
            String id
    ) {
        return new KnowledgeProcess() {

            @Override
            public String getId() {
                return id;
            }

            @Override
            public String getName() {
                return id;
            }

            @Override
            public String getDescription() {
                return id;
            }

            @Override
            public KnowledgeDomain getDomain() {
                return null;
            }
        };
    }

    private static KnowledgeNode node(
            String id
    ) {
        return new KnowledgeNode() {

            @Override
            public String getNodeId() {
                return id;
            }

            @Override
            public KnowledgeNodeType getNodeType() {
                return KnowledgeNodeType.ACTIVITY;
            }
        };
    }
}