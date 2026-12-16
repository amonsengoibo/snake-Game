package model;

import utils.Position;
import utils.FeaturesSnake;

public class RandomSnakeFactory implements SnakeFactory {
    
    public Snake createSnake(Position pos){

        System.out.println("Création de Snake Random");
        
        RandomSnake randSnake = new RandomSnake(pos);
        
        BehaviourSnake behaviour = new BehaviourRandomSnake(randSnake);
        
        randSnake.setBehaviour(behaviour);
        

        return randSnake;
        
    }
    
    public Snake createSnake(FeaturesSnake featuresSnake){

        System.out.println("Création de Snake Random");
        
        RandomSnake randSnake = new RandomSnake(featuresSnake);
        
        BehaviourSnake behaviour = new BehaviourRandomSnake(randSnake);
        
        randSnake.setBehaviour(behaviour);
        

        return randSnake;
        
    }

}
 