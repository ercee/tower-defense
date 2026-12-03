package edu.akdenizcse5051.towerdefense.core.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.akdenizcse5051.towerdefense.core.model.GameSnapshot;
import edu.akdenizcse5051.towerdefense.core.model.Path;
import edu.akdenizcse5051.towerdefense.core.model.Position;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GameEngineWaveTest {

    private GameEngine engine;

    @BeforeEach
    void setUp() {
        Path path = new Path(List.of(new Position(0, 0), new Position(100, 0)));
        engine = new GameEngine(path, new Economy(100, 10));
    }

    @Test
    void nothingSpawnsBeforeAWaveIsStarted() {
        engine.tick(1);

        GameSnapshot snap = engine.snapshot();
        assertTrue(snap.enemies().isEmpty());
        assertEquals(0, snap.waveNumber());
    }

    @Test
    void startedWaveSpawnsEnemiesIntoTheSnapshot() {
        engine.startNextWave();
        engine.tick(0.5);

        GameSnapshot snap = engine.snapshot();
        assertEquals(1, snap.waveNumber());
        assertEquals(1, snap.enemies().size());
        assertEquals("GOBLIN", snap.enemies().get(0).type());
        assertEquals("#4CAF50", snap.enemies().get(0).color());
    }
}
