package patrones.command;

import java.util.ArrayDeque;
import java.util.Deque;

/** CommandHistory — el INVOKER del patrón Command */
public class CommandHistory {
    private final Deque<Command> undoStack = new ArrayDeque<Command>();
    private final Deque<Command> redoStack = new ArrayDeque<Command>();

    /** Ejecuta un comando nuevo y lo registra para poder deshacerlo */
    public void run(Command c) {
        c.execute();
        undoStack.push(c);
        redoStack.clear();
    }

    /** Deshace la última acción (si hay) y la deja disponible para rehacer */
    public void undo() {
        if (!undoStack.isEmpty()) {
            Command c = undoStack.pop();
            c.undo();
            redoStack.push(c);
        }
    }

    /** Vuelve a hacer la última acción deshecha (si hay) */
    public void redo() {
        if (!redoStack.isEmpty()) {
            Command c = redoStack.pop();
            c.execute();
            undoStack.push(c);
        }
    }

    /** La vista usa esto para habilitar o deshabilitar el ítem "Deshacer" */
    public boolean canUndo() {
        return !undoStack.isEmpty();
    }

    /** La vista usa esto para habilitar o deshabilitar el ítem "Rehacer" */
    public boolean canRedo() {
        return !redoStack.isEmpty();
    }

    /** Olvida todo el historial (por ejemplo, tras importar un ranking nuevo) */
    public void clear() {
        undoStack.clear();
        redoStack.clear();
    }
}
