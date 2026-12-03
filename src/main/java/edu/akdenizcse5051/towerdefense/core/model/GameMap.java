package edu.akdenizcse5051.towerdefense.core.model;

/** The playfield: grid size and the enemy path across it. */
public record GameMap(int gridWidth, int gridHeight, Path path) {

    private static final double PATH_CLEARANCE = 0.5;

    /** A cell is buildable when it is on the grid and off the enemy path. */
    public boolean isBuildable(int x, int y) {
        boolean onGrid = x >= 0 && x < gridWidth && y >= 0 && y < gridHeight;
        return onGrid && !path.isNear(new Position(x, y), PATH_CLEARANCE);
    }
}
