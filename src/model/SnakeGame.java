package model;

import java.util.ArrayList;
import utils.FeaturesSnake;
//import utils.ItemType;
import utils.Position;
import utils.FeaturesItem;
//import utils.Position;

public class SnakeGame extends Game{    
    
    private InputMap inputMap;
    private ArrayList<FeaturesSnake> featuresSnakes;
    private ArrayList<FeaturesItem> featuresItems;
    private ArrayList<Snake> snakes;
    private final String snakeType;

    public SnakeGame(int maxTurn, String layoutFileName){
        this(maxTurn, layoutFileName, "random");
    }

    public SnakeGame(int maxTurn, String layoutFileName, String snakeType){
        
        super(maxTurn);
        if (snakeType == null || snakeType.trim().isEmpty()) {
            throw new IllegalArgumentException("Le type de serpent ne peut pas être vide");
        }
        snakes = new ArrayList<>();
        this.snakeType = snakeType;
        this.inputMap = new InputMap(layoutFileName);
        

    }
    public void reinitialize(){

        String fileName = inputMap.getFilename();
        this.inputMap = new InputMap(fileName);
        snakes.clear();
        init();

    }
    public void addSnake(String typeSnake, FeaturesSnake featuresSnake){
        SnakeFactory snakeFactory = FactoryProvider.getFactory(typeSnake);
        this.snakes.add(snakeFactory.createSnake(featuresSnake));
    }

    public void  initializeGame(){
        
        Snake.setDimensionGrille(this.inputMap.getSizeX(), this.inputMap.getSizeY());
        this.featuresItems = inputMap.getStart_items() ;
        this.featuresSnakes = inputMap.getStart_snakes();        
        
        for(FeaturesSnake features : this.featuresSnakes ){
            
            addSnake(this.snakeType, features);
        }
        System.out.println("Snake instanciées");
        for(Snake snake: snakes){
            System.out.println(snake);
        }
        notifyObservers();
    }
    
    public void takeTurn() {
        System.out.println("Tour : " + currentTurn);
        for (int i = 0; i < snakes.size(); i++) {
            Snake snake = snakes.get(i);
            snake.moveAgent();

            // Après le mouvement, seule la tête peut consommer un item.
            Position head = snake.getPositions().get(0);
            FeaturesItem pommeConsommee = null;

            // Pour l'instant, les items spéciaux ne sont pas consommés ici.
            for (FeaturesItem item : featuresItems) {
                boolean estUnePomme = item.getItemType() == utils.ItemType.APPLE;
                boolean memeCase = item.getX() == head.getX()
                        && item.getY() == head.getY();

                if (estUnePomme && memeCase) {
                    pommeConsommee = item;
                    break;
                }
            }

            // eat() réutilise la position de queue sauvegardée par move().
            // On enlève ensuite la pomme de la liste affichée par la vue.
            if (pommeConsommee != null) {
                snake.eat();
                featuresItems.remove(pommeConsommee);
            }

            // Synchronise la fiche affichée avec la position réelle du serpent.
            featuresSnakes.get(i).setPositions(snake.getPositions());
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
