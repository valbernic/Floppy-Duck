package patrones.command;

/** Command — INTERFAZ del patrón COMMAND (rol */
public interface Command {
    /** Realiza la acción (también se usa para REHACER) */
    void execute();

    /** Revierte exactamente lo que hizo execute() */
    void undo();
}
