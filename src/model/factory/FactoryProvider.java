package model.factory;

public abstract class FactoryProvider {
    public static SnakeFactory getFactory(String typeSnake){
        SnakeFactory snakeFactory = null;
        switch (typeSnake) {
            case "random":
                snakeFactory = new RandomSnakeFactory();
                break;

            case "dijkstra":
                snakeFactory= new DijkstraSnakeFactory();
                break;
            case "sequence":
                snakeFactory = new SequenceSnakeFactory();
                break;
            case "keyboard":
            case "human":
                snakeFactory = new KeyboardSnakeFactory();
                break;
            default:
                throw new UnsupportedOperationException("The method is getFactory in class FactoryProvider : type de snake non autorisés");
        }
        return snakeFactory;
    }
}
