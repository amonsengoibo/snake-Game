package model;

import utils.FeaturesSnake;
import utils.Position;

/** Serpent contrôlé par une action clavier fournie à chaque tour. */
public class KeyboardSnake extends Snake {
    public KeyboardSnake(FeaturesSnake featuresSnake) {
        super(featuresSnake);
    }

    public KeyboardSnake(Position position) {
        super(position);
    }
}
