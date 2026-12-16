package model;

import utils.FeaturesSnake;
import utils.Position;

/** Serpent dont la stratégie suit une suite déterministe d'actions. */
public class SequenceSnake extends Snake {

    public SequenceSnake(FeaturesSnake featuresSnake) {
        super(featuresSnake);
    }

    public SequenceSnake(Position position) {
        super(position);
    }
}
