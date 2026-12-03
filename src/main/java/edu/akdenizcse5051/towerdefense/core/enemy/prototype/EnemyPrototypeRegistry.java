package edu.akdenizcse5051.towerdefense.core.enemy.prototype;

import edu.akdenizcse5051.towerdefense.core.enemy.Enemy;
import edu.akdenizcse5051.towerdefense.core.enemy.EnemyKind;
import edu.akdenizcse5051.towerdefense.core.enemy.flyweight.EnemyType;
import edu.akdenizcse5051.towerdefense.core.enemy.flyweight.EnemyTypeRegistry;
import java.util.EnumMap;
import java.util.Map;

/** Holds one template per enemy kind and clones it on demand. */
public class EnemyPrototypeRegistry {

    private final Map<EnemyKind, EnemyPrototype> prototypes = new EnumMap<>(EnemyKind.class);

    public EnemyPrototypeRegistry(EnemyTypeRegistry types) {
        for (EnemyKind kind : EnemyKind.values()) {
            EnemyType type = types.get(kind);
            prototypes.put(kind, new Enemy("template-" + kind, type, type.baseHp()));
        }
    }

    public Enemy create(EnemyKind kind, String id, double hpMultiplier) {
        return prototypes.get(kind).cloneWith(id, hpMultiplier);
    }
}
