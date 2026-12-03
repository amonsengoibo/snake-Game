package model;

import java.util.Random;
import utils.AgentAction;



public class BehaviourRandomSnake implements BehaviourSnake {
    private RandomSnake randSnake;
    
    public BehaviourRandomSnake(RandomSnake snake){
        this.randSnake = snake;
    }
    
    public void setSnake(RandomSnake snake){
        this.randSnake = snake;
    }
    

    public void executeMove(){
        Random rand = new Random();
        AgentAction action = null;

        int entier = rand.nextInt(4);
        action = IntToAgentAction(entier);
        while(!randSnake.isLegalMove(action)){
            
            entier = rand.nextInt(4);
            action = IntToAgentAction(entier);
        }
        randSnake.move(action);
        
        
    }
    public AgentAction IntToAgentAction(int entier){
        AgentAction action = null;
        switch(entier){
            case 0:
                action = AgentAction.MOVE_UP;
                break;

            case 1:
                action = AgentAction.MOVE_DOWN;
                break;

            case 2:
                action = AgentAction.MOVE_RIGHT;
                break;

            case 3:
                action = AgentAction.MOVE_LEFT;
                break;
        }
        return action;
    }
    public String toString(){
        return "Random Behaviour";
    }
    
}
