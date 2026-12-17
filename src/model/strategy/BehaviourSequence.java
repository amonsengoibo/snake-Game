package model.strategy;

import model.SequenceSnake;
import utils.AgentAction;

/**
 * Stratégie déterministe de démonstration.
 *
 * La séquence décrit un rectangle sur la carte aloneNoWall.lay :
 * dix cases à droite, quatre en bas, dix à gauche, quatre en haut.
 * Elle atteint ainsi la pomme de cette carte puis recommence le parcours.
 */
public class BehaviourSequence implements BehaviourSnake {

    private static final AgentAction[] SEQUENCE = creerSequenceDemo();

    private final SequenceSnake snake;
    private int index;

    public BehaviourSequence(SequenceSnake snake) {
        this.snake = snake;
        this.index = 0;
    }

    private static AgentAction[] creerSequenceDemo() {
        AgentAction[] actions = new AgentAction[28];
        int index = 0;

        // Côté supérieur du rectangle.
        for (int i = 0; i < 10; i++) {
            actions[index++] = AgentAction.MOVE_RIGHT;
        }

        // Côté droit, qui mène à la pomme de aloneNoWall.lay.
        for (int i = 0; i < 4; i++) {
            actions[index++] = AgentAction.MOVE_DOWN;
        }

        // Côté inférieur.
        for (int i = 0; i < 10; i++) {
            actions[index++] = AgentAction.MOVE_LEFT;
        }

        // Côté gauche, qui ramène au point de départ.
        for (int i = 0; i < 4; i++) {
            actions[index++] = AgentAction.MOVE_UP;
        }

        return actions;
    }

    @Override
    public void executeMove() {
        // Cherche la prochaine action autorisée dans la séquence.
        // Le nombre d'essais est borné pour éviter une boucle infinie.
        for (int essais = 0; essais < SEQUENCE.length; essais++) {
            AgentAction action = SEQUENCE[index];
            index = (index + 1) % SEQUENCE.length;

            if (snake.isLegalMove(action)) {
                snake.move(action);
                return;
            }
        }

        // Si aucune action de la séquence n'est légale, le serpent reste immobile.
    }

    @Override
    public String toString() {
        return "Sequence Behaviour";
    }
}
