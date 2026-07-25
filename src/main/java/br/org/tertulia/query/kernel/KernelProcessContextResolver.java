package br.org.tertulia.query.kernel;

import br.org.tertulia.kernel.KnowledgeNode;
import br.org.tertulia.kernel.KnowledgeProcessReconstructor;
import br.org.tertulia.kernel.KnowledgeProcessSnapshot;

import java.util.ArrayList;
import java.util.List;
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

        List<KnowledgeProcessSnapshot> matches =
                new ArrayList<>();

        for (KnowledgeNode candidate : candidates) {

            Objects.requireNonNull(
                    candidate,
                    "candidates must not contain null elements"
            );

            try {
                KnowledgeProcessSnapshot snapshot =
                        reconstructor.reconstruct(candidate);

                if (snapshot.getProcess()
                        .getId()
                        .equals(processReference)) {

                    matches.add(snapshot);
                }

            } catch (IllegalArgumentException ignored) {
                // Candidate exists in the graph but is not
                // reconstructable within a knowledge process.
            }
        }

        return List.copyOf(matches);
    }
}