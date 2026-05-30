package src.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Call implements Comparable<Call> {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("MM/dd/yyyy HH:mm");

    private int id;
    private String title;
    private String description;
    private Priority priority;
    private Status status;
    private Client client;
    private Technician technician;
    private LocalDateTime openedAt;
    private LocalDateTime closedAt;
    private String category;

    public Call(int id, String title, String description, Priority priority,
                   Client client, String category) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.client = client;
        this.category = category;
        this.status = Status.OPEN;
        this.openedAt = LocalDateTime.now();
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public Priority getPriority() { return priority; }
    public Status getStatus() { return status; }
    public Client getClient() { return client; }
    public Technician getTechnician() { return technician; }
    public LocalDateTime getOpenedAt() { return openedAt; }
    public LocalDateTime getClosedAt() { return closedAt; }
    public String getCategory() { return category; }

    public void setStatus(Status status) { this.status = status; }
    public void setTechnician(Technician technician) { this.technician = technician; }
    public void setClosedAt(LocalDateTime closedAt) { this.closedAt = closedAt; }
    public void setPriority(Priority priority) { this.priority = priority; }

    @Override
    public int compareTo(Call other) {
        return Integer.compare(other.getPriority().getLevel(), this.priority.getLevel());
    }

    public String toSummary() {
        return String.format("[#%04d] %-30s | %-8s | %-11s | Client: %s",
                id, title.length() > 30 ? title.substring(0, 27) + "..." : title,
                priority, status, client.getName());
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("╔══════════════════════════════════════════════════╗\n");
        sb.append(String.format("  TICKET #%04d\n", id));
        sb.append("══════════════════════════════════════════════════\n");
        sb.append(String.format("  Title       : %s\n", title));
        sb.append(String.format("  Category    : %s\n", category));
        sb.append(String.format("  Priority    : %s\n", priority));
        sb.append(String.format("  Status      : %s\n", status));
        sb.append(String.format("  Opened      : %s\n", openedAt.format(FMT)));
        if (closedAt != null)
            sb.append(String.format("  Closed      : %s\n", closedAt.format(FMT)));
        sb.append(String.format("  Client      : %s (%s)\n", client.getName(), client.getDepartment()));
        sb.append(String.format("  Technician  : %s\n", technician != null ? technician.getName() : "Unassigned"));
        sb.append(String.format("  Description : %s\n", description));
        sb.append("╚══════════════════════════════════════════════════╝");
        return sb.toString();
    }
}
