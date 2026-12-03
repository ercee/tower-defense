package edu.akdenizcse5051.towerdefense.core.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import edu.akdenizcse5051.towerdefense.core.enemy.TestEnemies;
import edu.akdenizcse5051.towerdefense.core.model.Path;
import edu.akdenizcse5051.towerdefense.core.model.Position;
import edu.akdenizcse5051.towerdefense.core.model.TowerView;
import edu.akdenizcse5051.towerdefense.core.tower.Tower;
import edu.akdenizcse5051.towerdefense.core.tower.TowerNotFoundException;
import edu.akdenizcse5051.towerdefense.core.tower.TowerType;
import edu.akdenizcse5051.towerdefense.core.tower.decorator.UpgradeAlreadyAppliedException;
import edu.akdenizcse5051.towerdefense.core.tower.decorator.UpgradeType;
import edu.akdenizcse5051.towerdefense.core.tower.strategy.StrategyType;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GameEngineUpgradeTest {

    private Economy economy;
    private GameEngine engine;
    private Tower archer;

    @BeforeEach
    void setUp() {
        Path path = new Path(List.of(new Position(0, 0), new Position(100, 0)));
        economy = new Economy(200, 10);
        engine = new GameEngine(path, economy);
        archer = engine.buildTower(TowerType.ARCHER, new Position(0, 1));
    }

    private TowerView towerView() {
        return engine.snapshot().towers().get(0);
    }

    @Test
    void upgradeSpendsGoldAndKeepsIdentityAndPosition() {
        Tower upgraded = engine.upgradeTower(archer.id(), UpgradeType.RANGE_BOOST);

        assertEquals(150 - UpgradeType.RANGE_BOOST.cost(), economy.gold());
        assertEquals(archer.id(), upgraded.id());
        assertEquals(1, engine.snapshot().towers().size());
        assertEquals(List.of("RANGE_BOOST"), towerView().upgrades());
        assertEquals(4.0, towerView().range(), 1e-9);
    }

    @Test
    void upgradeKeepsTheChosenTargetingStrategy() {
        engine.changeStrategy(archer.id(), StrategyType.FASTEST);

        engine.upgradeTower(archer.id(), UpgradeType.DOUBLE_SHOT);

        assertEquals("FASTEST", towerView().strategy());
    }

    @Test
    void doubleShotDealsTwiceTheDamagePerAttack() {
        engine.upgradeTower(archer.id(), UpgradeType.DOUBLE_SHOT);
        engine.spawn(TestEnemies.of("e", 100, 0, 5));

        engine.tick(0.5);

        assertEquals(80.0, engine.snapshot().enemies().get(0).hp(), 1e-9);
    }

    @Test
    void poisonArrowLeavesTheEnemyPoisoned() {
        engine.upgradeTower(archer.id(), UpgradeType.POISON_ARROW);
        engine.spawn(TestEnemies.of("e", 100, 0, 5));

        engine.tick(0.5);

        assertEquals("POISONED", engine.snapshot().enemies().get(0).state());
    }

    @Test
    void upgradesCanBeStacked() {
        engine.upgradeTower(archer.id(), UpgradeType.RANGE_BOOST);
        engine.upgradeTower(archer.id(), UpgradeType.DOUBLE_SHOT);

        assertEquals(List.of("RANGE_BOOST", "DOUBLE_SHOT"), towerView().upgrades());
    }

    @Test
    void sameUpgradeTwiceIsRejectedWithoutCharging() {
        engine.upgradeTower(archer.id(), UpgradeType.RANGE_BOOST);
        int goldAfterFirst = economy.gold();

        assertThrows(UpgradeAlreadyAppliedException.class,
                () -> engine.upgradeTower(archer.id(), UpgradeType.RANGE_BOOST));
        assertEquals(goldAfterFirst, economy.gold());
    }

    @Test
    void upgradeWithoutEnoughGoldLeavesTheTowerUnchanged() {
        Economy poor = new Economy(50, 10);
        GameEngine poorEngine = new GameEngine(
                new Path(List.of(new Position(0, 0), new Position(10, 0))), poor);
        Tower tower = poorEngine.buildTower(TowerType.ARCHER, new Position(0, 1));

        assertThrows(InsufficientGoldException.class,
                () -> poorEngine.upgradeTower(tower.id(), UpgradeType.POISON_ARROW));
        assertEquals(List.of(), poorEngine.snapshot().towers().get(0).upgrades());
    }

    @Test
    void upgradingAnUnknownTowerThrows() {
        assertThrows(TowerNotFoundException.class,
                () -> engine.upgradeTower("missing", UpgradeType.RANGE_BOOST));
    }
}
