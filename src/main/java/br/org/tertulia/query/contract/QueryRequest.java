package br.org.tertulia.query.contract;

import java.util.Objects;
import java.util.Optional;

public final class QueryRequest {

    private final String id;
    private final String subject;
    private final QueryIntent intent;
    private final QueryContext context;

    public QueryRequest(
            String id,
            String subject,
            QueryIntent intent,
            QueryContext context
    ) {
        this.id = requireNonBlank(id, "id");
        this.subject = requireNonBlank(
                subject,
                "subject"
        );
        this.intent = Objects.requireNonNull(
                intent,
                "intent must not be null"
        );
        this.context = context;
    }

    public String getId() {
        return id;
    }

    public String getSubject() {
        return subject;
    }

    public QueryIntent getIntent() {
        return intent;
    }

    public Optional<QueryContext> getContext() {
        return Optional.ofNullable(context);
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