package src.ui;

import src.model.*;
import src.service.SupportSystemService;
import src.estruturas.*;

import java.util.List;
import java.util.Scanner;

public class ConsoleUI {

    private static final String LINE = "═══════════════════════════════════════════════════════════";
    private static final String SEP  = "───────────────────────────────────────────────────────────";

    private final SupportSystemService service;
    private final Scanner sc;

    public ConsoleUI(SupportSystemService service) {
        this.service = service;
        this.sc = new Scanner(System.in);
    }

    public void start() {
        header("IT SUPPORT TICKET SYSTEM — v1.0");
        System.out.println("  Load demo data? (y/n): ");
        if (sc.nextLine().trim().equalsIgnoreCase("y")) {
            service.loadDemoData();
        }
        mainMenu();
    }

    //  MENUS
    private void mainMenu() {
        while (true) {
            header("MAIN MENU");
            System.out.println("  [1] Registry");
            System.out.println("  [2] Tickets");
            System.out.println("  [3] Attendance");
            System.out.println("  [4] Queries & Reports");
            System.out.println("  [5] Action History");
            System.out.println("  [0] Exit");
            System.out.print("\n  Option: ");
            switch (readInt()) {
                case 1:
                    registryMenu();
                    break;
                case 2:
                    ticketsMenu();
                    break;
                case 3:
                    attendanceMenu();
                    break;
                case 4:
                    queriesMenu();
                    break;
                case 5:
                    historyMenu();
                    break;
                case 0:
                    System.out.println("\n  Shutting down. Goodbye!\n");
                    return;
                default:
                    error("Invalid option.");
            }
        }
    }

    //  REGISTRY 
    private void registryMenu() {
        while (true) {
            header("REGISTRY");
            System.out.println("  [1] Register Client");
            System.out.println("  [2] Register Technician");
            System.out.println("  [3] List Clients");
            System.out.println("  [4] List Technicians");
            System.out.println("  [0] Back");
            System.out.print("\n  Option: ");
            switch (readInt()) {
                case 1:
                    registerClient();
                    break;
                case 2:
                    registerTechnician();
                    break;
                case 3:
                    listClients();
                    break;
                case 4:
                    listTechnicians();
                    break;
                case 0:
                    return;
                default:
                    error("Invalid option.");
            }
        }
    }

    private void registerClient() {
        header("NEW CLIENT");
        System.out.print("  Name       : "); String name = sc.nextLine().trim();
        System.out.print("  Department : "); String dept = sc.nextLine().trim();
        System.out.print("  Phone      : "); String phone = sc.nextLine().trim();
        System.out.print("  Email      : "); String email = sc.nextLine().trim();
        Client c = service.registerClient(name, dept, phone, email);
        success("Client registered with ID #" + c.getId());
        pause();
    }

    private void registerTechnician() {
        header("NEW TECHNICIAN");
        System.out.print("  Name      : "); String name = sc.nextLine().trim();
        System.out.print("  Specialty : "); String spec = sc.nextLine().trim();
        System.out.print("  Contact   : "); String phone = sc.nextLine().trim();
        Technician t = service.registerTechnician(name, spec, phone);
        success("Technician registered with ID #" + t.getId());
        pause();
    }

    private void listClients() {
        header("REGISTERED CLIENTS");
        service.getClients().list();
        pause();
    }

    private void listTechnicians() {
        header("REGISTERED TECHNICIANS");
        service.getTechnicians().list();
        pause();
    }

    //  TICKETS
    private void ticketsMenu() {
        while (true) {
            header("TICKETS");
            System.out.println("  [1] Open New Ticket");
            System.out.println("  [2] View Waiting Queue");
            System.out.println("  [3] View Active Tickets (in progress)");
            System.out.println("  [4] Escalate Priority");
            System.out.println("  [0] Back");
            System.out.print("\n  Option: ");
                switch (readInt()) {
                    case 1:
                        openTicket();
                        break;
                    case 2:
                        viewQueue();
                        break;
                    case 3:
                        viewActive();
                        break;
                    case 4:
                        escalatePriority();
                        break;
                    case 0:
                        return;
                    default:
                        error("Invalid option.");
                }
        }
    }

