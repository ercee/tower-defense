package edu.akdenizcse5051.towerdefense.core.enemy.flyweight;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import edu.akdenizcse5051.towerdefense.core.enemy.EnemyKind;
import org.junit.jupiter.api.Test;

class EnemyTypeRegistryTest {

    private final EnemyTypeRegistry registry = new EnemyTypeRegistry();

    @Test
    void sameKindAlwaysReturnsTheSharedInstance() {
        assertSame(registry.get(EnemyKind.GOBLIN), registry.get(EnemyKind.GOBLIN));
    }

    @Test
    void everyKindIsRegisteredWithMatchingKind() {
        for (EnemyKind kind : EnemyKind.values()) {
            assertNotNull(registry.get(kind));
            assertEquals(kind, registry.get(kind).kind());
        }
    }

    @Test
    void invalidStatsAreRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new EnemyType(EnemyKind.GOBLIN, 0, 1, 1, "#000000"));
    }
}
