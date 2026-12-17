package model.factory;

import model.SequenceSnake;
import model.Snake;
import model.strategy.BehaviourSequence;
import utils.FeaturesSnake;
import utils.Position;

/** Fabrique un SequenceSnake et lui associe son comportement séquentiel. */
public class SequenceSnakeFactory implements SnakeFactory {

    @Override
    public Snake createSnake(Position position) {
        SequenceSnake snake = new SequenceSnake(position);
        snake.setBehaviour(new BehaviourSequence(snake));
        return snake;
    }

    @Override
    public Snake createSnake(FeaturesSnake featuresSnake) {
        SequenceSnake snake = new SequenceSnake(featuresSnake);
        snake.setBehaviour(new BehaviourSequence(snake));
        return snake;
    }
}
