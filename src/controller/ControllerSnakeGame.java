package controller;

import model.SnakeGame;
import utils.AgentAction;

import view.PanelSnakeGame;
import view.ViewCommand;
import view.ViewSnakeGame;

public class ControllerSnakeGame extends AbstractController{
    private SnakeGame snakeGame;
    private boolean keyboardControlEnabled;
    
    public ControllerSnakeGame(String layoutFileName){
        this(layoutFileName, "dijkstra");
    }

    public ControllerSnakeGame(String layoutFileName, String snakeType){
        SnakeGame snakeGame = new SnakeGame(100, layoutFileName, snakeType);
        this.snakeGame = snakeGame;
        this.keyboardControlEnabled = "keyboard".equals(snakeType) || "human".equals(snakeType);
        this.game = snakeGame;
        
        PanelSnakeGame panelSG = new PanelSnakeGame(
            snakeGame.getSizeX(), 
            snakeGame.getSizeY(), 
            snakeGame.get_walls(), 
            snakeGame.getStart_snakes(), 
            snakeGame.getStart_items()
        );
        ViewCommand vCommands = new ViewCommand(
            this, game, layoutFileName, this::changeLayout,
            keyboardControlEnabled ? this::submitKeyboardAction : null
        );
        ViewSnakeGame vSnakeGame = new ViewSnakeGame(
            this, 
            game, 
            panelSG, 
            snakeGame.getSizeX(), 
            snakeGame.getSizeY()
        );
        game.init();
        
    }

    /** Arrête la partie en cours puis charge et initialise le layout sélectionné. */
    public void changeLayout(String layoutName) {
        pause();
        snakeGame.changeLayout("../layouts/" + layoutName + ".lay");
    }

    public boolean submitKeyboardAction(AgentAction action) {
        return snakeGame.submitKeyboardAction(action);
    }

    public boolean isKeyboardControlEnabled() {
        return keyboardControlEnabled;
    }
}
