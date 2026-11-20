package model;

import utils.Position;

public class RandomSnakeFactory implements SnakeFactory {
    Position pos;
    public Snake createSnake(Position pos_init){
        System.out.println("Création de Snake Random");
        return new RandomSnake(pos_init);
    }
}
