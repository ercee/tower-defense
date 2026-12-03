package edu.akdenizcse5051.towerdefense.core.tower.decorator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.akdenizcse5051.towerdefense.core.enemy.Enemy;
import edu.akdenizcse5051.towerdefense.core.enemy.TestEnemies;
import edu.akdenizcse5051.towerdefense.core.enemy.state.EnemyStateType;
import edu.akdenizcse5051.towerdefense.core.model.Position;
import edu.akdenizcse5051.towerdefense.core.tower.BasicTower;
import edu.akdenizcse5051.towerdefense.core.tower.Tower;
import edu.akdenizcse5051.towerdefense.core.tower.TowerType;
import edu.akdenizcse5051.towerdefense.core.tower.effect.FreezeEffect;
import edu.akdenizcse5051.towerdefense.core.tower.strategy.StrategyType;
import java.util.List;
import org.junit.jupiter.api.Test;

class TowerDecoratorTest {

    private final Tower base = new BasicTower("t1", TowerType.ARCHER, new Position(2, 3), 3, 10, 1);

    @Test
    void rangeBoostRaisesRangeAndKeepsEverythingElse() {
        Tower boosted = UpgradeType.RANGE_BOOST.applyTo(base);

        assertEquals(4.0, boosted.range(), 1e-9);
        assertEquals("t1", boosted.id());
        assertEquals(TowerType.ARCHER, boosted.type());
        assertEquals(new Position(2, 3), boosted.position());
        assertEquals(10.0, boosted.damage(), 1e-9);
    }

    @Test
    void doubleShotDoublesShotsAndStacksMultiplicatively() {
        Tower once = UpgradeType.DOUBLE_SHOT.applyTo(base);

        assertEquals(1, base.shotsPerAttack());
        assertEquals(2, once.shotsPerAttack());
        assertEquals(4, new DoubleShotDecorator(once).shotsPerAttack());
    }

    @Test
    void poisonArrowPoisonsTheEnemyItHits() {
        Enemy enemy = TestEnemies.of("e", 100, 1, 5);

        UpgradeType.POISON_ARROW.applyTo(base).onHit(enemy);

        assertEquals(EnemyStateType.POISONED, enemy.stateType());
    }

    @Test
    void decoratorKeepsTheWrappedTowersOwnHitEffect() {
        Tower ice = new BasicTower("ice", TowerType.ICE, new Position(0, 0), 2, 5, 1,
                new FreezeEffect(2));
        Enemy enemy = TestEnemies.of("e", 100, 1, 5);

        UpgradeType.RANGE_BOOST.applyTo(ice).onHit(enemy);

        assertEquals(EnemyStateType.FROZEN, enemy.stateType());
    }

    @Test
    void strategyChangesReachTheWrappedTower() {
        Tower decorated = UpgradeType.RANGE_BOOST.applyTo(base);

        decorated.setTargetingStrategy(StrategyType.LOWEST_HP.strategy());

        assertEquals(StrategyType.LOWEST_HP, decorated.targetingStrategy().type());
        assertSame(base.targetingStrategy(), decorated.targetingStrategy());
    }

    @Test
    void reloadStateIsSharedWithTheWrappedTower() {
        Tower decorated = UpgradeType.DOUBLE_SHOT.applyTo(base);

        decorated.markFired();
        assertFalse(base.isReady());

        decorated.advance(1);
        assertTrue(base.isReady());
    }

    @Test
    void upgradesAreListedInApplicationOrder() {
        Tower stacked = UpgradeType.DOUBLE_SHOT.applyTo(UpgradeType.RANGE_BOOST.applyTo(base));

        assertEquals(List.of(UpgradeType.RANGE_BOOST, UpgradeType.DOUBLE_SHOT), stacked.upgrades());
        assertEquals(List.of(), base.upgrades());
    }
}
