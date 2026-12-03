package edu.akdenizcse5051.towerdefense.core.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class PositionTest {

    @Test
    void distanceUsesEuclideanMetric() {
        Position a = new Position(0, 0);
        Position b = new Position(3, 4);

        assertEquals(5.0, a.distanceTo(b), 1e-9);
    }
}
