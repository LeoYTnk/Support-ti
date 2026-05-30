package src.estruturas;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * STACK
 * Implemented with linked nodes (no java.util)
 */
public class PilhaHistorico {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("MM/dd/yyyy HH:mm:ss");

    public static class Action {
        public final int ticketId;
        public final String description;
        public final String user;
        public final LocalDateTime timestamp;

        public Action(int ticketId, String description, String user) {
            this.ticketId = ticketId;
            this.description = description;
            this.user = user;
            this.timestamp = LocalDateTime.now();
        }

        @Override
        public String toString() {
            return String.format("[%s] Ticket #%04d | %s — by: %s",
                    timestamp.format(FMT), ticketId, description, user);
        }
    }

    private static class Node {
        Action action;
        Node next;
        Node(Action action) { this.action = action; }
    }

    private Node top;
    private int size;

    public void push(int ticketId, String description, String user) {
        Node newNode = new Node(new Action(ticketId, description, user));
        newNode.next = top;
        top = newNode;
        size++;
    }

    public Action pop() {
        if (isEmpty()) return null;
        Action action = top.action;
        top = top.next;
        size--;
        return action;
    }

    public Action peek() {
        return isEmpty() ? null : top.action;
    }

    public boolean isEmpty() { return top == null; }
    public int getSize() { return size; }

    /** Lists all actions from top (most recent) to bottom (oldest). */
    public void list() {
        if (isEmpty()) {
            System.out.println("  History is empty.");
            return;
        }
        Node current = top;
        int i = 1;
        while (current != null) {
            System.out.printf("  %02d. %s%n", i++, current.action);
            current = current.next;
        }
    }

    /** Filters actions for a specific ticket. */
    public void listByTicket(int ticketId) {
        Node current = top;
        boolean found = false;
        while (current != null) {
            if (current.action.ticketId == ticketId) {
                System.out.println("  >> " + current.action);
                found = true;
            }
            current = current.next;
        }
        if (!found) System.out.println("  No actions recorded for ticket #" + ticketId);
    }
}
