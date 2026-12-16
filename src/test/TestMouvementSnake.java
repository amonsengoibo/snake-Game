package test;

import javax.swing.SwingUtilities;

import controller.ControllerSnakeGame;

/** Lance le jeu avec le serpent Sequence dans les vues Swing existantes. */
public class TestMouvementSnake {

    public static void main(String[] args) {
        // Les chemins du projet (layout, images et icônes) sont relatifs à src.
        // Lancer cette classe depuis le dossier src.
        SwingUtilities.invokeLater(() ->
            new ControllerSnakeGame("../layouts/aloneNoWall.lay", "sequence")
        );
    }
}
