package br.org.tertulia.query.contract;

import java.util.List;
import java.util.Objects;

public final class QueryResponse {

    private final String requestId;
    private final String answer;
    private final List<AnswerEvidence> evidences;
    private final List<AnswerSource> sources;
    private final AnswerConfidence confidence;
    private final AnswerTrace trace;
    private final List<String> limitations;
    private final List<String> unresolvedContradictions;

    public QueryResponse(
            String requestId,
            String answer,
            List<AnswerEvidence> evidences,
            List<AnswerSource> sources,
            AnswerConfidence confidence,
            AnswerTrace trace,
            List<String> limitations,
            List<String> unresolvedContradictions
    ) {
        this.requestId =
                requireNonBlank(requestId, "requestId");

        this.answer =
                requireNonBlank(answer, "answer");

        this.evidences =
                immutableCopy(evidences, "evidences");

        this.sources =
                immutableCopy(sources, "sources");

        this.confidence =
                Objects.requireNonNull(
                        confidence,
                        "confidence must not be null"
                );

        this.trace =
                Objects.requireNonNull(
                        trace,
                        "trace must not be null"
                );

        this.limitations =
                immutableStrings(
                        limitations,
                        "limitations"
                );

        this.unresolvedContradictions =
                immutableStrings(
                        unresolvedContradictions,
                        "unresolvedContradictions"
                );
    }

    public String getRequestId() {
        return requestId;
    }

    public String getAnswer() {
        return answer;
    }

    public List<AnswerEvidence> getEvidences() {
        return evidences;
    }

    public List<AnswerSource> getSources() {
        return sources;
    }

    public AnswerConfidence getConfidence() {
        return confidence;
    }

    public AnswerTrace getTrace() {
        return trace;
    }

    public List<String> getLimitations() {
        return limitations;
    }

    public List<String> getUnresolvedContradictions() {
        return unresolvedContradictions;
    }

    private static <T> List<T> immutableCopy(
            List<T> values,
            String fieldName
    ) {
        Objects.requireNonNull(
                values,
                fieldName + " must not be null"
        );

        for (T value : values) {
            Objects.requireNonNull(
                    value,
                    fieldName + " must not contain null elements"
            );
        }

        return List.copyOf(values);
    }

    private static List<String> immutableStrings(
            List<String> values,
            String fieldName
    ) {
        Objects.requireNonNull(
                values,
                fieldName + " must not be null"
        );

        for (String value : values) {
            requireNonBlank(value, fieldName + " element");
        }

        return List.copyOf(values);
    }

    private static String requireNonBlank(
            String value,
            String fieldName
    ) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    fieldName + " must not be null or blank"
            );
        }

        return value;
    }
}