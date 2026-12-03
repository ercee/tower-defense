package edu.akdenizcse5051.towerdefense.core.model;

public class InvalidPlacementException extends RuntimeException {

    public InvalidPlacementException(int x, int y) {
        super("Cannot build at (" + x + ", " + y + "): off the grid or on the path");
    }
}
