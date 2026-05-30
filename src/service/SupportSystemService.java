package src.service;

import src.estruturas.*;
import src.model.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 *  - FilaPrioridade                  -> tickets waiting to be attended, sorted by priority
 *  - PilhaHistorico                  -> action log (LIFO)
 *  - ListaLigada<Cliente>            -> client registry
 *  - ListaLigada<Tecnico>            -> technician registry
 *  - ArvoreChamados                  -> index of resolved/closed tickets, searchable by ID
 */
public class SupportSystemService {

    private static int nextTicketId     = 1;
    private static int nextClientId     = 1;
    private static int nextTechnicianId = 1;

    private final FilaPrioridade ticketQueue;
    private final PilhaHistorico history;
    private final ListaLigada<Client> clients;
    private final ListaLigada<Technician> technicians;
    private final ArvoreChamados resolvedTickets;
    private final ListaLigada<Call> activeTickets;

    public SupportSystemService() {
        ticketQueue     = new FilaPrioridade();
        history         = new PilhaHistorico();
        clients         = new ListaLigada<>();
        technicians     = new ListaLigada<>();
        resolvedTickets = new ArvoreChamados();
        activeTickets   = new ListaLigada<>();
    }

    //  CLIENTS
    public Client registerClient(String name, String department, String phone, String email) {
        Client c = new Client(nextClientId++, name, department, phone, email);
        clients.add(c);
        history.push(0, "Client registered: " + name, "System");
        return c;
    }

    public Client findClientById(int id) {
        return clients.find(c -> c.getId() == id);
    }

    public ListaLigada<Client> getClients() { return clients; }

    //  TECHNICIANS
    public Technician registerTechnician(String name, String specialty, String contact) {
        Technician t = new Technician(nextTechnicianId++, name, specialty, contact);
        technicians.add(t);
        history.push(0, "Technician registered: " + name, "System");
        return t;
    }

    public Technician findTechnicianById(int id) {
        return technicians.find(t -> t.getId() == id);
    }

    public Technician findAvailableTechnician() {
        return technicians.find(Technician::isAvailable);
    }

    public ListaLigada<Technician> getTechnicians() { return technicians; }

    //  TICKETS — Opening
    public Call openTicket(String title, String description, Priority priority,
                               int clientId, String category) {
        Client client = findClientById(clientId);
        if (client == null) {
            System.out.println("  X Client not found!");
            return null;
        }
        Call ticket = new Call(nextTicketId++, title, description, priority, client, category);
        ticketQueue.enqueue(ticket);
        history.push(ticket.getId(), "Ticket opened — Priority: " + priority, client.getName());
        System.out.printf("  + Ticket #%04d opened successfully!%n", ticket.getId());
        return ticket;
    }

    //  TICKETS — Handling
    /** Starts next highest-priority ticket in the queue */
    public Call startNext() {
        Call ticket = ticketQueue.dequeue();
        if (ticket == null) {
            System.out.println("  No tickets in the queue.");
            return null;
        }
        Technician tech = findAvailableTechnician();
        ticket.setStatus(Status.IN_PROGRESS);
        if (tech != null) {
            ticket.setTechnician(tech);
            tech.setAvailable(false);
            history.push(ticket.getId(), "Attendance started — Technician: " + tech.getName(), tech.getName());
        } else {
            history.push(ticket.getId(), "Attendance started with no technician available", "System");
        }
        activeTickets.add(ticket);
        return ticket;
    }

    /** Starts specific ticket by ID */
    public boolean startById(int ticketId, int technicianId) {
        Call[] snapshot = ticketQueue.toArray();
        Call target = null;
        for (Call c : snapshot) {
            if (c.getId() == ticketId) { target = c; break; }
        }
        if (target == null) {
            System.out.println("  X Ticket not found in the waiting queue.");
            return false;
        }
        while (!ticketQueue.isEmpty()) ticketQueue.dequeue();
        for (Call c : snapshot) {
            if (c.getId() != ticketId) ticketQueue.enqueue(c);
        }
        Technician tech = findTechnicianById(technicianId);
        target.setStatus(Status.IN_PROGRESS);
        if (tech != null) {
            target.setTechnician(tech);
            tech.setAvailable(false);
        }
        activeTickets.add(target);
        history.push(target.getId(), "Attendance started manually"
                + (tech != null ? " — Technician: " + tech.getName() : ""), "System");
        return true;
    }

    /** Sets ticket status to waiting for user response */
    public boolean waitForUser(int ticketId) {
        Call c = findActiveTicket(ticketId);
        if (c == null) return false;
        c.setStatus(Status.WAITING_USER);
        history.push(ticketId, "Status changed to: Waiting for User",
                c.getTechnician() != null ? c.getTechnician().getName() : "System");
        return true;
    }

