package edu.akdenizcse5051.towerdefense.core.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.akdenizcse5051.towerdefense.core.enemy.Enemy;
import edu.akdenizcse5051.towerdefense.core.enemy.TestEnemies;
import edu.akdenizcse5051.towerdefense.core.model.GameSnapshot;
import edu.akdenizcse5051.towerdefense.core.model.Path;
import edu.akdenizcse5051.towerdefense.core.model.Position;
import edu.akdenizcse5051.towerdefense.core.tower.BasicTower;
import edu.akdenizcse5051.towerdefense.core.tower.TowerNotFoundException;
import edu.akdenizcse5051.towerdefense.core.tower.TowerType;
import edu.akdenizcse5051.towerdefense.core.tower.strategy.StrategyType;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GameEngineTest {

    private Economy economy;
    private GameEngine engine;

    @BeforeEach
    void setUp() {
        Path path = new Path(List.of(new Position(0, 0), new Position(10, 0)));
        economy = new Economy(100, 10);
        engine = new GameEngine(path, economy);
    }

    @Test
    void leakingEnemyDamagesBaseAndIsRemoved() {
        engine.spawn(TestEnemies.of("e1", 10, 1, 5));

        engine.tick(10);

        GameSnapshot snap = engine.snapshot();
        assertTrue(snap.enemies().isEmpty());
        assertEquals(9, snap.baseHealth());
    }

    @Test
    void towerKillsEnemyInRangeAndPlayerEarnsReward() {
        engine.addTower(new BasicTower("t1", TowerType.ARCHER, new Position(1, 1), 3, 10, 1));
        engine.spawn(TestEnemies.of("e1", 10, 1, 5));

        engine.tick(1);

        GameSnapshot snap = engine.snapshot();
        assertTrue(snap.enemies().isEmpty());
        assertEquals(105, snap.gold());
    }

    @Test
    void towerIgnoresEnemyOutOfRange() {
        engine.addTower(new BasicTower("t1", TowerType.ARCHER, new Position(9, 9), 2, 10, 1));
        engine.spawn(TestEnemies.of("e1", 10, 1, 5));

        engine.tick(1);

        assertEquals(10.0, engine.snapshot().enemies().get(0).hp(), 1e-9);
    }

    @Test
    void reloadTimeLimitsFireRate() {
        engine.addTower(new BasicTower("t1", TowerType.ARCHER, new Position(0, 1), 5, 10, 1));
        engine.spawn(TestEnemies.of("e1", 100, 0, 5));

        engine.tick(0.5);
        engine.tick(0.5);
        assertEquals(90.0, engine.snapshot().enemies().get(0).hp(), 1e-9);

        engine.tick(0.5);
        assertEquals(80.0, engine.snapshot().enemies().get(0).hp(), 1e-9);
    }

    @Test
    void changingStrategyChangesWhichEnemyIsShot() {
        engine.addTower(new BasicTower("t1", TowerType.ARCHER, new Position(0, 1), 5, 10, 1));
        engine.spawn(TestEnemies.of("full", 100, 0, 5));
        engine.spawn(TestEnemies.of("weak", 50, 0, 5));

        engine.changeStrategy("t1", StrategyType.LOWEST_HP);
        engine.tick(1);

        var enemies = engine.snapshot().enemies();
        assertEquals(100.0, enemies.get(0).hp(), 1e-9);
        assertEquals(40.0, enemies.get(1).hp(), 1e-9);
    }

    @Test
    void snapshotExposesCurrentStrategyName() {
        engine.addTower(new BasicTower("t1", TowerType.ARCHER, new Position(0, 1), 5, 10, 1));
        assertEquals("NEAREST", engine.snapshot().towers().get(0).strategy());

        engine.changeStrategy("t1", StrategyType.FASTEST);

        assertEquals("FASTEST", engine.snapshot().towers().get(0).strategy());
    }

    @Test
    void changingStrategyOfUnknownTowerThrows() {
        assertThrows(TowerNotFoundException.class,
                () -> engine.changeStrategy("missing", StrategyType.NEAREST));
    }

    @Test
    void tickRejectsNonPositiveDelta() {
        assertThrows(IllegalArgumentException.class, () -> engine.tick(0));
    }
}
