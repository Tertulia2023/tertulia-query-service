package br.org.tertulia.query.service;

import br.org.tertulia.kernel.KnowledgeActivity;
import br.org.tertulia.kernel.KnowledgeEvidence;
import br.org.tertulia.kernel.KnowledgeGraph;
import br.org.tertulia.kernel.KnowledgeNode;
import br.org.tertulia.kernel.KnowledgeProcessReconstructor;
import br.org.tertulia.kernel.KnowledgeProcessSnapshot;
import br.org.tertulia.kernel.KnowledgeSource;
import br.org.tertulia.query.contract.AnswerConfidence;
import br.org.tertulia.query.contract.AnswerEvidence;
import br.org.tertulia.query.contract.AnswerSource;
import br.org.tertulia.query.contract.AnswerTrace;
import br.org.tertulia.query.contract.QueryIntent;
import br.org.tertulia.query.contract.QueryRequest;
import br.org.tertulia.query.contract.QueryResponse;
import br.org.tertulia.query.kernel.KernelEvidenceSourceResolver;
import br.org.tertulia.query.kernel.KernelProcessContextResolver;
import br.org.tertulia.query.kernel.KernelSubjectLookup;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class IdentifySourceQueryService
        implements QueryService {

    private final KernelSubjectLookup subjectLookup;
    private final KernelProcessContextResolver contextResolver;
    private final KernelEvidenceSourceResolver evidenceSourceResolver;

    public IdentifySourceQueryService(
            KnowledgeGraph graph,
            KnowledgeProcessReconstructor reconstructor
    ) {
        this.subjectLookup =
                new KernelSubjectLookup(
                        Objects.requireNonNull(
                                graph,
                                "graph must not be null"
                        )
                );

        this.contextResolver =
                new KernelProcessContextResolver(
                        Objects.requireNonNull(
                                reconstructor,
                                "reconstructor must not be null"
                        )
                );

        this.evidenceSourceResolver =
                new KernelEvidenceSourceResolver();
    }

    @Override
    public QueryResponse execute(QueryRequest request) {

        Objects.requireNonNull(
                request,
                "request must not be null"
        );

        if (request.getIntent()
                != QueryIntent.IDENTIFY_SOURCE) {
            throw new IllegalArgumentException(
                    "unsupported query intent: "
                            + request.getIntent()
            );
        }

        String processReference =
                request.getContext()
                        .flatMap(context ->
                                context.getProcessReference()
                        )
                        .orElse(null);

        if (processReference == null) {
            return unresolved(
                    request,
                    List.of(),
                    "processReference is required for IDENTIFY_SOURCE"
            );
        }

        List<KnowledgeNode> candidates =
                subjectLookup.findCandidates(
                        request.getSubject()
                );

        if (candidates.isEmpty()) {
            return notFound(
                    request,
                    List.of(),
                    List.of(),
                    "No node with the requested subject exists in the Kernel"
            );
        }

        List<KnowledgeProcessSnapshot> matches =
                contextResolver.resolve(
                        candidates,
                        processReference
                );

        if (matches.isEmpty()) {
            return notFound(
                    request,
                    List.of(),
                    List.of(),
                    "The subject is not represented in the requested process"
            );
        }

        if (matches.size() > 1) {
            return unresolved(
                    request,
                    List.of(),
                    "The subject resolves to multiple nodes in the requested process"
            );
        }

        KnowledgeProcessSnapshot snapshot =
                matches.get(0);

        if (!(snapshot.getAnchor()
                instanceof KnowledgeActivity activity)) {

            return unresolved(
                    request,
                    processTrace(snapshot),
                    "IDENTIFY_SOURCE currently supports activity subjects"
            );
        }

        List<KnowledgeEvidence> evidences =
                evidenceSourceResolver.findProducedEvidences(
                        snapshot,
                        activity
                );

        List<AnswerTrace.Step> trace =
                processAndActivityTrace(
                        snapshot,
                        activity
                );

        if (evidences.isEmpty()) {
            return notFound(
                    request,
                    List.of(),
                    trace,
                    "The activity has no PRODUCES_EVIDENCE relation"
            );
        }

        List<AnswerEvidence> answerEvidences =
                new ArrayList<>();

        Map<String, AnswerSource> answerSources =
                new LinkedHashMap<>();

        List<String> limitations =
                new ArrayList<>();

        for (KnowledgeEvidence evidence : evidences) {

            answerEvidences.add(
                    new AnswerEvidence(
                            evidence.getNodeKey(),
                            evidence.getTitle(),
                            evidence.getDescription(),
                            evidence.getType().name()
                    )
            );

            trace.add(
                    new AnswerTrace.Step(
                            evidence.getNodeKey(),
                            evidence.getNodeType().name(),
                            evidence.getTitle()
                    )
            );

            List<KnowledgeSource> sources =
                    evidenceSourceResolver.findUsedSources(
                            snapshot,
                            evidence
                    );

            if (sources.isEmpty()) {
                limitations.add(
                        "Evidence "
                                + evidence.getNodeKey()
                                + " has no USES_SOURCE relation"
                );
            }

            for (KnowledgeSource source : sources) {

                boolean newSource =
                        !answerSources.containsKey(
                                source.getNodeKey()
                        );

                answerSources.putIfAbsent(
                        source.getNodeKey(),
                        new AnswerSource(
                                source.getNodeKey(),
                                source.getTitle(),
                                source.getOrganization(),
                                source.getType()
                        )
                );

                if (newSource) {
                    trace.add(
                            new AnswerTrace.Step(
                                    source.getNodeKey(),
                                    source.getNodeType().name(),
                                    source.getTitle()
                            )
                    );
                }
            }
        }

        if (answerSources.isEmpty()) {
            return new QueryResponse(
                    request.getId(),
                    "No structured source found for subject: "
                            + request.getSubject(),
                    answerEvidences,
                    List.of(),
                    new AnswerConfidence(false, null, null),
                    new AnswerTrace(trace),
                    limitations,
                    List.of()
            );
        }

        return new QueryResponse(
                request.getId(),
                "Structured source found for subject: "
                        + request.getSubject(),
                answerEvidences,
                List.copyOf(answerSources.values()),
                new AnswerConfidence(false, null, null),
                new AnswerTrace(trace),
                limitations,
                List.of()
        );
    }

    private List<AnswerTrace.Step> processTrace(
            KnowledgeProcessSnapshot snapshot
    ) {
        return List.of(
                new AnswerTrace.Step(
                        snapshot.getProcess().getNodeKey(),
                        snapshot.getProcess()
                                .getNodeType()
                                .name(),
                        snapshot.getProcess().getName()
                )
        );
    }

    private List<AnswerTrace.Step> processAndActivityTrace(
            KnowledgeProcessSnapshot snapshot,
            KnowledgeActivity activity
    ) {
        List<AnswerTrace.Step> trace =
                new ArrayList<>(
                        processTrace(snapshot)
                );

        trace.add(
                new AnswerTrace.Step(
                        activity.getNodeKey(),
                        activity.getNodeType().name(),
                        activity.getName()
                )
        );

        return trace;
    }

    private QueryResponse notFound(
            QueryRequest request,
            List<AnswerEvidence> evidences,
            List<AnswerTrace.Step> trace,
            String limitation
    ) {
        return new QueryResponse(
                request.getId(),
                "No structured source found for subject: "
                        + request.getSubject(),
                evidences,
                List.of(),
                new AnswerConfidence(false, null, null),
                new AnswerTrace(trace),
                List.of(limitation),
                List.of()
        );
    }

    private QueryResponse unresolved(
            QueryRequest request,
            List<AnswerTrace.Step> trace,
            String limitation
    ) {
        return new QueryResponse(
                request.getId(),
                "Source could not be resolved for subject: "
                        + request.getSubject(),
                List.of(),
                List.of(),
                new AnswerConfidence(false, null, null),
                new AnswerTrace(trace),
                List.of(limitation),
                List.of()
        );
    }
}