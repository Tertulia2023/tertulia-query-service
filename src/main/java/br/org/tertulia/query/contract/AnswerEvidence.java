package br.org.tertulia.query.contract;

public final class AnswerEvidence {

    private final String reference;
    private final String title;
    private final String description;
    private final String type;

    public AnswerEvidence(
            String reference,
            String title,
            String description,
            String type
    ) {
        this.reference = requireNonBlank(reference, "reference");
        this.title = requireNonBlank(title, "title");
        this.description = requireNonBlank(description, "description");
        this.type = requireNonBlank(type, "type");
    }

    public String getReference() {
        return reference;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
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