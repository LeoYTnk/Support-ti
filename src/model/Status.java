package src.model;

public enum Status {
    OPEN("Open"),
    IN_PROGRESS("In Progress"),
    WAITING_USER("Waiting for User"),
    RESOLVED("Resolved"),
    CLOSED("Closed");

    private final String description;

    Status(String description) { this.description = description; }

    public String getDescription() { return description; }

    @Override
    public String toString() { return description; }
}
