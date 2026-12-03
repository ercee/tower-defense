package edu.akdenizcse5051.towerdefense.core.enemy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.akdenizcse5051.towerdefense.core.model.Path;
import edu.akdenizcse5051.towerdefense.core.model.Position;
import java.util.List;
import org.junit.jupiter.api.Test;

class EnemyTest {

    private final Path path = new Path(List.of(new Position(0, 0), new Position(10, 0)));

    @Test
    void advanceMovesAlongPathBySpeedTimesDelta() {
        Enemy enemy = TestEnemies.of("e1", 10, 2, 5);

        enemy.advance(1.5);

        assertEquals(3.0, enemy.position(path).x(), 1e-9);
    }

    @Test
    void lethalDamageKillsAndHpNeverGoesNegative() {
        Enemy enemy = TestEnemies.of("e1", 10, 1, 5);

        enemy.takeDamage(25);

        assertTrue(enemy.isDead());
        assertEquals(0.0, enemy.hp(), 1e-9);
    }

    @Test
    void reachesEndOnlyAfterFullLength() {
        Enemy enemy = TestEnemies.of("e1", 10, 1, 5);

        enemy.advance(9);
        assertFalse(enemy.hasReachedEnd(path));

        enemy.advance(1);
        assertTrue(enemy.hasReachedEnd(path));
    }
}
