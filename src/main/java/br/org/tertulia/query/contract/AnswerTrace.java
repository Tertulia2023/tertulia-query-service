package br.org.tertulia.query.contract;

import java.util.List;
import java.util.Objects;

public final class AnswerTrace {

    private final List<Step> steps;

    public AnswerTrace(List<Step> steps) {
        Objects.requireNonNull(
                steps,
                "steps must not be null"
        );

        for (Step step : steps) {
            Objects.requireNonNull(
                    step,
                    "steps must not contain null elements"
            );
        }

        this.steps = List.copyOf(steps);
    }

    public List<Step> getSteps() {
        return steps;
    }

    public static final class Step {

        private final String reference;
        private final String type;
        private final String label;

        public Step(
                String reference,
                String type,
                String label
        ) {
            this.reference =
                    requireNonBlank(reference, "reference");
            this.type =
                    requireNonBlank(type, "type");
            this.label =
                    requireNonBlank(label, "label");
        }

        public String getReference() {
            return reference;
        }

        public String getType() {
            return type;
        }

        public String getLabel() {
            return label;
        }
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