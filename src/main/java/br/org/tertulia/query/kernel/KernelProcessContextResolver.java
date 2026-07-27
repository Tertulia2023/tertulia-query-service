package br.org.tertulia.query.kernel;

import br.org.tertulia.kernel.KnowledgeNode;
import br.org.tertulia.kernel.KnowledgeProcessSnapshot;
import br.org.tertulia.kernel.KnowledgeProcessReconstructor;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public final class KernelProcessContextResolver {

    private final KnowledgeProcessReconstructor reconstructor;

    public KernelProcessContextResolver(
            KnowledgeProcessReconstructor reconstructor
    ) {
        this.reconstructor = Objects.requireNonNull(
                reconstructor,
                "reconstructor must not be null"
        );
    }

    public List<KnowledgeProcessSnapshot> resolve(
            List<KnowledgeNode> candidates,
            String processReference
    ) {
        Objects.requireNonNull(
                candidates,
                "candidates must not be null"
        );

        if (processReference == null
                || processReference.isBlank()) {
            throw new IllegalArgumentException(
                    "processReference must not be null or blank"
            );
        }

        List<KnowledgeProcessSnapshot> snapshots =
                reconstructCandidates(candidates);

        String trimmedReference =
                processReference.trim();

        List<KnowledgeProcessSnapshot> exactIdMatches =
                snapshots.stream()
                        .filter(snapshot ->
                                snapshot.getProcess()
                                        .getId()
                                        .equals(trimmedReference)
                        )
                        .toList();

        if (!exactIdMatches.isEmpty()) {
            return exactIdMatches;
        }

        String normalizedReference =
                normalize(processReference);

        return snapshots.stream()
                .filter(snapshot ->
                        snapshot.getProcess().getName() != null
                                && normalize(
                                snapshot.getProcess()
                                        .getName()
                        ).equals(normalizedReference)
                )
                .toList();
    }

    private List<KnowledgeProcessSnapshot> reconstructCandidates(
            List<KnowledgeNode> candidates
    ) {
        List<KnowledgeProcessSnapshot> snapshots =
                new ArrayList<>();

        for (KnowledgeNode candidate : candidates) {

            Objects.requireNonNull(
                    candidate,
                    "candidates must not contain null elements"
            );

            try {
                snapshots.add(
                        reconstructor.reconstruct(candidate)
                );
            } catch (IllegalArgumentException ignored) {
                // Candidate exists in the graph but is not
                // reconstructable within a knowledge process.
            }
        }

        return List.copyOf(snapshots);
    }

    private String normalize(String value) {
        return value
                .trim()
                .replaceAll("\\s+", " ")
                .toLowerCase(Locale.ROOT);
    }
}