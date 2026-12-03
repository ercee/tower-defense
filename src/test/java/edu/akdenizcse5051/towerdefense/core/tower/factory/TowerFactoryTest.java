package edu.akdenizcse5051.towerdefense.core.tower.factory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import edu.akdenizcse5051.towerdefense.core.engine.Economy;
import edu.akdenizcse5051.towerdefense.core.engine.InsufficientGoldException;
import edu.akdenizcse5051.towerdefense.core.model.Position;
import edu.akdenizcse5051.towerdefense.core.tower.Tower;
import edu.akdenizcse5051.towerdefense.core.tower.TowerType;
import org.junit.jupiter.api.Test;

class TowerFactoryTest {

    private final Position at = new Position(3, 4);

    @Test
    void registryHasAFactoryForEveryTowerType() {
        for (TowerType type : TowerType.values()) {
            assertNotNull(TowerFactories.forType(type));
            assertEquals(type, TowerFactories.forType(type).type());
        }
    }

    @Test
    void eachFactoryBuildsItsOwnTowerTypeAtGivenPosition() {
        for (TowerType type : TowerType.values()) {
            Tower tower = TowerFactories.forType(type).build("t", at, new Economy(1000, 10));

            assertEquals(type, tower.type());
            assertEquals(at, tower.position());
            assertEquals("t", tower.id());
        }
    }

    @Test
    void buildChargesTheFactoryCost() {
        Economy economy = new Economy(200, 10);
        TowerFactory cannon = TowerFactories.forType(TowerType.CANNON);

        cannon.build("t", at, economy);

        assertEquals(200 - cannon.cost(), economy.gold());
    }

    @Test
    void buildWithoutEnoughGoldThrowsAndKeepsGold() {
        Economy economy = new Economy(10, 10);
        TowerFactory archer = TowerFactories.forType(TowerType.ARCHER);

        assertThrows(InsufficientGoldException.class, () -> archer.build("t", at, economy));
        assertEquals(10, economy.gold());
    }

    @Test
    void towerTypesDifferInStats() {
        Tower archer = TowerFactories.forType(TowerType.ARCHER).build("a", at, new Economy(1000, 1));
        Tower cannon = TowerFactories.forType(TowerType.CANNON).build("c", at, new Economy(1000, 1));

        assertEquals(true, cannon.damage() > archer.damage());
    }
}
