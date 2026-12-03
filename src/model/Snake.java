package model;

import utils.AgentAction;
import utils.ColorSnake;
import utils.FeaturesSnake;
import java.util.ArrayList;
import utils.Position;
import java.util.List;
//import utils.ItemType;


public abstract class Snake {

    protected  FeaturesSnake featuresSnake;

    private BehaviourSnake strategySnake;

    private int taille;

    private int largeurGrille;
    private int hauteurGrille;
    // ## Trouver un moyen de Snake de connaitre largeur et la hauteur sans être des attributs de Snake
    Snake(FeaturesSnake featuresSnake, int l, int h){
        
        this.largeurGrille = l; 

        this.hauteurGrille = h;
        
        this.featuresSnake  = featuresSnake;

        this.taille = featuresSnake.getPositions().size();
        
        
    }
    public AgentAction getLastAction(){
        return featuresSnake.getLastAction();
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
    public ColorSnake getColor(){ return this.featuresSnake.getColorSnake(); }
    public String getColorToString(){ 
        ColorSnake color = this.featuresSnake.getColorSnake(); 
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
    public void eat(){
        
    }
    public void moveAgent(){
        
        strategySnake.executeMove();

    }
    public void move(AgentAction action){     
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
        ArrayList<Position> positions = featuresSnake.getPositions();
        for (Position pos : positions){
            int x = pos.getX(); 
            pos.setX(Math.floorMod(x-1, largeurGrille));
        }
        featuresSnake.setPositions(positions);

        
        
    }

    public void goRight(){
        String color = getColorToString();
        System.out.println("Le serpent "+ color + " Tourne à droite");
        ArrayList<Position> positions = featuresSnake.getPositions();
        for (Position pos : positions){
            int x = pos.getX();
            pos.setX(Math.floorMod(x+1, largeurGrille));
        }
        featuresSnake.setPositions(positions);
        
    }

    public void goUp(){
        String color = getColorToString();
        System.out.println("Le serpent "+ color + " va en haut");
        ArrayList<Position> positions = featuresSnake.getPositions();
        for (Position pos : positions){
            int y = pos.getY();
            pos.setY(Math.floorMod(y-1, hauteurGrille));
        }
        featuresSnake.setPositions(positions);
    }

    public void goDown(){
        String color = getColorToString();
        System.out.println("Le serpent "+ color + " va en bas");
        ArrayList<Position> positions = featuresSnake.getPositions();
        for (Position pos : positions){
            int y = pos.getY();
            pos.setY(Math.floorMod(y+1, hauteurGrille));
        }
        featuresSnake.setPositions(positions);
    }
    
    public boolean isInvincible(){
        return featuresSnake.isInvincible();
    }
    public boolean isSick(){
        return featuresSnake.isSick();
    }
    public String toString(){

        return getColorToString() + " " + strategySnake.toString();
    }
    
}
