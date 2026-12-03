package edu.akdenizcse5051.towerdefense.core.tower.strategy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.akdenizcse5051.towerdefense.core.enemy.Enemy;
import edu.akdenizcse5051.towerdefense.core.enemy.TestEnemies;
import edu.akdenizcse5051.towerdefense.core.model.Path;
import edu.akdenizcse5051.towerdefense.core.model.Position;
import java.util.List;
import org.junit.jupiter.api.Test;

class TargetingStrategyTest {

    private final Path path = new Path(List.of(new Position(0, 0), new Position(10, 0)));
    private final Position origin = new Position(5, 0);

    private Enemy enemyAt(String id, double x, double hp) {
        Enemy enemy = TestEnemies.of(id, hp, 1, 1);
        enemy.advance(x);
        return enemy;
    }

    @Test
    void nearestPicksClosestToTower() {
        Enemy far = enemyAt("far", 2, 10);
        Enemy near = enemyAt("near", 6, 10);

        var target = StrategyType.NEAREST.strategy().select(origin, List.of(far, near), path);

        assertEquals("near", target.orElseThrow().id());
    }

    @Test
    void lowestHpPicksWeakestEnemy() {
        Enemy healthy = enemyAt("healthy", 4, 10);
        Enemy weak = enemyAt("weak", 5, 10);
        weak.takeDamage(7);

        var target = StrategyType.LOWEST_HP.strategy().select(origin, List.of(healthy, weak), path);

        assertEquals("weak", target.orElseThrow().id());
    }

    @Test
    void fastestPicksHighestSpeed() {
        Enemy slow = TestEnemies.of("slow", 10, 1, 1);
        Enemy quick = TestEnemies.of("quick", 10, 3, 1);

        var target = StrategyType.FASTEST.strategy().select(origin, List.of(slow, quick), path);

        assertEquals("quick", target.orElseThrow().id());
    }

    @Test
    void everyStrategyReturnsEmptyWhenNoCandidates() {
        for (StrategyType type : StrategyType.values()) {
            assertTrue(type.strategy().select(origin, List.of(), path).isEmpty());
        }
    }

    @Test
    void strategyReportsItsOwnType() {
        for (StrategyType type : StrategyType.values()) {
            assertEquals(type, type.strategy().type());
        }
    }
}
