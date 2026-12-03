package edu.akdenizcse5051.towerdefense.core.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.Test;

class PathTest {

    private final Path path = new Path(List.of(
            new Position(0, 0), new Position(10, 0), new Position(10, 5)));

    @Test
    void lengthSumsAllSegments() {
        assertEquals(15.0, path.length(), 1e-9);
    }

    @Test
    void positionAtInterpolatesWithinSegment() {
        Position p = path.positionAt(12);

        assertEquals(10.0, p.x(), 1e-9);
        assertEquals(2.0, p.y(), 1e-9);
    }

    @Test
    void positionAtClampsToEnds() {
        assertEquals(new Position(0, 0), path.positionAt(-3));
        assertEquals(new Position(10, 5), path.positionAt(99));
    }

    @Test
    void rejectsPathWithFewerThanTwoWaypoints() {
        List<Position> single = List.of(new Position(0, 0));

        assertThrows(IllegalArgumentException.class, () -> new Path(single));
    }
}
