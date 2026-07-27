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
    void shouldResolveCandidateByExactProcessId() {

        KnowledgeNode candidate =
                node("capacitacao-agricultores");

        KernelProcessContextResolver resolver =
                new KernelProcessContextResolver(
                        anchor -> snapshot(
                                anchor,
                                "acao-210v",
                                "Execução da Ação 210V"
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
    void shouldResolveCandidateByHumanReadableProcessName() {

        KnowledgeNode candidate =
                node("capacitacao-agricultores");

        KernelProcessContextResolver resolver =
                new KernelProcessContextResolver(
                        anchor -> snapshot(
                                anchor,
                                "acao-210v",
                                "Execução da Ação 210V"
                        )
                );

        List<KnowledgeProcessSnapshot> result =
                resolver.resolve(
                        List.of(candidate),
                        "Execução da Ação 210V"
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
    void shouldNormalizeCaseAndWhitespaceForProcessName() {

        KnowledgeNode candidate =
                node("capacitacao-agricultores");

        KernelProcessContextResolver resolver =
                new KernelProcessContextResolver(
                        anchor -> snapshot(
                                anchor,
                                "acao-210v",
                                "Execução   da Ação 210V"
                        )
                );

        List<KnowledgeProcessSnapshot> result =
                resolver.resolve(
                        List.of(candidate),
                        "  EXECUÇÃO da ação 210v  "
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
    void shouldPreferExactProcessIdOverHumanReadableName() {

        KnowledgeNode first =
                node("candidate-one");

        KnowledgeNode second =
                node("candidate-two");

        KernelProcessContextResolver resolver =
                new KernelProcessContextResolver(
                        anchor -> {
                            if (anchor.getNodeId()
                                    .equals("candidate-one")) {

                                return snapshot(
                                        anchor,
                                        "acao-210v",
                                        "Different Process"
                                );
                            }

                            return snapshot(
                                    anchor,
                                    "other-process",
                                    "acao-210v"
                            );
                        }
                );

        List<KnowledgeProcessSnapshot> result =
                resolver.resolve(
                        List.of(first, second),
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
    void shouldPreserveAmbiguousHumanReadableProcessMatches() {

        KnowledgeNode first =
                node("candidate-one");

        KnowledgeNode second =
                node("candidate-two");

        KernelProcessContextResolver resolver =
                new KernelProcessContextResolver(
                        anchor -> {
                            if (anchor.getNodeId()
                                    .equals("candidate-one")) {

                                return snapshot(
                                        anchor,
                                        "process-one",
                                        "Shared Process"
                                );
                            }

                            return snapshot(
                                    anchor,
                                    "process-two",
                                    "shared   process"
                            );
                        }
                );

        assertEquals(
                2,
                resolver.resolve(
                        List.of(first, second),
                        " SHARED PROCESS "
                ).size()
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
                                "outro-processo",
                                "Outro Processo"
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
                                "acao-210v",
                                "Execução da Ação 210V"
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
                                "acao-210v",
                                "Execução da Ação 210V"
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
            String processId,
            String processName
    ) {
        return new KnowledgeProcessSnapshot(
                anchor,
                process(
                        processId,
                        processName
                ),
                List.of()
        );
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