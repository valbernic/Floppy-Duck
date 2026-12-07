package patrones.command;

import patrones.strategy.DifficultyStrategy;

import modelo.GameModel;

/** ChangeDifficultyCommand — Command concreto */
public class ChangeDifficultyCommand implements Command {
    private final GameModel model;
    private final DifficultyStrategy next;
    private final DifficultyStrategy previous;

    public ChangeDifficultyCommand(GameModel model, DifficultyStrategy next) {
        this.model = model;
        this.next = next;
        this.previous = model.getStrategy();
    }

    @Override
    public void execute() {
        model.setStrategy(next);
    }

    @Override
    public void undo() {
        model.setStrategy(previous);
    }
}
