package patrones.command;

import modelo.GameModel;
import modelo.ScoreEntry;

/** DeleteScoreCommand — Command concreto */
public class DeleteScoreCommand implements Command {
    private final GameModel model;
    private final ScoreEntry entry;
    private int index = -1;

    public DeleteScoreCommand(GameModel model, ScoreEntry entry) {
        this.model = model;
        this.entry = entry;
    }

    @Override
    public void execute() {
        index = model.getRanking().indexOf(entry);
        if (index >= 0) {
            model.removeEntry(entry);
        }
    }

    @Override
    public void undo() {
        if (index >= 0) {
            model.insertEntry(index, entry);
        }
    }
}
