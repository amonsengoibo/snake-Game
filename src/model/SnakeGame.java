package model;

import java.util.ArrayList;
import java.util.concurrent.ThreadLocalRandom;
import utils.FeaturesSnake;
import utils.ItemType;
import utils.Position;
import utils.FeaturesItem;
//import utils.Position;

public class SnakeGame extends Game{    

    private static final double PROBABILITE_ITEM_SPECIAL = 0.25;
    private static final int DUREE_EFFET_TOURS = 20;
    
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
        this.snakes.add(snakeFactory.createSnake(featuresSnake, this));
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

        // Un serpent malade ne peut consommer aucun item. Une pomme ou un bonus
        // rencontré reste donc à sa place tant que le serpent est malade.
        for (Snake snake : snakes) {
            if (snake.isSick()) {
                continue;
            }

            Position head = snake.getPositions().get(0);
            FeaturesItem itemConsomme = null;
            for (FeaturesItem item : featuresItems) {
                boolean memeCase = item.getX() == head.getX()
                        && item.getY() == head.getY();
                if (memeCase) {
                    itemConsomme = item;
                    break;
                }
            }

            if (itemConsomme != null) {
                appliquerEffetItem(snake, itemConsomme.getItemType());
                featuresItems.remove(itemConsomme);
                faireApparaitreUnItem();
            }
        }

