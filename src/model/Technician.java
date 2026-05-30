package src.model;

public class Technician {
    private int id;
    private String name;
    private String specialty;
    private String contact;
    private boolean available;

    public Technician(int id, String name, String specialty, String contact) {
        this.id = id;
        this.name = name;
        this.specialty = specialty;
        this.contact = contact;
        this.available = true;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getSpecialty() { return specialty; }
    public String getContact() { return contact; }
    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }

    @Override
    public String toString() {
        return String.format("[%03d] %s | Specialty: %s | Contact: %s | Status: %s",
                id, name, specialty, contact, available ? "Available" : "Busy");
    }
}
