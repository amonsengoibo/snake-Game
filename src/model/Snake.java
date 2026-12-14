package model;

import utils.AgentAction;
import utils.ColorSnake;
import utils.FeaturesSnake;
import java.util.ArrayList;
import utils.Position;
//import java.util.List;
//import utils.ItemType;


public abstract class Snake {
    
    // ### A mettre en commentaire ###
    protected  FeaturesSnake featuresSnake;

    ArrayList<Position> positions;
	
	private AgentAction lastAction;
	
	ColorSnake colorSnake;
	
	boolean isInvincible;

	boolean isSick;
	
    private BehaviourSnake strategySnake;

    private int taille;

    private static int LARGEURGRILLE;
    private static int HAUTEURGRILLE;

    // ## Trouver un moyen de Snake de connaitre largeur et la hauteur sans être des attributs de Snake
    Snake(Position pos){
        this(createDefaultFeatures(pos));
    }

    private static FeaturesSnake createDefaultFeatures(Position pos) {
        ArrayList<Position> initialPositions = new ArrayList<>();
        initialPositions.add(new Position(pos.getX(), pos.getY()));
        return new FeaturesSnake(initialPositions, AgentAction.MOVE_DOWN,
                ColorSnake.Green, false, false);
    }
    
    // ### A mettre en commentaire ###
    Snake(FeaturesSnake featuresSnake){
        
        // ## A mettre en commentaire ##
        this.featuresSnake  = featuresSnake;

        this.taille = featuresSnake.getPositions().size();
        
        this.positions = featuresSnake.getPositions();

        this.lastAction = featuresSnake.getLastAction();
        
        this.colorSnake = featuresSnake.getColorSnake();

        this.isInvincible = featuresSnake.isInvincible();

        this.isSick = featuresSnake.isSick();

        this.featuresSnake.setPositions(this.positions);


    }
    public static void setDimensionGrille(int l, int h){
        LARGEURGRILLE = l; 

        HAUTEURGRILLE = h;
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
        boolean b = false;
        switch(getLastAction()){
            case MOVE_DOWN:
                b = (action != AgentAction.MOVE_UP);
                break;
            case MOVE_LEFT:
                b = (action != AgentAction.MOVE_RIGHT);
                break;
            case MOVE_UP:
                b = (action != AgentAction.MOVE_DOWN);
                break;
            case MOVE_RIGHT:
                b = (action != AgentAction.MOVE_LEFT);
                break;
            
        }
        return b;
        
    }
    // ####

    /*
    #### A completer ####
     */
    public ArrayList<Position> getPositions(){
        return this.positions;
    }
    public void eat(){
        
        Position lastPos = this.positions.get(0);
        AgentAction LastAction = featuresSnake.getLastAction();
        
        int x = 0, y = 0;
        switch(LastAction){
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

        }
        this.positions.add(0, new Position(lastPos.getX()+x, lastPos.getY()+y)); // ## Ajoute en tête de liste 
        this.taille++;
    }
    public void moveAgent(){
        
        strategySnake.executeMove();

    }
    public void move(AgentAction action){  
        System.out.print("Le serpent bouge");
        switch(action) {
                
            case MOVE_UP:
                
                goUp();
                break;

            case MOVE_DOWN: 
                goDown();
                break;
                
            case MOVE_LEFT:
                goLeft();
                break;
                
            case MOVE_RIGHT:
                goRight();
                
                break;
                
        }
        featuresSnake.setLastAction(action);
    }
    /*
    Origine de la grille le coin supérieur gauche
    */

    public void goLeft(){
        String color = getColorToString();
        System.out.println("Le serpent "+ color + " Tourne à gauche");
        ArrayList<Position> positions = this.getPositions();
        for (Position pos : this.positions){
            int x = pos.getX(); 
            pos.setX(Math.floorMod(x-1, LARGEURGRILLE));
        }
    
        this.positions = positions;
        
    }

    public void goRight(){
        String color = getColorToString();
        System.out.println("Le serpent "+ color + " Tourne à droite");
        ArrayList<Position> positions = this.getPositions();
        for (Position pos : positions){
            int x = pos.getX();
            pos.setX(Math.floorMod(x+1, LARGEURGRILLE));
        }
        this.positions = positions;
        
    }

    public void goUp(){
        String color = getColorToString();
        System.out.println("Le serpent "+ color + " va en haut");
        ArrayList<Position> positions = this.getPositions();
        for (Position pos : positions){
            int y = pos.getY();
            pos.setY(Math.floorMod(y-1, HAUTEURGRILLE));
        }
        this.positions = positions;
    }

    public void goDown(){
        String color = getColorToString();
        System.out.println("Le serpent "+ color + " va en bas");
        ArrayList<Position> positions = this.getPositions();
        for (Position pos : positions){
            int y = pos.getY();
            pos.setY(Math.floorMod(y+1, HAUTEURGRILLE));
        }
        this.positions = positions;
    }
    
    public boolean isInvincible(){
        return this.isInvincible;
    }
    public boolean isSick(){
        return this.isSick;
    }
    public String toString(){

        return getColorToString() + " " + strategySnake.toString();
    }
    
}
