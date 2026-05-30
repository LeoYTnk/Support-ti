package src.estruturas;

import src.model.Call;
import java.util.ArrayList;
import java.util.List;

/**
 * BINARY SEARCH TREE
 */
public class ArvoreChamados {

    private static class Node {
        Call ticket;
        Node left, right;
        Node(Call ticket) { this.ticket = ticket; }
    }

    private Node root;
    private int size;

    /** Inserts a ticket into the BST by ID. O(log n) average. */
    public void insert(Call ticket) {
        root = insertRec(root, ticket);
        size++;
    }

    private Node insertRec(Node node, Call ticket) {
        if (node == null) return new Node(ticket);
        if (ticket.getId() < node.ticket.getId())
            node.left = insertRec(node.left, ticket);
        else if (ticket.getId() > node.ticket.getId())
            node.right = insertRec(node.right, ticket);
        else node.ticket = ticket; // update if same ID
        return node;
    }

    /** Searches for a ticket by ID. O(log n) average. */
    public Call findById(int id) {
        return findRec(root, id);
    }

    private Call findRec(Node node, int id) {
        if (node == null) return null;
        if (id == node.ticket.getId()) return node.ticket;
        if (id < node.ticket.getId()) return findRec(node.left, id);
        return findRec(node.right, id);
    }

    /** Returns all tickets in ascending ID order (in-order traversal). */
    public List<Call> listInOrder() {
        List<Call> list = new ArrayList<>();
        inOrder(root, list);
        return list;
    }

    private void inOrder(Node node, List<Call> list) {
        if (node == null) return;
        inOrder(node.left, list);
        list.add(node.ticket);
        inOrder(node.right, list);
    }

    /** Searches tickets by category (full traversal). */
    public List<Call> findByCategory(String category) {
        List<Call> result = new ArrayList<>();
        findCategoryRec(root, category.toLowerCase(), result);
        return result;
    }

    private void findCategoryRec(Node node, String category, List<Call> result) {
        if (node == null) return;
        if (node.ticket.getCategory().toLowerCase().contains(category))
            result.add(node.ticket);
        findCategoryRec(node.left, category, result);
        findCategoryRec(node.right, category, result);
    }

    /** Searches tickets by client name (full traversal). */
    public List<Call> findByClient(String clientName) {
        List<Call> result = new ArrayList<>();
        findClientRec(root, clientName.toLowerCase(), result);
        return result;
    }

    private void findClientRec(Node node, String name, List<Call> result) {
        if (node == null) return;
        if (node.ticket.getClient().getName().toLowerCase().contains(name))
            result.add(node.ticket);
        findClientRec(node.left, name, result);
        findClientRec(node.right, name, result);
    }

    /** Prints the BST structure visually. */
    public void printTree() {
        if (root == null) {
            System.out.println("  Tree is empty.");
            return;
        }
        System.out.println("  (Display: Root -> Left, Right)");
        printRec(root, "", true);
    }

    private void printRec(Node node, String prefix, boolean isRoot) {
        if (node == null) return;
        System.out.printf("  %s%s#%04d [%s]%n",
                prefix,
                isRoot ? "ROOT-> " : "+-> ",
                node.ticket.getId(),
                node.ticket.getTitle().length() > 20
                        ? node.ticket.getTitle().substring(0, 17) + "..."
                        : node.ticket.getTitle());
        if (node.left != null || node.right != null) {
            if (node.left != null)  printRec(node.left,  prefix + "  |   ", false);
            if (node.right != null) printRec(node.right, prefix + "      ", false);
        }
    }

    public boolean isEmpty() { return root == null; }
    public int getSize() { return size; }
}
