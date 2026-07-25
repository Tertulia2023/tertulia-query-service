package br.org.tertulia.query.contract;

import java.util.Optional;

public final class AnswerConfidence {

    private final boolean evaluated;
    private final String level;
    private final String justification;

    public AnswerConfidence(
            boolean evaluated,
            String level,
            String justification
    ) {
        if (evaluated) {
            this.level = requireNonBlank(level, "level");
            this.justification =
                    requireNonBlank(
                            justification,
                            "justification"
                    );
        } else {
            if (level != null || justification != null) {
                throw new IllegalArgumentException(
                        "non-evaluated confidence must not define level or justification"
                );
            }

            this.level = null;
            this.justification = null;
        }

        this.evaluated = evaluated;
    }

    public boolean isEvaluated() {
        return evaluated;
    }

    public Optional<String> getLevel() {
        return Optional.ofNullable(level);
    }

    public Optional<String> getJustification() {
        return Optional.ofNullable(justification);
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