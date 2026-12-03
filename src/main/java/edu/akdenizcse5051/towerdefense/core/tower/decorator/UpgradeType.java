package edu.akdenizcse5051.towerdefense.core.tower.decorator;

import edu.akdenizcse5051.towerdefense.core.tower.Tower;
import java.util.function.UnaryOperator;

/** API-facing upgrades with their price and the decorator that implements them. */
public enum UpgradeType {
    POISON_ARROW(60, PoisonArrowDecorator::new),
    DOUBLE_SHOT(80, DoubleShotDecorator::new),
    RANGE_BOOST(40, RangeBoostDecorator::new);

    private final int cost;
    private final UnaryOperator<Tower> wrapper;

    UpgradeType(int cost, UnaryOperator<Tower> wrapper) {
        this.cost = cost;
        this.wrapper = wrapper;
    }

    public int cost() {
        return cost;
    }

    /** Wraps the tower in this upgrade's decorator. */
    public Tower applyTo(Tower tower) {
        return wrapper.apply(tower);
    }
}