    /** Resumes a ticket that was waiting */
    public boolean resumeTicket(int ticketId) {
        Call c = findActiveTicket(ticketId);
        if (c == null) return false;
        c.setStatus(Status.IN_PROGRESS);
        history.push(ticketId, "Attendance resumed",
                c.getTechnician() != null ? c.getTechnician().getName() : "System");
        return true;
    }

    /** Resolves a ticket and moves it to the BST */
    public boolean resolveTicket(int ticketId) {
        Call c = findActiveTicket(ticketId);
        if (c == null) {
            System.out.println("  X Active ticket not found.");
            return false;
        }
        c.setStatus(Status.RESOLVED);
        c.setClosedAt(LocalDateTime.now());
        if (c.getTechnician() != null) c.getTechnician().setAvailable(true);
        activeTickets.remove(ch -> ch.getId() == ticketId);
        resolvedTickets.insert(c);
        history.push(ticketId, "Ticket RESOLVED",
                c.getTechnician() != null ? c.getTechnician().getName() : "System");
        System.out.printf("  + Ticket #%04d resolved and archived!%n", ticketId);
        return true;
    }

    /** Escalates a ticket */
    public boolean escalatePriority(int ticketId, Priority newPriority) {
        Call[] snapshot = ticketQueue.toArray();
        Call target = null;
        for (Call c : snapshot) {
            if (c.getId() == ticketId) { target = c; break; }
        }
        if (target == null) {
            target = findActiveTicket(ticketId);
            if (target != null) {
                target.setPriority(newPriority);
                history.push(ticketId, "Priority escalated to: " + newPriority, "System");
                return true;
            }
            return false;
        }
        target.setPriority(newPriority);
        while (!ticketQueue.isEmpty()) ticketQueue.dequeue();
        for (Call c : snapshot) ticketQueue.enqueue(c);
        history.push(ticketId, "Priority escalated to: " + newPriority, "System");
        return true;
    }

    //  QUERIES
    public Call findActiveTicket(int id) {
        return activeTickets.find(c -> c.getId() == id);
    }

    public Call findResolvedTicket(int id) {
        return resolvedTickets.findById(id);
    }

    public Call findTicket(int id) {
        for (Call c : ticketQueue.toArray()) {
            if (c.getId() == id) return c;
        }
        Call c = findActiveTicket(id);
        if (c != null) return c;
        return findResolvedTicket(id);
    }

    public List<Call> searchResolvedTickets(String filter, String value) {
        switch (filter.toLowerCase()) {
            case "category":
                return resolvedTickets.findByCategory(value);
            case "client":
                return resolvedTickets.findByClient(value);
            default:
                return resolvedTickets.listInOrder();
        }
    }

    //  GETTERS
    public FilaPrioridade getTicketQueue()           { return ticketQueue; }
    public PilhaHistorico getHistory()               { return history; }
    public ListaLigada<Call> getActiveTickets()   { return activeTickets; }
    public ArvoreChamados getResolvedTickets()       { return resolvedTickets; }

    //  DEMO
    public void loadDemoData() {
        System.out.println("  Loading demo data...");

        registerTechnician("Carlos Andrade", "Hardware / Networking", "(11) 91234-5678");
        registerTechnician("Fernanda Lima",  "Software / OS",         "(11) 99876-5432");
        registerTechnician("Rafael Costa",   "Security / Backup",     "(11) 98765-4321");

        registerClient("Mariana Silva",   "Finance",   "(11) 3344-5566", "mariana@company.com");
        registerClient("Peter Allen",     "HR",        "(11) 3344-7788", "peter@company.com");
        registerClient("Ana Mendes",      "IT",        "(11) 3344-9900", "ana@company.com");
        registerClient("Logistics Group", "Logistics", "(11) 3344-1122", "it@logistics.com");

        openTicket("Printer not printing",
                "HP LaserJet in accounting stopped printing after a driver update.",
                Priority.MEDIUM, 1, "Hardware");

        openTicket("Corporate email down",
                "Outlook cannot connect to Exchange server. Affects entire HR team.",
                Priority.HIGH, 2, "Software");

        openTicket("Ransomware detected",
                "Antivirus detected suspicious activity. Possible ransomware on file server.",
                Priority.CRITICAL, 3, "Security");

        openTicket("ERP system slowness",
                "Totvs ERP is extremely slow after server migration.",
                Priority.HIGH, 4, "Software");

        openTicket("Keyboard replacement",
                "Keyboard with stuck Enter key.",
                Priority.LOW, 1, "Hardware");

        System.out.println("  + Demo data loaded!\n");
    }
}
