package model;
import utils.FeaturesSnake;
import utils.Position;
public interface SnakeFactory {
    public Snake createSnake(FeaturesSnake featuresSnake, int l, int h);
}
