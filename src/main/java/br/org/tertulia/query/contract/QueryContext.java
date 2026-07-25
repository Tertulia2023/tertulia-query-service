package br.org.tertulia.query.contract;

import java.util.Optional;

public final class QueryContext {

    private final String processReference;
    private final String domainReference;

    public QueryContext(
            String processReference,
            String domainReference
    ) {
        this.processReference =
                normalizeOptional(
                        processReference,
                        "processReference"
                );

        this.domainReference =
                normalizeOptional(
                        domainReference,
                        "domainReference"
                );
    }

    public Optional<String> getProcessReference() {
        return Optional.ofNullable(processReference);
    }

    public Optional<String> getDomainReference() {
        return Optional.ofNullable(domainReference);
    }

    private static String normalizeOptional(
            String value,
            String fieldName
    ) {
        if (value == null) {
            return null;
        }

        if (value.isBlank()) {
            throw new IllegalArgumentException(
                    fieldName + " must not be blank when provided"
            );
        }

        return value;
    }
}