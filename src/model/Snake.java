package model;

import utils.AgentAction;
import utils.ColorSnake;
import utils.FeaturesSnake;
import java.util.ArrayList;
import utils.Position;
import model.strategy.BehaviourSnake;
//import java.util.List;
//import utils.ItemType;


public abstract class Snake {
    
    // ### A mettre en commentaire ###
    protected  FeaturesSnake featuresSnake;

    ArrayList<Position> positions;
	
	private AgentAction lastAction;
	
	private ColorSnake colorSnake;
	
	private boolean isInvincible;

	private boolean isSick;

    private int invincibilityTurnsRemaining;

    private int sickTurnsRemaining;
	
    private BehaviourSnake strategySnake;

    private int taille;

    private Position anciennePositionQueue;

    private static int LARGEURGRILLE;
    private static int HAUTEURGRILLE;
    private static int NB_SNAKE = 0;

    // ## Trouver un moyen de Snake de connaitre largeur et la hauteur sans être des attributs de Snake
    Snake(Position pos){
        this(createDefaultFeatures(pos));
    }

    private static FeaturesSnake createDefaultFeatures(Position pos) {
        ColorSnake color = (NB_SNAKE == 0) ? ColorSnake.Green : ColorSnake.Red;
        ArrayList<Position> initialPositions = new ArrayList<>();
        initialPositions.add(new Position(pos.getX(), pos.getY()));
        return new FeaturesSnake(initialPositions, AgentAction.MOVE_DOWN,
                color, false, false);
    }
    
    // ### A mettre en commentaire ###
    Snake(FeaturesSnake featuresSnake){
        NB_SNAKE++;

        // ## A mettre en commentaire ##
        this.featuresSnake  = featuresSnake;

        this.taille = featuresSnake.getPositions().size();
        
        this.positions = featuresSnake.getPositions();

        this.lastAction = featuresSnake.getLastAction();
        
        this.colorSnake = featuresSnake.getColorSnake();

        this.isInvincible = featuresSnake.isInvincible();

        this.isSick = featuresSnake.isSick();

        this.invincibilityTurnsRemaining = isInvincible ? 20 : 0;

        this.sickTurnsRemaining = isSick ? 20 : 0;

        this.featuresSnake.setPositions(this.positions);


    }
    public static void setDimensionGrille(int l, int h){
        LARGEURGRILLE = l; 

        HAUTEURGRILLE = h;
    }
    public static int getLargeurGrille(){
        return LARGEURGRILLE;
    }
    public static int getHauteurGrille(){
        return HAUTEURGRILLE;
    }
    public AgentAction getLastAction(){
        return this.lastAction;
    }
    public String getLastActionToString(){
        
        AgentAction action = featuresSnake.getLastAction();
        String s = null;

        switch(action) {
                
            case MOVE_UP:
                
                s = "UP";
                

            case MOVE_DOWN: 

                s = "DOWN";

            case MOVE_LEFT:

                s = "LEFT";
                
            case MOVE_RIGHT:
                
                s = "RIGHT";

                
        }

        return s;

    }
    public ColorSnake getColor(){ return this.colorSnake; }
    
    public String getColorToString(){ 
        ColorSnake color = this.colorSnake; 
        switch (color) {
            case Green:
                return "vert";
                
            case Red:
                return "rouge";

            default:
                throw new RuntimeException("Unknown color");
        }
        
    }
    public void setBehaviour(BehaviourSnake strategySnake){
        this.strategySnake = strategySnake;
    }

    public BehaviourSnake getBehaviour(){ return strategySnake; }

    public void setFeaturesSnake(FeaturesSnake featuresSnake){
        this.featuresSnake = featuresSnake;
    }

    public FeaturesSnake geFeaturesSnake(){
        return this.featuresSnake;
    }
    /* 
    ##### A completer #####
    ------ Quand l'agent sort du plateau gérer sa sortie 
    et son entrée de l'autre coté ------
    */
    public boolean isLegalMove(AgentAction action){
        if (action == null) {
            return false;
        }
        // Un serpent sans corps n'est pas empêché de faire demi-tour.
        if (positions.size() <= 1) {
            return true;
        }

        switch (lastAction) {
            case MOVE_DOWN:
                return action != AgentAction.MOVE_UP;
            case MOVE_LEFT:
                return action != AgentAction.MOVE_RIGHT;
            case MOVE_UP:
                return action != AgentAction.MOVE_DOWN;
            case MOVE_RIGHT:
                return action != AgentAction.MOVE_LEFT;
            default:
                return true;
        }
    }
    // ####

