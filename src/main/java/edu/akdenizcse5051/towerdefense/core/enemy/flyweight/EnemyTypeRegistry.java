package edu.akdenizcse5051.towerdefense.core.enemy.flyweight;

import edu.akdenizcse5051.towerdefense.core.enemy.EnemyKind;
import java.util.EnumMap;
import java.util.Map;

/** Flyweight factory: hands out one shared EnemyType per kind. */
public class EnemyTypeRegistry {

    private final Map<EnemyKind, EnemyType> types = new EnumMap<>(EnemyKind.class);

    public EnemyTypeRegistry() {
        register(new EnemyType(EnemyKind.GOBLIN, 30, 1.0, 10, "#4CAF50"));
        register(new EnemyType(EnemyKind.ARMORED, 80, 0.6, 20, "#9E9E9E"));
        register(new EnemyType(EnemyKind.BOSS, 400, 0.4, 100, "#B71C1C"));
    }

    public EnemyType get(EnemyKind kind) {
        return types.get(kind);
    }

    private void register(EnemyType type) {
        types.put(type.kind(), type);
    }
}
