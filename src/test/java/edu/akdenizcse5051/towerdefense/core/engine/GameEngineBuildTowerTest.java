package edu.akdenizcse5051.towerdefense.core.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import edu.akdenizcse5051.towerdefense.core.model.Path;
import edu.akdenizcse5051.towerdefense.core.model.Position;
import edu.akdenizcse5051.towerdefense.core.tower.Tower;
import edu.akdenizcse5051.towerdefense.core.tower.TowerType;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GameEngineBuildTowerTest {

    private Economy economy;
    private GameEngine engine;

    @BeforeEach
    void setUp() {
        Path path = new Path(List.of(new Position(0, 0), new Position(10, 0)));
        economy = new Economy(100, 10);
        engine = new GameEngine(path, economy);
    }

    @Test
    void buildTowerAddsTowerAndSpendsGold() {
        Tower tower = engine.buildTower(TowerType.ARCHER, new Position(2, 2));

        assertEquals(1, engine.snapshot().towers().size());
        assertEquals("ARCHER", engine.snapshot().towers().get(0).type());
        assertEquals(50, economy.gold());
        assertEquals(tower.id(), engine.snapshot().towers().get(0).id());
    }

    @Test
    void builtTowersGetDistinctIds() {
        Tower first = engine.buildTower(TowerType.ARCHER, new Position(1, 1));
        Tower second = engine.buildTower(TowerType.ARCHER, new Position(2, 2));

        assertNotEquals(first.id(), second.id());
    }

    @Test
    void buildOnOccupiedPositionThrowsWithoutSpending() {
        engine.buildTower(TowerType.ARCHER, new Position(2, 2));

        assertThrows(PositionOccupiedException.class,
                () -> engine.buildTower(TowerType.ARCHER, new Position(2, 2)));
        assertEquals(50, economy.gold());
        assertEquals(1, engine.snapshot().towers().size());
    }

    @Test
    void buildWithoutEnoughGoldThrowsAndAddsNothing() {
        engine.buildTower(TowerType.ARCHER, new Position(3, 3));

        assertThrows(InsufficientGoldException.class,
                () -> engine.buildTower(TowerType.CANNON, new Position(1, 1)));
        Tower next = engine.buildTower(TowerType.ARCHER, new Position(4, 4));

        assertEquals(2, engine.snapshot().towers().size());
        assertEquals("tower-2", next.id());
    }
}
