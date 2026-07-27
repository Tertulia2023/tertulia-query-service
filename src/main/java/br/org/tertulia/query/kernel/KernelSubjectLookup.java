package br.org.tertulia.query.kernel;

import br.org.tertulia.kernel.KnowledgeActivity;
import br.org.tertulia.kernel.KnowledgeDecision;
import br.org.tertulia.kernel.KnowledgeEvidence;
import br.org.tertulia.kernel.KnowledgeGraph;
import br.org.tertulia.kernel.KnowledgeIndicator;
import br.org.tertulia.kernel.KnowledgeLesson;
import br.org.tertulia.kernel.KnowledgeNode;
import br.org.tertulia.kernel.KnowledgeProcess;
import br.org.tertulia.kernel.KnowledgeSource;

import java.util.List;
import java.util.Locale;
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

        String trimmedSubject = subject.trim();

        List<KnowledgeNode> exactIdMatches =
                graph.getNodes()
                        .stream()
                        .filter(node ->
                                node.getNodeId()
                                        .equals(trimmedSubject)
                        )
                        .toList();

        if (!exactIdMatches.isEmpty()) {
            return exactIdMatches;
        }

        String normalizedSubject =
                normalize(subject);

        return graph.getNodes()
                .stream()
                .filter(node -> {
                    String label = humanReadableLabel(node);

                    return label != null
                            && normalize(label)
                            .equals(normalizedSubject);
                })
                .toList();
    }

    private String humanReadableLabel(
            KnowledgeNode node
    ) {
        if (node instanceof KnowledgeActivity activity) {
            return activity.getName();
        }

        if (node instanceof KnowledgeProcess process) {
            return process.getName();
        }

        if (node instanceof KnowledgeEvidence evidence) {
            return evidence.getTitle();
        }

        if (node instanceof KnowledgeSource source) {
            return source.getTitle();
        }

        if (node instanceof KnowledgeDecision decision) {
            return decision.title();
        }

        if (node instanceof KnowledgeIndicator indicator) {
            return indicator.name();
        }

        if (node instanceof KnowledgeLesson lesson) {
            return lesson.title();
        }

        return null;
    }

    private String normalize(String value) {
        return value
                .trim()
                .replaceAll("\\s+", " ")
                .toLowerCase(Locale.ROOT);
    }
}