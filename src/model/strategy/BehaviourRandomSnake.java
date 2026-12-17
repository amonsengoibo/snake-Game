package model.strategy;

import model.RandomSnake;
import java.util.ArrayList;
import java.util.concurrent.ThreadLocalRandom;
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
        AgentAction[] toutesLesActions = {
            AgentAction.MOVE_UP,
            AgentAction.MOVE_DOWN,
            AgentAction.MOVE_RIGHT,
            AgentAction.MOVE_LEFT
        };

        // Ne tire au sort que parmi les directions autorisées.
        ArrayList<AgentAction> actionsLegales = new ArrayList<>();
        for (AgentAction action : toutesLesActions) {
            if (randSnake.isLegalMove(action)) {
                actionsLegales.add(action);
            }
        }

        // Cas défensif : aucun mouvement n'est effectué si aucune action n'est disponible.
        if (actionsLegales.isEmpty()) {
            return;
        }

        // Choisit une action autorisée puis délègue le mouvement à Snake.
        int index = ThreadLocalRandom.current().nextInt(actionsLegales.size());
        randSnake.move(actionsLegales.get(index));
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
