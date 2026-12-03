package edu.akdenizcse5051.towerdefense.core.wave;

import edu.akdenizcse5051.towerdefense.core.enemy.Enemy;
import edu.akdenizcse5051.towerdefense.core.enemy.EnemyKind;
import edu.akdenizcse5051.towerdefense.core.enemy.flyweight.EnemyTypeRegistry;
import edu.akdenizcse5051.towerdefense.core.enemy.prototype.EnemyPrototypeRegistry;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/** Spawns each wave over time by cloning enemy prototypes. */
public class WaveManager {

    private final EnemyPrototypeRegistry prototypes;
    private final List<WaveDefinition> waves;
    private final Deque<EnemyKind> pending = new ArrayDeque<>();
    private int wavesStarted;
    private int enemySequence;
    private double hpMultiplier;
    private double spawnInterval;
    private double timer;

    public WaveManager(EnemyPrototypeRegistry prototypes, List<WaveDefinition> waves) {
        this.prototypes = prototypes;
        this.waves = List.copyOf(waves);
    }

    /** Five-wave campaign with growing size and toughness. */
    public static WaveManager createDefault() {
        EnemyPrototypeRegistry registry = new EnemyPrototypeRegistry(new EnemyTypeRegistry());
        return new WaveManager(registry, List.of(
                wave(1.0, 1.0, new SpawnGroup(EnemyKind.GOBLIN, 5)),
                wave(1.2, 0.9, new SpawnGroup(EnemyKind.GOBLIN, 8)),
                wave(1.4, 0.9, new SpawnGroup(EnemyKind.GOBLIN, 5),
                        new SpawnGroup(EnemyKind.ARMORED, 3)),
                wave(1.6, 0.8, new SpawnGroup(EnemyKind.GOBLIN, 8),
                        new SpawnGroup(EnemyKind.ARMORED, 5)),
                wave(2.0, 0.8, new SpawnGroup(EnemyKind.GOBLIN, 10),
                        new SpawnGroup(EnemyKind.ARMORED, 5),
                        new SpawnGroup(EnemyKind.BOSS, 1))));
    }

    private static WaveDefinition wave(double hpMultiplier, double interval,
                                       SpawnGroup... groups) {
        return new WaveDefinition(List.of(groups), hpMultiplier, interval);
    }

    public void startNextWave() {
        if (isSpawning()) {
            throw new IllegalStateException("Current wave is still spawning");
        }
        if (!hasMoreWaves()) {
            throw new IllegalStateException("No waves left");
        }
        WaveDefinition wave = waves.get(wavesStarted++);
        for (SpawnGroup group : wave.groups()) {
            for (int i = 0; i < group.count(); i++) {
                pending.add(group.kind());
            }
        }
        hpMultiplier = wave.hpMultiplier();
        spawnInterval = wave.spawnInterval();
        timer = 0;
    }

    /** Returns the enemies that appear during this time step. */
    public List<Enemy> update(double deltaTime) {
        List<Enemy> spawned = new ArrayList<>();
        if (pending.isEmpty()) {
            return spawned;
        }
        timer -= deltaTime;
        while (!pending.isEmpty() && timer <= 0) {
            String id = "enemy-" + (++enemySequence);
            spawned.add(prototypes.create(pending.poll(), id, hpMultiplier));
            timer += spawnInterval;
        }
        return spawned;
    }

    public boolean isSpawning() {
        return !pending.isEmpty();
    }

    public boolean hasMoreWaves() {
        return wavesStarted < waves.size();
    }

    public int currentWave() {
        return wavesStarted;
    }

    public int totalWaves() {
        return waves.size();
    }
}
