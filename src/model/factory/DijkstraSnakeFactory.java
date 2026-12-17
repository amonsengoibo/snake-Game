package model.factory;

import model.DijkstraSnake;
import model.Snake;
import model.SnakeGame;
import model.strategy.BehaviourDijkstra;
import utils.Position;
import utils.FeaturesSnake;

public class DijkstraSnakeFactory implements SnakeFactory {

    public Snake createSnake(Position pos){
        return creerSnake(new DijkstraSnake(pos), null);
    }
    
    public Snake createSnake(FeaturesSnake featuresSnake){
        return creerSnake(new DijkstraSnake(featuresSnake), null);
    }

    @Override
    public Snake createSnake(Position pos, SnakeGame game) {
        return creerSnake(new DijkstraSnake(pos), game);
    }

    @Override
    public Snake createSnake(FeaturesSnake featuresSnake, SnakeGame game) {
        return creerSnake(new DijkstraSnake(featuresSnake), game);
    }

    private DijkstraSnake creerSnake(DijkstraSnake snake, SnakeGame game) {
        snake.setBehaviour(new BehaviourDijkstra(snake, game));
        return snake;
    }
}
