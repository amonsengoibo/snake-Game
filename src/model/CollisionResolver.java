package model;

import java.util.List;

import utils.Position;

/** Détermine quels serpents doivent être éliminés après leurs déplacements. */
public class CollisionResolver {

    /**
     * Retourne un masque aligné sur la liste reçue. Une valeur true signifie
     * que le serpent à cet index doit être retiré du jeu.
     */
    public boolean[] findEliminatedSnakes(List<Snake> snakes, boolean[][] walls) {
        boolean[] eliminated = new boolean[snakes.size()];
        boolean[] eliminatedBeforeSnakeCollisions = new boolean[snakes.size()];

        for (int i = 0; i < snakes.size(); i++) {
            Snake snake = snakes.get(i);
            Position head = snake.getPositions().get(0);

            if (!snake.isInvincible() && walls[head.getX()][head.getY()]) {
                eliminated[i] = true;
            }
            if (headIsInOwnBody(snake)) {
                eliminated[i] = true;
            }
            eliminatedBeforeSnakeCollisions[i] = eliminated[i];
        }

        for (int i = 0; i < snakes.size(); i++) {
            if (eliminatedBeforeSnakeCollisions[i]) {
                continue;
            }
            for (int j = i + 1; j < snakes.size(); j++) {
                if (eliminatedBeforeSnakeCollisions[j]
                        || !collide(snakes.get(i), snakes.get(j))) {
                    continue;
                }
                resolveSnakeCollision(i, j, snakes, eliminated);
            }
        }

        return eliminated;
    }

    private boolean headIsInOwnBody(Snake snake) {
        Position head = snake.getPositions().get(0);
        for (int i = 1; i < snake.getPositions().size(); i++) {
            if (samePosition(head, snake.getPositions().get(i))) {
                return true;
            }
        }
        return false;
    }

    private boolean collide(Snake first, Snake second) {
        Position firstHead = first.getPositions().get(0);
        Position secondHead = second.getPositions().get(0);
        return headTouchesSnake(firstHead, second) || headTouchesSnake(secondHead, first);
    }

    private boolean headTouchesSnake(Position head, Snake snake) {
        for (Position segment : snake.getPositions()) {
            if (samePosition(head, segment)) {
                return true;
            }
        }
        return false;
    }

    private boolean samePosition(Position first, Position second) {
        return first.getX() == second.getX() && first.getY() == second.getY();
    }

    private void resolveSnakeCollision(
            int firstIndex, int secondIndex, List<Snake> snakes, boolean[] eliminated) {
        Snake first = snakes.get(firstIndex);
        Snake second = snakes.get(secondIndex);

        if (first.isInvincible() && second.isInvincible()) {
            return;
        }
        if (first.isInvincible()) {
            eliminated[secondIndex] = true;
            return;
        }
        if (second.isInvincible()) {
            eliminated[firstIndex] = true;
            return;
        }

        int firstSize = first.getPositions().size();
        int secondSize = second.getPositions().size();
        if (firstSize > secondSize) {
            eliminated[secondIndex] = true;
        } else if (secondSize > firstSize) {
            eliminated[firstIndex] = true;
        } else {
            eliminated[firstIndex] = true;
            eliminated[secondIndex] = true;
        }
    }
}