        // Les items influencent la taille et l'invincibilité, donc les collisions
        // sont résolues après leur collecte pour ce tour.
        resoudreCollisions();
        synchroniserSerpentsAffiches();
        notifyObservers();
    }

    private void appliquerEffetItem(Snake snake, ItemType itemType) {
        switch (itemType) {
            case APPLE:
                snake.eat();
                break;
            case SICK_BALL:
                snake.becomeSick(DUREE_EFFET_TOURS);
                break;
            case INVINCIBILITY_BALL:
                snake.becomeInvincible(DUREE_EFFET_TOURS);
                break;
            case BOX:
                if (ThreadLocalRandom.current().nextBoolean()) {
                    snake.becomeSick(DUREE_EFFET_TOURS);
                } else {
                    snake.becomeInvincible(DUREE_EFFET_TOURS);
                }
                break;
            default:
                throw new IllegalArgumentException("Type d'item inconnu : " + itemType);
        }
    }

    /** Applique les règles de mur, d'auto-collision et de collision entre serpents. */
    private void resoudreCollisions() {
        boolean[] elimines = new boolean[snakes.size()];
        boolean[] eliminesAvantCollisions = new boolean[snakes.size()];
        boolean[][] murs = inputMap.get_walls();

        for (int i = 0; i < snakes.size(); i++) {
            Snake snake = snakes.get(i);
            Position tete = snake.getPositions().get(0);

            // L'invincibilité permet de traverser les murs, pas son propre corps.
            if (!snake.isInvincible() && murs[tete.getX()][tete.getY()]) {
                elimines[i] = true;
            }
            if (teteDansSonPropreCorps(snake)) {
                elimines[i] = true;
            }
            eliminesAvantCollisions[i] = elimines[i];
        }

        for (int i = 0; i < snakes.size(); i++) {
            if (eliminesAvantCollisions[i]) {
                continue;
            }
            for (int j = i + 1; j < snakes.size(); j++) {
                if (eliminesAvantCollisions[j]
                        || !collisionEntre(snakes.get(i), snakes.get(j))) {
                    continue;
                }
                determinerVainqueurCollision(i, j, elimines);
            }
        }

        // Suppression en ordre inverse pour garder les indices des listes alignés.
        for (int i = elimines.length - 1; i >= 0; i--) {
            if (elimines[i]) {
                snakes.remove(i);
                featuresSnakes.remove(i);
            }
        }
    }

    private boolean teteDansSonPropreCorps(Snake snake) {
        Position tete = snake.getPositions().get(0);
        for (int i = 1; i < snake.getPositions().size(); i++) {
            Position segment = snake.getPositions().get(i);
            if (memePosition(tete, segment)) {
                return true;
            }
        }
        return false;
    }

    private boolean collisionEntre(Snake premier, Snake second) {
        Position tetePremier = premier.getPositions().get(0);
        Position teteSecond = second.getPositions().get(0);
        return teteDansSerpent(tetePremier, second)
                || teteDansSerpent(teteSecond, premier);
    }

    private boolean teteDansSerpent(Position tete, Snake snake) {
        for (Position segment : snake.getPositions()) {
            if (memePosition(tete, segment)) {
                return true;
            }
        }
        return false;
    }

    private boolean memePosition(Position premiere, Position seconde) {
        return premiere.getX() == seconde.getX() && premiere.getY() == seconde.getY();
    }

    /**
     * Un serpent invincible ne peut pas être éliminé par une collision ; si un
     * seul des deux est invincible, il survit et l'autre est éliminé.
     */
    private void determinerVainqueurCollision(int premier, int second, boolean[] elimines) {
        Snake snakePremier = snakes.get(premier);
        Snake snakeSecond = snakes.get(second);

        if (snakePremier.isInvincible() && snakeSecond.isInvincible()) {
            return;
        }
        if (snakePremier.isInvincible()) {
            elimines[second] = true;
            return;
        }
        if (snakeSecond.isInvincible()) {
            elimines[premier] = true;
            return;
        }

        int taillePremier = snakePremier.getPositions().size();
        int tailleSecond = snakeSecond.getPositions().size();
        if (taillePremier > tailleSecond) {
            elimines[second] = true;
        } else if (tailleSecond > taillePremier) {
            elimines[premier] = true;
        } else {
            elimines[premier] = true;
            elimines[second] = true;
        }
    }

    private void synchroniserSerpentsAffiches() {
        for (int i = 0; i < snakes.size(); i++) {
            featuresSnakes.get(i).setPositions(snakes.get(i).getPositions());
        }
    }

    /**
     * Appelée après la consommation d'un item, ajoute un item : une pomme
     * dans 75 % des cas, sinon l'un des trois items spéciaux avec la même probabilité.
     * L'item est placé sur une case libre (sans mur, serpent ni autre item).
     */
    private void faireApparaitreUnItem() {
        ArrayList<Position> casesLibres = new ArrayList<>();
        boolean[][] murs = inputMap.get_walls();

        for (int x = 0; x < inputMap.getSizeX(); x++) {
            for (int y = 0; y < inputMap.getSizeY(); y++) {
                if (!murs[x][y] && !estOccupeeParUnSerpent(x, y)
                        && !estOccupeeParUnItem(x, y)) {
                    casesLibres.add(new Position(x, y));
                }
            }
        }

        // Un plateau entièrement occupé ne permet pas de faire apparaître d'item.
        if (casesLibres.isEmpty()) {
            return;
        }

        ThreadLocalRandom aleatoire = ThreadLocalRandom.current();
        Position position = casesLibres.get(aleatoire.nextInt(casesLibres.size()));
        ItemType type = aleatoire.nextDouble() < PROBABILITE_ITEM_SPECIAL
                ? choisirItemSpecial(aleatoire)
                : ItemType.APPLE;

        featuresItems.add(new FeaturesItem(position.getX(), position.getY(), type));
    }

    private boolean estOccupeeParUnSerpent(int x, int y) {
        for (Snake snake : snakes) {
            for (Position position : snake.getPositions()) {
                if (position.getX() == x && position.getY() == y) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean estOccupeeParUnItem(int x, int y) {
        for (FeaturesItem item : featuresItems) {
            if (item.getX() == x && item.getY() == y) {
                return true;
            }
        }
        return false;
    }

    private ItemType choisirItemSpecial(ThreadLocalRandom aleatoire) {
        ItemType[] itemsSpeciaux = {
            ItemType.BOX,
            ItemType.SICK_BALL,
            ItemType.INVINCIBILITY_BALL
        };
        return itemsSpeciaux[aleatoire.nextInt(itemsSpeciaux.length)];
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
}
