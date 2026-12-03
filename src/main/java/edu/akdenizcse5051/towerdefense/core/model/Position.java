package edu.akdenizcse5051.towerdefense.core.model;

/** Immutable 2D point in grid coordinates. */
public record Position(double x, double y) {

    public double distanceTo(Position other) {
        return Math.hypot(x - other.x, y - other.y);
    }
}
