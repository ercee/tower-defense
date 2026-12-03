package edu.akdenizcse5051.towerdefense.core.engine;

import edu.akdenizcse5051.towerdefense.core.model.Position;

public class PositionOccupiedException extends RuntimeException {

    public PositionOccupiedException(Position position) {
        super("A tower already stands at (" + position.x() + ", " + position.y() + ")");
    }
}
