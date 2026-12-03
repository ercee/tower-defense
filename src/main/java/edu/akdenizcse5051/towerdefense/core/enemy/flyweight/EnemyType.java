package edu.akdenizcse5051.towerdefense.core.enemy.flyweight;

import edu.akdenizcse5051.towerdefense.core.enemy.EnemyKind;

/** Flyweight: immutable intrinsic data shared by all enemies of a kind. */
public record EnemyType(EnemyKind kind, double baseHp, double speed, int reward,
                        String color) {

    public EnemyType {
        if (baseHp <= 0 || speed < 0 || reward < 0) {
            throw new IllegalArgumentException("Invalid enemy type stats");
        }
    }
}