    private void openTicket() {
        header("OPEN TICKET");
        System.out.print  ("  Title       : "); String title = sc.nextLine().trim();
        System.out.print  ("  Description : "); String desc = sc.nextLine().trim();
        System.out.print  ("  Category    : "); String cat = sc.nextLine().trim();
        System.out.println("  Priority    : [1] Low  [2] Medium  [3] High  [4] Critical");
        System.out.print  ("  Option      : ");
            Priority p;
            switch (readInt()) {
                case 1:
                    p = Priority.LOW;
                    break;
                case 2:
                    p = Priority.MEDIUM;
                    break;
                case 3:
                    p = Priority.HIGH;
                    break;
                default:
                    p = Priority.CRITICAL;
                    break;
            }
        System.out.println();
        service.getClients().list();
        System.out.print("\n  Client ID: ");
        int clientId = readInt();
        service.openTicket(title, desc, p, clientId, cat);
        pause();
    }

    private void viewQueue() {
        header("WAITING QUEUE (by priority)");
        FilaPrioridade queue = service.getTicketQueue();
        if (queue.isEmpty()) {
            System.out.println("  Queue is empty! No tickets waiting.");
        } else {
            System.out.printf("  %d ticket(s) in queue:%n%n", queue.getSize());
            for (Call c : queue.toArray()) {
                System.out.println("  " + c.toSummary());
            }
        }
        pause();
    }

    private void viewActive() {
        header("ACTIVE TICKETS (in progress)");
        ListaLigada<Call> active = service.getActiveTickets();
        if (active.isEmpty()) {
            System.out.println("  No tickets currently in progress.");
        } else {
            active.list();
        }
        pause();
    }

    private void escalatePriority() {
        header("ESCALATE PRIORITY");
        System.out.print("  Ticket ID: "); int id = readInt();
        System.out.println("  New Priority: [1] Low  [2] Medium  [3] High  [4] Critical");
        System.out.print("  Option: ");
            Priority newP;
            switch (readInt()) {
                case 1:
                    newP = Priority.LOW;
                    break;
                case 2:
                    newP = Priority.MEDIUM;
                    break;
                case 3:
                    newP = Priority.HIGH;
                    break;
                default:
                    newP = Priority.CRITICAL;
                    break;
            }
        if (service.escalatePriority(id, newP)) {
            success("Priority of ticket #" + id + " changed to " + newP);
        } else {
            error("Ticket not found in queue.");
        }
        pause();
    }

    //  ATTENDANCE
    private void attendanceMenu() {
        while (true) {
            header("ATTENDANCE");
            System.out.printf("  Queue: %d ticket(s) waiting | Active: %d%n%n",
                    service.getTicketQueue().getSize(),
                    service.getActiveTickets().getSize());
            System.out.println("  [1] Start next in queue (highest priority)");
            System.out.println("  [2] Start specific ticket");
            System.out.println("  [3] Set ticket as waiting for user");
            System.out.println("  [4] Resume ticket");
            System.out.println("  [5] Resolve ticket");
            System.out.println("  [0] Back");
            System.out.print("\n  Option: ");
                switch (readInt()) {
                    case 1:
                        startNext();
                        break;
                    case 2:
                        startSpecific();
                        break;
                    case 3:
                        waitForUser();
                        break;
                    case 4:
                        resumeTicket();
                        break;
                    case 5:
                        resolveTicket();
                        break;
                    case 0:
                        return;
                    default:
                        error("Invalid option.");
                }
        }
    }

    private void startNext() {
        Call c = service.startNext();
        if (c != null) {
            success("Attendance started:");
            System.out.println(c);
        }
        pause();
    }

    private void startSpecific() {
        System.out.print("  Ticket ID: "); int tid = readInt();
        System.out.println();
        service.getTechnicians().list();
        System.out.print("\n  Technician ID (0 = unassigned): "); int techId = readInt();
        if (service.startById(tid, techId)) {
            success("Ticket #" + tid + " moved to active.");
        }
        pause();
    }

    private void waitForUser() {
        System.out.print("  Ticket ID: "); int id = readInt();
        if (service.waitForUser(id)) success("Status changed to 'Waiting for User'.");
        else error("Active ticket not found.");
        pause();
    }

    private void resumeTicket() {
        System.out.print("  Ticket ID: "); int id = readInt();
        if (service.resumeTicket(id)) success("Ticket resumed!");
        else error("Active ticket not found.");
        pause();
    }

    private void resolveTicket() {
        System.out.print("  Ticket ID to resolve: "); int id = readInt();
        service.resolveTicket(id);
        pause();
    }

