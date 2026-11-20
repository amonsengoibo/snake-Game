package model;

//import java.util.Random;
import utils.AgentAction;
//import utils.ItemType;
import utils.Position;

public abstract class Snake {

    protected  Position pos;
    protected int taille;
    private boolean isInvincible;
    private boolean isSick;

    Snake(Position pos){
        this.pos  = pos;
        this.taille = 1;
        this.isInvincible = false;
        this.isSick =false;
    }
    public void move(AgentAction action){
        switch(action){
            case MOVE_DOWN:
                pos.setX(pos.getX());
                pos.setY(pos.getY()+1);
                break;
            case MOVE_UP:
                pos.setX(pos.getX());
                pos.setY(pos.getY()-1);
                break;
            case MOVE_LEFT:
                pos.setX(pos.getX()+1);
                pos.setY(pos.getY());
                break;
            case MOVE_RIGHT:
                pos.setX(pos.getX()-1);
                pos.setY(pos.getY());
                break;
        }
    }
    /* 
    public void eat(ItemType item){
        switch(item){
            case APPLE:
                if(!isSick){
                    this.taille += 1;
                    // Random rand = new Random(); int n = rand.nextInt(2);

                } 
                break;
            case BOX:
                // Random rand = new Random(); int n = rand.nextInt(2); if(n == 0) eat(ItemType::SICK_BALL); else eat(ItemType::INVINCIBILITY_BALL);
                
                break;
            case SICK_BALL:
                break;
            case INVINCIBILITY_BALL:
                break;
        }
        
    }
    */
    public boolean isInvincible(){
        return isInvincible;
    }
    public boolean isSick(){
        return isSick;
    }
}
