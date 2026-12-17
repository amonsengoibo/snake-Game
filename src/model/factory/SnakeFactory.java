package model.factory;
import model.Snake;
import model.SnakeGame;
import utils.FeaturesSnake;
import utils.Position;
public interface SnakeFactory {

    public Snake createSnake(Position pos);
    public Snake createSnake(FeaturesSnake featuresSnake);

    // Les comportements qui ont besoin de l'environnement peuvent recevoir
    // le jeu à la création. Les factories Random et Sequence n'en ont pas besoin.
    default Snake createSnake(Position pos, SnakeGame game){
        return createSnake(pos);
    }

    default Snake createSnake(FeaturesSnake featuresSnake, SnakeGame game){
        return createSnake(featuresSnake);
    }
    
}
