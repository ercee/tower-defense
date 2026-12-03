package edu.akdenizcse5051.towerdefense.core.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class EconomyTest {

    @Test
    void spendDeductsGold() {
        Economy economy = new Economy(100, 10);

        economy.spend(30);

        assertEquals(70, economy.gold());
    }

    @Test
    void spendingMoreThanAvailableThrowsAndKeepsGold() {
        Economy economy = new Economy(20, 10);

        assertThrows(InsufficientGoldException.class, () -> economy.spend(21));
        assertEquals(20, economy.gold());
    }

    @Test
    void baseIsDestroyedWhenHealthReachesZero() {
        Economy economy = new Economy(0, 2);

        economy.damageBase(1);
        assertFalse(economy.isBaseDestroyed());

        economy.damageBase(5);
        assertTrue(economy.isBaseDestroyed());
        assertEquals(0, economy.baseHealth());
    }
}
