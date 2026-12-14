package model;

import java.util.ArrayList;

import utils.FeaturesSnake;
import utils.FeaturesItem;
import utils.Position;

public class SnakeGame extends Game{
    
    
    private InputMap inputMap;
    private ArrayList<FeaturesSnake> featuresSnakes;
    private ArrayList<FeaturesItem> featuresItems;
    private ArrayList<Snake> snakes;

    public SnakeGame(int maxTurn, String layoutFileName){
        
        super(maxTurn);
        snakes = new ArrayList<>();
        this.inputMap = new InputMap(layoutFileName);
        

    }

    public void addSnake(String typeSnake, FeaturesSnake featuresSnake){
        SnakeFactory snakeFactory = FactoryProvider.getFactory(typeSnake);
        this.snakes.add(snakeFactory.createSnake(featuresSnake));
    }

    public void addSnake(String typeSnake, Position position){
        SnakeFactory snakeFactory = FactoryProvider.getFactory(typeSnake);
        this.snakes.add(snakeFactory.createSnake(position));
    }

    @Override
    public void reinitialize(){
        this.inputMap = new InputMap(this.inputMap.getFilename());
        super.reinitialize();
    }

    public void  initializeGame(){
        
        this.snakes.clear();
        Snake.setDimensionGrille(this.inputMap.getSizeX(), this.inputMap.getSizeY());
        this.featuresItems = inputMap.getStart_items() ;
        this.featuresSnakes = inputMap.getStart_snakes();
        
        
        for(FeaturesSnake features : this.featuresSnakes ){
            
            addSnake("random", features);
        }
        System.out.println("Snake instanciées");
        for(Snake snake: snakes){
            System.out.println(snake);
        }
        notifyObservers();
    }
    
    public void takeTurn(){
        System.out.println("Tour : "+ currentTurn);
        int i = 0; 
        for (Snake snake: snakes){
            snake.moveAgent();
            featuresSnakes.get(i).setPositions(snake.getPositions());
            i++;    
        }
        notifyObservers();
    }
    
    // vérifie si le nombre maximum de tours est atteint
    public boolean isGameOver(){
        return false;
    }

    //affichage d'un message de fin de jeu 
    public void gameOver(){
        
        System.out.println("Game over");

    }
    public int getSizeX(){
        return inputMap.getSizeX();
    }

    public int getSizeY(){
        return inputMap.getSizeY();
    }

    public boolean[][] get_walls(){
        return inputMap.get_walls();
    }

    public ArrayList<FeaturesSnake> getStart_snakes(){
        return inputMap.getStart_snakes();
    }

    public ArrayList<FeaturesItem> getStart_items(){
        return inputMap.getStart_items();
    }

    public ArrayList<FeaturesSnake> getFeatures_snakes(){
        return featuresSnakes;
    }

    public ArrayList<FeaturesItem> getFeatures_items(){
        return featuresItems;
    }
}
