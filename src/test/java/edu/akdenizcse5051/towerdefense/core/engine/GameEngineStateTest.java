package edu.akdenizcse5051.towerdefense.core.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import edu.akdenizcse5051.towerdefense.core.enemy.Enemy;
import edu.akdenizcse5051.towerdefense.core.enemy.EnemyKind;
import edu.akdenizcse5051.towerdefense.core.enemy.TestEnemies;
import edu.akdenizcse5051.towerdefense.core.enemy.flyweight.EnemyTypeRegistry;
import edu.akdenizcse5051.towerdefense.core.enemy.prototype.EnemyPrototypeRegistry;
import edu.akdenizcse5051.towerdefense.core.game.state.GameStateType;
import edu.akdenizcse5051.towerdefense.core.game.state.IllegalGameStateException;
import edu.akdenizcse5051.towerdefense.core.model.Path;
import edu.akdenizcse5051.towerdefense.core.model.Position;
import edu.akdenizcse5051.towerdefense.core.tower.TowerType;
import edu.akdenizcse5051.towerdefense.core.tower.strategy.StrategyType;
import edu.akdenizcse5051.towerdefense.core.wave.SpawnGroup;
import edu.akdenizcse5051.towerdefense.core.wave.WaveDefinition;
import edu.akdenizcse5051.towerdefense.core.wave.WaveManager;
import java.util.List;
import org.junit.jupiter.api.Test;

class GameEngineStateTest {

    private static final int MAX_TICKS = 200;

    private GameEngine engineWith(int waves, double pathLength, int baseHealth) {
        Path path = new Path(List.of(new Position(0, 0), new Position(pathLength, 0)));
        WaveDefinition wave = new WaveDefinition(
                List.of(new SpawnGroup(EnemyKind.GOBLIN, 1)), 1.0, 1.0);
        WaveManager manager = new WaveManager(
                new EnemyPrototypeRegistry(new EnemyTypeRegistry()),
                java.util.Collections.nCopies(waves, wave));
        return new GameEngine(path, new Economy(100, baseHealth), manager);
    }

    private void tickUntilNotWaveActive(GameEngine engine) {
        for (int i = 0; i < MAX_TICKS && engine.gameState() == GameStateType.WAVE_ACTIVE; i++) {
            engine.tick(0.5);
        }
    }

    @Test
    void gameStartsInPreparation() {
        assertEquals(GameStateType.PREPARATION, engineWith(1, 100, 10).gameState());
    }

    @Test
    void startingAWaveActivatesIt() {
        GameEngine engine = engineWith(2, 100, 10);

        engine.startNextWave();

        assertEquals(GameStateType.WAVE_ACTIVE, engine.gameState());
        assertEquals("WAVE_ACTIVE", engine.snapshot().gameState());
    }

    @Test
    void cannotStartAWaveWhileOneIsActive() {
        GameEngine engine = engineWith(2, 100, 10);
        engine.startNextWave();

        assertThrows(IllegalGameStateException.class, engine::startNextWave);
    }

    @Test
    void clearingAWaveWithMoreToComeReturnsToPreparation() {
        GameEngine engine = engineWith(2, 100, 10);
        engine.buildTower(TowerType.ARCHER, new Position(0, 1));
        engine.startNextWave();

        tickUntilNotWaveActive(engine);

        assertEquals(GameStateType.PREPARATION, engine.gameState());
    }

    @Test
    void clearingTheLastWaveIsVictory() {
        GameEngine engine = engineWith(1, 100, 10);
        engine.buildTower(TowerType.ARCHER, new Position(0, 1));
        engine.startNextWave();

        tickUntilNotWaveActive(engine);

        assertEquals(GameStateType.VICTORY, engine.gameState());
    }

    @Test
    void destroyedBaseIsGameOver() {
        GameEngine engine = engineWith(1, 2, 1);
        engine.startNextWave();

        tickUntilNotWaveActive(engine);

        assertEquals(GameStateType.GAME_OVER, engine.gameState());
        assertEquals(0, engine.snapshot().baseHealth());
    }

    @Test
    void finishedGameRejectsActionsAndFreezesSimulation() {
        GameEngine engine = engineWith(1, 2, 1);
        engine.startNextWave();
        tickUntilNotWaveActive(engine);
        var before = engine.snapshot();

        engine.tick(1);

        assertEquals(before, engine.snapshot());
        assertThrows(IllegalGameStateException.class, engine::startNextWave);
        assertThrows(IllegalGameStateException.class,
                () -> engine.buildTower(TowerType.ARCHER, new Position(5, 5)));
        assertThrows(IllegalGameStateException.class,
                () -> engine.changeStrategy("tower-1", StrategyType.FASTEST));
    }

    @Test
    void iceTowerFreezesTheEnemyItHits() {
        GameEngine engine = engineWith(1, 100, 10);
        engine.buildTower(TowerType.ICE, new Position(0, 1));
        engine.spawn(TestEnemies.of("e", 100, 1, 5));

        engine.tick(0.5);

        assertEquals("FROZEN", engine.snapshot().enemies().get(0).state());
    }

    @Test
    void poisonKillsAreRewardedAndRemoved() {
        GameEngine engine = engineWith(1, 100, 10);
        Enemy enemy = TestEnemies.of("e", 5, 1, 7);
        enemy.poison(5, 10);
        engine.spawn(enemy);

        engine.tick(1);

        assertEquals(0, engine.snapshot().enemies().size());
        assertEquals(107, engine.snapshot().gold());
    }
}
