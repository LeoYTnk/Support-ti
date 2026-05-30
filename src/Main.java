package src;

import src.service.SupportSystemService;
import src.ui.ConsoleUI;

/**
 *   FilaPrioridade -> tickets waiting to be attended, sorted by priority
 *   PilhaHistorico -> action log in LIFO order
 *   ListaLigada<T> -> client, technician, and active ticket registries
 *   ArvoreChamados -> index of resolved tickets, searchable by ID
 */
public class Main {
    public static void main(String[] args) {
        SupportSystemService service = new SupportSystemService();
        ConsoleUI ui = new ConsoleUI(service);
        ui.start();
    }
}
