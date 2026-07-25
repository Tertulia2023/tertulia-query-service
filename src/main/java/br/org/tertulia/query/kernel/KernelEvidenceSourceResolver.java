package br.org.tertulia.query.kernel;

import br.org.tertulia.kernel.KnowledgeActivity;
import br.org.tertulia.kernel.KnowledgeEvidence;
import br.org.tertulia.kernel.KnowledgeLink;
import br.org.tertulia.kernel.KnowledgeLinkType;
import br.org.tertulia.kernel.KnowledgeProcessSnapshot;
import br.org.tertulia.kernel.KnowledgeSource;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class KernelEvidenceSourceResolver {

    public List<KnowledgeEvidence> findProducedEvidences(
            KnowledgeProcessSnapshot snapshot,
            KnowledgeActivity activity
    ) {
        Objects.requireNonNull(
                snapshot,
                "snapshot must not be null"
        );

        Objects.requireNonNull(
                activity,
                "activity must not be null"
        );

        Map<String, KnowledgeEvidence> result =
                new LinkedHashMap<>();

        for (KnowledgeLink link : snapshot.getLinks()) {

            if (link.getType()
                    == KnowledgeLinkType.PRODUCES_EVIDENCE
                    && link.getSource()
                    .getNodeKey()
                    .equals(activity.getNodeKey())
                    && link.getTarget()
                    instanceof KnowledgeEvidence evidence) {

                result.putIfAbsent(
                        evidence.getNodeKey(),
                        evidence
                );
            }
        }

        return List.copyOf(result.values());
    }

    public List<KnowledgeSource> findUsedSources(
            KnowledgeProcessSnapshot snapshot,
            KnowledgeEvidence evidence
    ) {
        Objects.requireNonNull(
                snapshot,
                "snapshot must not be null"
        );

        Objects.requireNonNull(
                evidence,
                "evidence must not be null"
        );

        Map<String, KnowledgeSource> result =
                new LinkedHashMap<>();

        for (KnowledgeLink link : snapshot.getLinks()) {

            if (link.getType()
                    == KnowledgeLinkType.USES_SOURCE
                    && link.getSource()
                    .getNodeKey()
                    .equals(evidence.getNodeKey())
                    && link.getTarget()
                    instanceof KnowledgeSource source) {

                result.putIfAbsent(
                        source.getNodeKey(),
                        source
                );
            }
        }

        return List.copyOf(result.values());
    }
}