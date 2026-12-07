package Main;
import javax.swing.SwingUtilities;

import controlador.GameController;

/** Main — punto de entrada del programa */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new GameController().start());
    }
}
