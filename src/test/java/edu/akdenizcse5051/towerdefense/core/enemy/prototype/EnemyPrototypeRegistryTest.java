package edu.akdenizcse5051.towerdefense.core.enemy.prototype;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import edu.akdenizcse5051.towerdefense.core.enemy.Enemy;
import edu.akdenizcse5051.towerdefense.core.enemy.EnemyKind;
import edu.akdenizcse5051.towerdefense.core.enemy.flyweight.EnemyTypeRegistry;
import org.junit.jupiter.api.Test;

class EnemyPrototypeRegistryTest {

    private final EnemyTypeRegistry types = new EnemyTypeRegistry();
    private final EnemyPrototypeRegistry registry = new EnemyPrototypeRegistry(types);

    @Test
    void cloneScalesHpByMultiplier() {
        Enemy clone = registry.create(EnemyKind.GOBLIN, "e1", 2.0);

        double base = types.get(EnemyKind.GOBLIN).baseHp();
        assertEquals(base * 2, clone.maxHp(), 1e-9);
        assertEquals(base * 2, clone.hp(), 1e-9);
    }

    @Test
    void clonesShareTheSameFlyweightType() {
        Enemy a = registry.create(EnemyKind.ARMORED, "a", 1.0);
        Enemy b = registry.create(EnemyKind.ARMORED, "b", 3.0);

        assertSame(a.type(), b.type());
        assertSame(types.get(EnemyKind.ARMORED), a.type());
    }

    @Test
    void clonesAreIndependentObjects() {
        Enemy a = registry.create(EnemyKind.GOBLIN, "a", 1.0);
        Enemy b = registry.create(EnemyKind.GOBLIN, "b", 1.0);

        a.takeDamage(10);

        assertNotSame(a, b);
        assertEquals(b.maxHp(), b.hp(), 1e-9);
    }

    @Test
    void cloneDoesNotCarryOverProgressOrDamage() {
        Enemy original = registry.create(EnemyKind.GOBLIN, "o", 1.0);
        original.takeDamage(5);
        original.advance(3);

        Enemy copy = original.cloneWith("c", 1.0);

        assertEquals(copy.maxHp(), copy.hp(), 1e-9);
    }

    @Test
    void nonPositiveMultiplierIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> registry.create(EnemyKind.BOSS, "b", 0));
    }
}
