package model;

import utils.Position;
import utils.FeaturesSnake;

public class DijkstraSnakeFactory implements SnakeFactory {
    
    public Snake createSnake(Position pos){

        System.out.println("Création de Snake Random");
        
        DijkstraSnake dijkstra = new DijkstraSnake(pos);
        
        BehaviourSnake behaviour = new BehaviourDijkstra(dijkstra);
        
        dijkstra.setBehaviour(behaviour);
        
        return dijkstra;
        
    }
    
    public Snake createSnake(FeaturesSnake featuresSnake){

        System.out.println("Création de Snake Random");
        
        DijkstraSnake dijkstra = new DijkstraSnake(featuresSnake);
        
        BehaviourSnake behaviour = new BehaviourDijkstra(dijkstra);
        
        dijkstra.setBehaviour(behaviour);
        
        return dijkstra;
        
    }

}
