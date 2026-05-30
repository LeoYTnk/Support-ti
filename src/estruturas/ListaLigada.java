package src.estruturas;

/**
 * GENERIC LINKED LIST
 * Simple singly-linked implementation without java.util.
 */
public class ListaLigada<T> {

    private static class Node<T> {
        T data;
        Node<T> next;
        Node(T data) { this.data = data; }
    }

    private Node<T> head;
    private int size;

    /** Appends to the end. O(n) */
    public void add(T data) {
        Node<T> newNode = new Node<>(data);
        if (head == null) {
            head = newNode;
        } else {
            Node<T> current = head;
            while (current.next != null) current = current.next;
            current.next = newNode;
        }
        size++;
    }

    /** Removes the first element matching the given predicate. */
    public boolean remove(java.util.function.Predicate<T> condition) {
        if (head == null) return false;
        if (condition.test(head.data)) {
            head = head.next;
            size--;
            return true;
        }
        Node<T> prev = head;
        Node<T> current = head.next;
        while (current != null) {
            if (condition.test(current.data)) {
                prev.next = current.next;
                size--;
                return true;
            }
            prev = current;
            current = current.next;
        }
        return false;
    }

    /** Returns the first element matching the given predicate. */
    public T find(java.util.function.Predicate<T> condition) {
        Node<T> current = head;
        while (current != null) {
            if (condition.test(current.data)) return current.data;
            current = current.next;
        }
        return null;
    }

    /** Prints all elements using toString(). */
    public void list() {
        if (head == null) {
            System.out.println("  List is empty.");
            return;
        }
        Node<T> current = head;
        int i = 1;
        while (current != null) {
            System.out.printf("  %02d. %s%n", i++, current.data);
            current = current.next;
        }
    }

    @SuppressWarnings("unchecked")
    public T[] toArray() {
        Object[] arr = new Object[size];
        Node<T> current = head;
        for (int i = 0; i < size; i++) {
            arr[i] = current.data;
            current = current.next;
        }
        return (T[]) arr;
    }

    public boolean isEmpty() { return size == 0; }
    public int getSize() { return size; }
}
