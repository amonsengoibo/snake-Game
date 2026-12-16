package model;

import utils.Position;

import java.util.ArrayList;
import java.util.PriorityQueue;
import utils.AgentAction;



public class BehaviourDijkstra implements BehaviourSnake {
    private int iteration  ;
    private DijkstraSnake dijkstra;
    private PriorityQueue<Position> filePrioriete ;
    private int[] distances;
    private Position target;

    ArrayList<AgentAction> actionsLegales = new ArrayList<>();
    private static AgentAction[] toutesLesActions = {
        AgentAction.MOVE_UP,
        AgentAction.MOVE_DOWN,
        AgentAction.MOVE_RIGHT,
        AgentAction.MOVE_LEFT
    };
    
    
    public BehaviourDijkstra(DijkstraSnake snake){
        
        
        this.dijkstra = snake;
        this.filePrioriete= new PriorityQueue<Position>();
        filePrioriete.add(snake.getPositions().get(0));
        this.distances = new int[Snake.getLargeurGrille()*Snake.getHauteurGrille()];
        for(int i  = 0;i < this.distances.length; i++){
            this.distances[i]= 0;
        }
        for (AgentAction action : toutesLesActions) {
            if (dijkstra.isLegalMove(action)) {
                actionsLegales.add(action);
            }
        }
        //for(int i = 0)

    }
    public void init(){
        this.iteration = 0;
        filePrioriete.add(dijkstra.getPositions().get(0));
        this.distances = new int[Snake.getLargeurGrille()*Snake.getHauteurGrille()];
        for(int i  = 0;i < this.distances.length; i++){
            this.distances[i]= 0;
        }
        for (AgentAction action : toutesLesActions) {
            if (dijkstra.isLegalMove(action)) {
                actionsLegales.add(action);
            }
        }
    }
    public void setTarget(Position cible){
        this.target = cible;
    }
    public void setSnake(DijkstraSnake snake){
        this.dijkstra = snake;
    }
    

    public void executeMove(){
        if(dijkstra.getPositions().get(0).equals(target)){

        }
        
        
        

        // Ne tire au sort que parmi les directions autorisées.
        
        for (AgentAction action : toutesLesActions) {
            if (dijkstra.isLegalMove(action)) {
                actionsLegales.add(action);
            }
        }

        if (actionsLegales.isEmpty()) {
            return;
        }


        
        iteration++;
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
    public int AgentActionToInt(AgentAction action){
        int entier = -1;
        switch(action){
            case MOVE_UP:
                entier = 0;
                break;

            case MOVE_DOWN:
                entier = 1;
                break;

            case MOVE_RIGHT:
                entier = 2;
                break;

            case MOVE_LEFT:
                entier = 3;
                break;
        }
        return entier;
    }
    public String toString(){
        return "Dijsktra Behaviour";
    }
    
}
