package model.factory;

import model.KeyboardSnake;
import model.Snake;
import model.SnakeGame;
import model.strategy.BehaviourKeyboard;
import model.strategy.KeyboardActionBuffer;
import utils.FeaturesSnake;
import utils.Position;

/** Crée des serpents pilotés par le tampon d'actions du jeu. */
public class KeyboardSnakeFactory implements SnakeFactory {
    @Override
    public Snake createSnake(Position position) {
        KeyboardSnake snake = new KeyboardSnake(position);
        snake.setBehaviour(new BehaviourKeyboard(snake, new KeyboardActionBuffer()));
        return snake;
    }

    @Override
    public Snake createSnake(FeaturesSnake featuresSnake) {
        KeyboardSnake snake = new KeyboardSnake(featuresSnake);
        snake.setBehaviour(new BehaviourKeyboard(snake, new KeyboardActionBuffer()));
        return snake;
    }

    @Override
    public Snake createSnake(FeaturesSnake featuresSnake, SnakeGame game) {
        KeyboardSnake snake = new KeyboardSnake(featuresSnake);
        snake.setBehaviour(new BehaviourKeyboard(snake, game.getKeyboardActionBuffer()));
        return snake;
    }
}
