package model;
import utils.FeaturesSnake;
import utils.Position;
public interface SnakeFactory {

    public Snake createSnake(Position pos);
    public Snake createSnake(FeaturesSnake featuresSnake);
    
}