    //  QUERIES 
    private void queriesMenu() {
        while (true) {
            header("QUERIES & REPORTS");
            System.out.println("  [1] Find ticket by ID");
            System.out.println("  [2] List all resolved tickets");
            System.out.println("  [3] Search resolved by category");
            System.out.println("  [4] Search resolved by client");
            System.out.println("  [5] View BST structure");
            System.out.println("  [6] System overview");
            System.out.println("  [0] Back");
            System.out.print  ("\n  Option: ");
            switch (readInt()) {
                case 1: 
                    findTicket();
                    break;
                case 2:
                    listResolved();
                    break;
                case 3:
                    searchByCategory();
                    break;
                case 4:
                    searchByClient();
                    break;
                case 5:
                    viewTree();
                    break;
                case 6:
                    systemOverview();
                    break;
                case 0:
                    return;
                default:
                    error("Invalid option.");
                    break;
            }
        }
    }

    private void findTicket() {
        System.out.print("  Ticket ID: "); int id = readInt();
        Call c = service.findTicket(id);
        if (c != null) System.out.println("\n" + c);
        else error("Ticket #" + id + " not found.");
        pause();
    }

    private void listResolved() {
        header("RESOLVED / CLOSED TICKETS");
        List<Call> list = service.searchResolvedTickets("all", "");
        if (list.isEmpty()) System.out.println("  No resolved tickets yet.");
        else list.forEach(c -> System.out.println("  " + c.toSummary()));
        pause();
    }

    private void searchByCategory() {
        System.out.print("  Category: "); String cat = sc.nextLine().trim();
        List<Call> list = service.searchResolvedTickets("category", cat);
        header("RESULTS — Category: " + cat);
        if (list.isEmpty()) System.out.println("  No results found.");
        else list.forEach(c -> System.out.println("  " + c.toSummary()));
        pause();
    }

    private void searchByClient() {
        System.out.print("  Client name: "); String name = sc.nextLine().trim();
        List<Call> list = service.searchResolvedTickets("client", name);
        header("RESULTS — Client: " + name);
        if (list.isEmpty()) System.out.println("  No results found.");
        else list.forEach(c -> System.out.println("  " + c.toSummary()));
        pause();
    }

    private void viewTree() {
        header("BINARY SEARCH TREE — Resolved Tickets");
        service.getResolvedTickets().printTree();
        pause();
    }

    private void systemOverview() {
        header("SYSTEM OVERVIEW");
        System.out.printf("  Registered clients     : %d%n", service.getClients().getSize());
        System.out.printf("  Registered technicians : %d%n", service.getTechnicians().getSize());
        System.out.printf("  Tickets in queue       : %d%n", service.getTicketQueue().getSize());
        System.out.printf("  Active tickets         : %d%n", service.getActiveTickets().getSize());
        System.out.printf("  Resolved tickets       : %d%n", service.getResolvedTickets().getSize());
        System.out.printf("  Actions logged         : %d%n", service.getHistory().getSize());
        System.out.println();
        if (!service.getTicketQueue().isEmpty()) {
            System.out.println("  Next in queue (highest priority):");
            System.out.println("  " + service.getTicketQueue().peek().toSummary());
        }
        pause();
    }

    //  HISTORY 
    private void historyMenu() {
        while (true) {
            header("ACTION HISTORY (LIFO Stack)");
            System.out.println("  [1] View all actions (most recent first)");
            System.out.println("  [2] Filter by ticket");
            System.out.println("  [3] View most recent action");
            System.out.println("  [0] Back");
            System.out.print("\n  Option: ");
                switch (readInt()) {
                    case 1:
                        header("ALL ACTIONS");
                        service.getHistory().list();
                        pause();
                        break;
                    case 2:
                        System.out.print("  Ticket ID: "); int id = readInt();
                        header("ACTIONS FOR TICKET #" + id);
                        service.getHistory().listByTicket(id);
                        pause();
                        break;
                    case 3:
                        Object action = service.getHistory().peek();
                        if (action != null) System.out.println("\n  >> " + action);
                        else System.out.println("  History is empty.");
                        pause();
                        break;
                    case 0:
                        return;
                    default:
                        error("Invalid option.");
                }
        }
    }

    //  HELPERS
    private void header(String title) {
        System.out.println("\n" + LINE);
        System.out.printf("  %s%n", title);
        System.out.println(SEP);
    }

    private void success(String msg) {
        System.out.println("\n  + " + msg);
    }

    private void error(String msg) {
        System.out.println("\n  X ERROR: " + msg);
    }

    private void pause() {
        System.out.print("\n  [Press ENTER to continue]");
        sc.nextLine();
    }

    private int readInt() {
        while (true) {
            try {
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.print("  Invalid value. Try again: ");
            }
        }
    }
}
