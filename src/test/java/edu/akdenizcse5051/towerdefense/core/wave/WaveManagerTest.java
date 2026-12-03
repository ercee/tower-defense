package edu.akdenizcse5051.towerdefense.core.wave;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.akdenizcse5051.towerdefense.core.enemy.Enemy;
import edu.akdenizcse5051.towerdefense.core.enemy.EnemyKind;
import edu.akdenizcse5051.towerdefense.core.enemy.flyweight.EnemyTypeRegistry;
import edu.akdenizcse5051.towerdefense.core.enemy.prototype.EnemyPrototypeRegistry;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class WaveManagerTest {

    private final EnemyTypeRegistry types = new EnemyTypeRegistry();

    private WaveManager managerWith(WaveDefinition... waves) {
        return new WaveManager(new EnemyPrototypeRegistry(types), List.of(waves));
    }

    private WaveDefinition goblins(int count, double hpMultiplier, double interval) {
        return new WaveDefinition(List.of(new SpawnGroup(EnemyKind.GOBLIN, count)),
                hpMultiplier, interval);
    }

    @Test
    void firstEnemySpawnsImmediatelyThenFollowsInterval() {
        WaveManager manager = managerWith(goblins(3, 1.0, 1.0));
        manager.startNextWave();

        assertEquals(1, manager.update(0.5).size());
        assertEquals(1, manager.update(0.5).size());
        assertEquals(0, manager.update(0.5).size());
        assertEquals(1, manager.update(0.5).size());
        assertFalse(manager.isSpawning());
    }

    @Test
    void spawnedEnemiesUseWaveHpMultiplierAndShareFlyweight() {
        WaveManager manager = managerWith(goblins(2, 1.5, 0.5));
        manager.startNextWave();

        List<Enemy> spawned = manager.update(1.0);

        assertEquals(2, spawned.size());
        double expected = types.get(EnemyKind.GOBLIN).baseHp() * 1.5;
        assertEquals(expected, spawned.get(0).maxHp(), 1e-9);
        assertSame(spawned.get(0).type(), spawned.get(1).type());
    }

    @Test
    void enemyIdsAreUniqueAcrossWaves() {
        WaveManager manager = managerWith(goblins(2, 1.0, 0.5), goblins(2, 1.0, 0.5));
        List<String> ids = new ArrayList<>();

        manager.startNextWave();
        manager.update(1.0).forEach(e -> ids.add(e.id()));
        manager.startNextWave();
        manager.update(1.0).forEach(e -> ids.add(e.id()));

        assertEquals(4, ids.stream().distinct().count());
    }

    @Test
    void cannotStartWaveWhileSpawning() {
        WaveManager manager = managerWith(goblins(3, 1.0, 1.0), goblins(1, 1.0, 1.0));
        manager.startNextWave();

        assertThrows(IllegalStateException.class, manager::startNextWave);
    }

    @Test
    void cannotStartMoreWavesThanDefined() {
        WaveManager manager = managerWith(goblins(1, 1.0, 1.0));
        manager.startNextWave();
        manager.update(1.0);

        assertFalse(manager.hasMoreWaves());
        assertThrows(IllegalStateException.class, manager::startNextWave);
    }

    @Test
    void currentWaveCountsStartedWaves() {
        WaveManager manager = managerWith(goblins(1, 1.0, 1.0), goblins(1, 1.0, 1.0));
        assertEquals(0, manager.currentWave());

        manager.startNextWave();

        assertEquals(1, manager.currentWave());
        assertEquals(2, manager.totalWaves());
    }

    @Test
    void defaultCampaignHasFiveWavesEndingWithABoss() {
        WaveManager manager = WaveManager.createDefault();
        assertEquals(5, manager.totalWaves());

        List<Enemy> lastWave = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            manager.startNextWave();
            lastWave.clear();
            while (manager.isSpawning()) {
                lastWave.addAll(manager.update(1.0));
            }
        }

        assertTrue(lastWave.stream().anyMatch(e -> e.type().kind() == EnemyKind.BOSS));
    }
}
