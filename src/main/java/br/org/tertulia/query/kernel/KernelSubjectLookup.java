package br.org.tertulia.query.kernel;

import br.org.tertulia.kernel.KnowledgeGraph;
import br.org.tertulia.kernel.KnowledgeNode;

import java.util.List;
import java.util.Objects;

public final class KernelSubjectLookup {

    private final KnowledgeGraph graph;

    public KernelSubjectLookup(KnowledgeGraph graph) {
        this.graph = Objects.requireNonNull(
                graph,
                "graph must not be null"
        );
    }

    public List<KnowledgeNode> findCandidates(
            String subject
    ) {
        if (subject == null || subject.isBlank()) {
            throw new IllegalArgumentException(
                    "subject must not be null or blank"
            );
        }

        return graph.getNodes()
                .stream()
                .filter(node ->
                        node.getNodeId().equals(subject)
                )
                .toList();
    }
}