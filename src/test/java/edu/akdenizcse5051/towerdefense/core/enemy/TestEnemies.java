package edu.akdenizcse5051.towerdefense.core.enemy;

import edu.akdenizcse5051.towerdefense.core.enemy.flyweight.EnemyType;

/** Test helper: enemies with custom stats and their own throwaway type. */
public final class TestEnemies {

    private TestEnemies() {
    }

    public static Enemy of(String id, double maxHp, double speed, int reward) {
        EnemyType type = new EnemyType(EnemyKind.GOBLIN, maxHp, speed, reward, "#FFFFFF");
        return new Enemy(id, type, maxHp);
    }
}
