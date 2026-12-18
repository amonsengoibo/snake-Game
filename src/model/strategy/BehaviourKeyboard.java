package model.strategy;

import model.Snake;
import utils.AgentAction;

/** Exécute une action clavier déjà déposée dans le tampon, au prochain tour. */
public class BehaviourKeyboard implements BehaviourSnake {
    private final Snake snake;
    private final KeyboardActionBuffer actionBuffer;

    public BehaviourKeyboard(Snake snake, KeyboardActionBuffer actionBuffer) {
        if (snake == null || actionBuffer == null) {
            throw new IllegalArgumentException("Le serpent et le tampon clavier sont requis");
        }
        this.snake = snake;
        this.actionBuffer = actionBuffer;
    }

    @Override
    public void executeMove() {
        AgentAction action = actionBuffer.consume();
        if (action != null && snake.isLegalMove(action)) {
            snake.move(action);
        }
    }

    @Override
    public String toString() {
        return "Keyboard Behaviour";
    }
}
