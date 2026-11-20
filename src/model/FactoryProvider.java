package model;

public abstract class FactoryProvider {
    public static SnakeFactory getFactory(String typeSnake){
        SnakeFactory snakeFactory = null;
        switch (typeSnake) {
            case "random":
                snakeFactory = new RandomSnakeFactory();
                break;

            default:
                break;
        }
        return snakeFactory;
    }
}
