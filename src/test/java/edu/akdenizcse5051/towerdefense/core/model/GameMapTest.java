package edu.akdenizcse5051.towerdefense.core.model;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class GameMapTest {

    private final GameMap map = new GameMap(6, 5, new Path(List.of(
            new Position(0, 2), new Position(4, 2), new Position(4, 4))));

    @Test
    void cellsOffThePathAreBuildable() {
        assertTrue(map.isBuildable(0, 0));
        assertTrue(map.isBuildable(1, 3));
        assertTrue(map.isBuildable(5, 4));
    }

    @Test
    void cellsOnThePathAreNotBuildable() {
        assertFalse(map.isBuildable(0, 2));
        assertFalse(map.isBuildable(2, 2));
        assertFalse(map.isBuildable(4, 3));
    }

    @Test
    void cellsOutsideTheGridAreNotBuildable() {
        assertFalse(map.isBuildable(-1, 0));
        assertFalse(map.isBuildable(6, 0));
        assertFalse(map.isBuildable(0, 5));
    }
}
