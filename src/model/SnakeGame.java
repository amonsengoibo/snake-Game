package model;

import java.util.ArrayList;
import model.factory.FactoryProvider;
import model.factory.SnakeFactory;
import model.strategy.KeyboardActionBuffer;
import utils.FeaturesItem;
import utils.FeaturesSnake;
import utils.AgentAction;

public class SnakeGame extends Game{    
    
    private InputMap inputMap;
    private ItemManager itemManager;
    private final CollisionResolver collisionResolver = new CollisionResolver();
    private ArrayList<FeaturesSnake> featuresSnakes;
    private ArrayList<FeaturesItem> featuresItems;
    private ArrayList<Snake> snakes;
    private final String snakeType;
    private final KeyboardActionBuffer keyboardActionBuffer = new KeyboardActionBuffer();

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
        this.itemManager = new ItemManager(this.inputMap);

    }
    public void reinitialize(){

        String fileName = inputMap.getFilename();
        changeLayout(fileName);
    }

    /** Charge un autre layout et démarre une nouvelle partie dessus. */
    public void changeLayout(String layoutFileName) {
        this.inputMap = new InputMap(layoutFileName);
        this.itemManager = new ItemManager(this.inputMap);
        snakes.clear();
        init();
    }
    public void addSnake(String typeSnake, FeaturesSnake featuresSnake){
        SnakeFactory snakeFactory = FactoryProvider.getFactory(typeSnake);
        this.snakes.add(snakeFactory.createSnake(featuresSnake, this));
    }

    public void  initializeGame(){
        
        keyboardActionBuffer.clear();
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

        // Les effets déjà actifs perdent un tour avant le prochain déplacement.
        for (Snake snake : snakes) {
            snake.advanceStatusDurations();
        }

        // Tous les serpents se déplacent avant la résolution des interactions.
        for (int i = 0; i < snakes.size(); i++) {
            Snake snake = snakes.get(i);
            snake.moveAgent();
            featuresSnakes.get(i).setPositions(snake.getPositions());
        }

        itemManager.processItems(snakes, featuresItems);

        // Les items influencent la taille et l'invincibilité, donc les collisions
        // sont résolues après leur collecte pour ce tour.
        supprimerSerpentsElimines(
            collisionResolver.findEliminatedSnakes(snakes, inputMap.get_walls())
        );
        itemManager.ensureCollectibleAvailable(snakes, featuresItems);
        synchroniserSerpentsAffiches();
        notifyObservers();
    }

    private void supprimerSerpentsElimines(boolean[] elimines) {
        // Suppression en ordre inverse pour garder les indices des listes alignés.
        for (int i = elimines.length - 1; i >= 0; i--) {
            if (elimines[i]) {
                snakes.remove(i);
                featuresSnakes.remove(i);
            }
        }
    }

    private void synchroniserSerpentsAffiches() {
        for (int i = 0; i < snakes.size(); i++) {
            featuresSnakes.get(i).setPositions(snakes.get(i).getPositions());
        }
    }

    // vérifie si le nombre maximum de tours est atteint
    public boolean isGameOver(){
        return snakes.isEmpty();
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

    public KeyboardActionBuffer getKeyboardActionBuffer() {
        return keyboardActionBuffer;
    }

    @Override
    protected boolean isStepReady() {
        return !isKeyboardControlled() || keyboardActionBuffer.hasPendingAction();
    }

    @Override
    protected void awaitStepReady() throws InterruptedException {
        if (isKeyboardControlled()) {
            keyboardActionBuffer.awaitAction();
        }
    }

    public boolean submitKeyboardAction(AgentAction action) {
        return isKeyboardControlled() && keyboardActionBuffer.submit(action);
    }

    private boolean isKeyboardControlled() {
        return "keyboard".equals(snakeType) || "human".equals(snakeType);
    }
}
