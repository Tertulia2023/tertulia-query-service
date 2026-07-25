package br.org.tertulia.query.contract;

public final class AnswerSource {

    private final String reference;
    private final String title;
    private final String origin;
    private final String type;

    public AnswerSource(
            String reference,
            String title,
            String origin,
            String type
    ) {
        this.reference = requireNonBlank(reference, "reference");
        this.title = requireNonBlank(title, "title");
        this.origin = requireNonBlank(origin, "origin");
        this.type = requireNonBlank(type, "type");
    }

    public String getReference() {
        return reference;
    }

    public String getTitle() {
        return title;
    }

    public String getOrigin() {
        return origin;
    }

    public String getType() {
        return type;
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