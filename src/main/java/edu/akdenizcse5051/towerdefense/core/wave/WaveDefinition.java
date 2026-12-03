package edu.akdenizcse5051.towerdefense.core.wave;

import java.util.List;

/** One wave: which enemies, how tough, and how fast they appear. */
public record WaveDefinition(List<SpawnGroup> groups, double hpMultiplier,
                             double spawnInterval) {

    public WaveDefinition {
        groups = List.copyOf(groups);
        if (hpMultiplier <= 0 || spawnInterval <= 0) {
            throw new IllegalArgumentException("Invalid wave parameters");
        }
    }
}
