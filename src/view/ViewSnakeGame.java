package view;

import java.awt.*;


import javax.swing.*;
import controller.ControllerSnakeGame;
import model.observer.Observable;
import model.observer.Observer;
import model.SnakeGame;

public class ViewSnakeGame implements Observer {
    
    private JFrame fenetre;
    private PanelSnakeGame panelSG;
    ControllerSnakeGame controller;

    public ViewSnakeGame(ControllerSnakeGame controller, Observable obs, PanelSnakeGame panelSG, int sizeX, int sizeY){
        this.controller = controller;
        this.panelSG = panelSG;
        obs.addObserver(this);
        this.fenetre = new JFrame();
        fenetre.setTitle("SnakeGame");
        this.fenetre.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        if (controller.isKeyboardControlEnabled()) {
            KeyboardControls.bind(fenetre.getRootPane(), controller::submitKeyboardAction);
        }

        int sizeStep = 45; // Taille d'une case en pixels
        int mapWidth = sizeX * sizeStep;
        int mapHeight = sizeY * sizeStep;

        // On garantit une largeur/hauteur minimale pour éviter que la barre de titre compresse le plateau
        int minWidth = Math.max(mapWidth, 350); 
        int minHeight = Math.max(mapHeight, 350);
        this.panelSG.setPreferredSize(new Dimension(minWidth, minHeight));
        // Ajout de panelSG à la fenetre
        fenetre.add(panelSG);

        this.fenetre.pack(); 
        this.fenetre.setLocationRelativeTo(null);
        
        DispositionFenetre d = new DispositionFenetre(fenetre);
        d.DispositionFenetreEcran(1000, 350, true);

        fenetre.setVisible(true);
    }

    public void update(Observable obs, int currentTurn){
        if(obs instanceof SnakeGame){
            SnakeGame game = (SnakeGame) obs;
            if (!panelSG.usesBoard(game.getSizeX(), game.getSizeY(), game.get_walls())) {
                refreshLayout(game);
            }
            panelSG.updateInfoGame(
                game.getFeatures_snakes(), 
                game.getFeatures_items()
            );
            panelSG.repaint();
        }
        
    }

    private void refreshLayout(SnakeGame game) {
        int sizeX = game.getSizeX();
        int sizeY = game.getSizeY();
        panelSG.updateBoard(sizeX, sizeY, game.get_walls());

        int sizeStep = 45;
        int width = Math.max(sizeX * sizeStep, 350);
        int height = Math.max(sizeY * sizeStep, 350);
        panelSG.setPreferredSize(new Dimension(width, height));
        fenetre.pack();
        fenetre.setLocationRelativeTo(null);
    }
    
}
