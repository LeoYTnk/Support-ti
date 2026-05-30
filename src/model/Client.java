package src.model;

public class Client {
    private int id;
    private String name;
    private String department;
    private String phone;
    private String email;

    public Client(int id, String name, String department, String phone, String email) {
        this.id = id;
        this.name = name;
        this.department = department;
        this.phone = phone;
        this.email = email;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getDepartment() { return department; }
    public String getPhone() { return phone; }
    public String getEmail() { return email; }

    @Override
    public String toString() {
        return String.format("[%03d] %s | Dept: %s | Phone: %s | Email: %s",
                id, name, department, phone, email);
    }
}
