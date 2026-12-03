package edu.akdenizcse5051.towerdefense.core.wave;

import edu.akdenizcse5051.towerdefense.core.enemy.EnemyKind;

public record SpawnGroup(EnemyKind kind, int count) {
}
