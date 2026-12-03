package edu.akdenizcse5051.towerdefense.core.model;

import java.util.List;

/** Immutable view of the game state after a tick. */
public record GameSnapshot(List<TowerView> towers,
                           List<EnemyView> enemies,
                           int gold,
                           int baseHealth,
                           int waveNumber,
                           String gameState) {

    public GameSnapshot {
        towers = List.copyOf(towers);
        enemies = List.copyOf(enemies);
    }
}
