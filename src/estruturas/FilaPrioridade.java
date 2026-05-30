package src.estruturas;

import src.model.Call;

/**
 * PRIORITY QUEUE
 * Tickets with higher priority are dequeued first.
 */
public class FilaPrioridade {

    private Call[] heap;
    private int size;
    private static final int INITIAL_CAPACITY = 16;

    public FilaPrioridade() {
        heap = new Call[INITIAL_CAPACITY];
        size = 0;
    }

    /** Inserts a ticket maintaining the heap property. O(log n) */
    public void enqueue(Call ticket) {
        if (size == heap.length) expand();
        heap[size] = ticket;
        siftUp(size);
        size++;
    }

    /** Removes and returns the highest-priority ticket. O(log n) */
    public Call dequeue() {
        if (isEmpty()) return null;
        Call top = heap[0];
        heap[0] = heap[size - 1];
        heap[size - 1] = null;
        size--;
        siftDown(0);
        return top;
    }

    /** Returns without removing the highest-priority ticket. O(1) */
    public Call peek() {
        return isEmpty() ? null : heap[0];
    }

    public boolean isEmpty() { return size == 0; }
    public int getSize() { return size; }

    private void siftUp(int i) {
        while (i > 0) {
            int parent = (i - 1) / 2;
            if (heap[i].compareTo(heap[parent]) < 0) {
                swap(i, parent);
                i = parent;
            } else break;
        }
    }

    private void siftDown(int i) {
        while (true) {
            int largest = i;
            int left = 2 * i + 1;
            int right = 2 * i + 2;
            if (left < size && heap[left].compareTo(heap[largest]) < 0) largest = left;
            if (right < size && heap[right].compareTo(heap[largest]) < 0) largest = right;
            if (largest == i) break;
            swap(i, largest);
            i = largest;
        }
    }

    private void swap(int a, int b) {
        Call tmp = heap[a];
        heap[a] = heap[b];
        heap[b] = tmp;
    }

    private void expand() {
        Call[] newHeap = new Call[heap.length * 2];
        System.arraycopy(heap, 0, newHeap, 0, heap.length);
        heap = newHeap;
    }

    /** Returns a snapshot of tickets sorted by priority (for listing). */
    public Call[] toArray() {
        FilaPrioridade copy = new FilaPrioridade();
        for (int i = 0; i < size; i++) copy.enqueue(heap[i]);
        Call[] result = new Call[size];
        for (int i = 0; i < result.length; i++) result[i] = copy.dequeue();
        return result;
    }
}