    /*
    #### A completer ####
     */
    public ArrayList<Position> getPositions(){
        return this.positions;
    }
    public void eat(){
        if (anciennePositionQueue == null) {
            throw new IllegalStateException(
                "eat() doit être appelé après le déplacement du serpent"
            );
        }

        // L'ancienne case de queue devient le nouveau segment final.
        this.positions.add(new Position(
            anciennePositionQueue.getX(),
            anciennePositionQueue.getY()
        ));
        anciennePositionQueue = null;
        this.taille = this.positions.size();
        this.featuresSnake.setPositions(this.positions);
    }
    public void moveAgent(){
        
        strategySnake.executeMove();

    }
    public void move(AgentAction action){
        if (!isLegalMove(action)) {
            throw new IllegalArgumentException("Déplacement interdit : " + action);
        }
        if (LARGEURGRILLE <= 0 || HAUTEURGRILLE <= 0) {
            throw new IllegalStateException("Les dimensions de la grille ne sont pas définies");
        }

        // Sauvegarde l'ancienne queue avant de déplacer le serpent.
        Position queue = positions.get(positions.size() - 1);
        anciennePositionQueue = new Position(queue.getX(), queue.getY());

        Position nouvelleTete = getNextHeadPosition(action);

        // Chaque segment prend l'ancienne position du segment précédent.
        // On parcourt la liste à l'envers pour préserver ces anciennes positions.
        for (int i = positions.size() - 1; i > 0; i--) {
            Position precedent = positions.get(i - 1);
            positions.set(i, new Position(precedent.getX(), precedent.getY()));
        }

        // La nouvelle tête devient le premier élément de la liste.
        positions.set(0, nouvelleTete);

        // Synchronise la direction et les positions dans les données de la vue.
        this.lastAction = action;
        featuresSnake.setLastAction(action);
        featuresSnake.setPositions(positions);
    }

    // Calcule la nouvelle case de la tête sans encore modifier les segments.
    public Position getNextHeadPosition(AgentAction action) {
        Position head = positions.get(0);
        int x = head.getX();
        int y = head.getY();

        switch (action) {
            case MOVE_UP:
                y--;
                break;
            case MOVE_DOWN:
                y++;
                break;
            case MOVE_LEFT:
                x--;
                break;
            case MOVE_RIGHT:
                x++;
                break;
            default:
                throw new IllegalArgumentException("Action inconnue : " + action);
        }

        return new Position(
            Math.floorMod(x, LARGEURGRILLE),
            Math.floorMod(y, HAUTEURGRILLE)
        );
    }
    /*
    Origine de la grille le coin supérieur gauche
    */

    public void goLeft(){
        move(AgentAction.MOVE_LEFT);
    }

    public void goRight(){
        move(AgentAction.MOVE_RIGHT);
    }

    public void goUp(){
        move(AgentAction.MOVE_UP);
    }

    public void goDown(){
        move(AgentAction.MOVE_DOWN);
    }
    
    public boolean isInvincible(){
        return this.isInvincible;
    }
    public boolean isSick(){
        return this.isSick;
    }

    public void becomeInvincible(int durationInTurns) {
        if (durationInTurns <= 0) {
            throw new IllegalArgumentException("La durée doit être positive");
        }
        invincibilityTurnsRemaining = durationInTurns;
        isInvincible = true;
        featuresSnake.setInvincible(true);
    }

    public void becomeSick(int durationInTurns) {
        if (durationInTurns <= 0) {
            throw new IllegalArgumentException("La durée doit être positive");
        }
        sickTurnsRemaining = durationInTurns;
        isSick = true;
        featuresSnake.setSick(true);
    }

    /** Fait avancer d'un tour les durées des effets déjà actifs. */
    public void advanceStatusDurations() {
        if (invincibilityTurnsRemaining > 0) {
            invincibilityTurnsRemaining--;
            if (invincibilityTurnsRemaining == 0) {
                isInvincible = false;
                featuresSnake.setInvincible(false);
            }
        }
        if (sickTurnsRemaining > 0) {
            sickTurnsRemaining--;
            if (sickTurnsRemaining == 0) {
                isSick = false;
                featuresSnake.setSick(false);
            }
        }
    }
    public String toString(){

        return getColorToString() + " " + strategySnake.toString();
    }
    
}
