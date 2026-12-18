package test;

import javax.swing.SwingUtilities;
import controller.ControllerSnakeGame;

/**
 * Lance le serpent contrôlé au clavier sur aloneNoWall.lay.
 *
 * Parcours de vérification manuelle :
 * 1. Choisir un autre layout dans la liste et vérifier que le plateau change.
 * 2. Appuyer sur une flèche ou WASD, puis sur Step ; répéter et observer le déplacement.
 * 3. Cliquer Step sans action et vérifier que le compteur ne change pas.
 * 4. Appuyer sur Play sans action et vérifier que le compteur attend ; envoyer une direction
 *    et observer qu'un seul tour se déroule. Vérifier que Pause réveille l'attente.
 * 5. Mettre en pause, puis redémarrer ; vérifier que le layout sélectionné est conservé
 *    et que le serpent revient à sa position de départ.
 * 6. Refaire Step et Play après le redémarrage.
 */
public class TestKeyboardSnake {
    public static void main(String[] args) {
        // À lancer depuis src. Les touches fonctionnent quand l'une ou l'autre fenêtre est active.
        System.out.println("Vérification manuelle du contrôle clavier :");
        System.out.println("1) Changer de layout et vérifier le nouveau plateau.");
        System.out.println("2) Envoyer une direction puis cliquer Step.");
        System.out.println("3) Step sans direction : le compteur ne doit pas changer.");
        System.out.println("4) Play sans direction : attente ; une direction déclenche un tour.");
        System.out.println("5) Pause pendant l'attente, puis Restart : layout conservé.");
        System.out.println("6) Refaire Step et Play après le redémarrage.");
        SwingUtilities.invokeLater(() ->
            new ControllerSnakeGame("../layouts/aloneNoWall.lay", "keyboard")
        );
    }
}
