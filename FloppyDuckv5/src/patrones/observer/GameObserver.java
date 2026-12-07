package patrones.observer;

import modelo.GameModel;

/** GameObserver — INTERFAZ del patrón OBSERVER (rol */
public interface GameObserver {
    /** El modelo llama a este método cada vez que algo cambió */
    void onModelChanged(GameModel m);
}
