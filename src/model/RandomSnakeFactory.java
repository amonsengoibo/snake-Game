package model;

//import utils.Position;
import utils.FeaturesSnake;
public class RandomSnakeFactory implements SnakeFactory {
    
    
    public Snake createSnake(FeaturesSnake featuresSnake, int l, int h){

        System.out.println("Création de Snake Random");
        
        RandomSnake randSnake = new RandomSnake(featuresSnake, l, h);
        
        BehaviourSnake behaviour = new BehaviourRandomSnake(randSnake);
        
        randSnake.setBehaviour(behaviour);
        

        return randSnake;
        
    }

}
 