package edu.akdenizcse5051.towerdefense.core.enemy.state;

import static org.junit.jupiter.api.Assertions.assertEquals;

import edu.akdenizcse5051.towerdefense.core.enemy.Enemy;
import edu.akdenizcse5051.towerdefense.core.enemy.TestEnemies;
import edu.akdenizcse5051.towerdefense.core.model.Path;
import edu.akdenizcse5051.towerdefense.core.model.Position;
import java.util.List;
import org.junit.jupiter.api.Test;

class EnemyStateTest {

    private final Path path = new Path(List.of(new Position(0, 0), new Position(10, 0)));

    private Enemy enemy(double hp) {
        return TestEnemies.of("e", hp, 1, 5);
    }

    @Test
    void newEnemyIsNormal() {
        assertEquals(EnemyStateType.NORMAL, enemy(10).stateType());
    }

    @Test
    void frozenEnemyMovesSlower() {
        Enemy enemy = enemy(10);
        enemy.freeze(10);

        enemy.advance(1);

        assertEquals(0.3, enemy.position(path).x(), 1e-9);
        assertEquals(EnemyStateType.FROZEN, enemy.stateType());
    }

    @Test
    void freezeWearsOffAfterItsDuration() {
        Enemy enemy = enemy(10);
        enemy.freeze(1);

        enemy.advance(1);

        assertEquals(EnemyStateType.NORMAL, enemy.stateType());
    }

    @Test
    void refreezingKeepsTheLongerDuration() {
        Enemy enemy = enemy(10);
        enemy.freeze(3);
        enemy.freeze(1);

        enemy.advance(2);

        assertEquals(EnemyStateType.FROZEN, enemy.stateType());
    }

    @Test
    void poisonDamagesOverTimeThenExpires() {
        Enemy enemy = enemy(100);
        enemy.poison(2, 5);

        enemy.advance(1);
        assertEquals(95.0, enemy.hp(), 1e-9);
        assertEquals(EnemyStateType.POISONED, enemy.stateType());

        enemy.advance(1);
        assertEquals(90.0, enemy.hp(), 1e-9);
        assertEquals(EnemyStateType.NORMAL, enemy.stateType());
    }

    @Test
    void poisonCanKillAndLeavesTheEnemyDead() {
        Enemy enemy = enemy(5);
        enemy.poison(5, 10);

        enemy.advance(1);

        assertEquals(EnemyStateType.DEAD, enemy.stateType());
        assertEquals(true, enemy.isDead());
    }

    @Test
    void frozenEnemyIsImmuneToPoison() {
        Enemy enemy = enemy(100);
        enemy.freeze(5);
        enemy.poison(5, 5);

        enemy.advance(1);

        assertEquals(100.0, enemy.hp(), 1e-9);
        assertEquals(EnemyStateType.FROZEN, enemy.stateType());
    }

    @Test
    void freezingAPoisonedEnemyReplacesPoison() {
        Enemy enemy = enemy(100);
        enemy.poison(5, 5);
        enemy.freeze(5);

        assertEquals(EnemyStateType.FROZEN, enemy.stateType());
    }

    @Test
    void lethalDamageMovesEnemyToDeadAndItIgnoresEffects() {
        Enemy enemy = enemy(10);
        enemy.takeDamage(10);

        enemy.freeze(5);
        enemy.poison(5, 5);
        enemy.advance(1);

        assertEquals(EnemyStateType.DEAD, enemy.stateType());
        assertEquals(0.0, enemy.position(path).x(), 1e-9);
    }
}
