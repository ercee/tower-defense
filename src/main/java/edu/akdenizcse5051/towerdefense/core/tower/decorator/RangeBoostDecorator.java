package edu.akdenizcse5051.towerdefense.core.tower.decorator;

import edu.akdenizcse5051.towerdefense.core.tower.Tower;

public class RangeBoostDecorator extends TowerDecorator {

    static final double RANGE_BONUS = 1.0;

    public RangeBoostDecorator(Tower wrapped) {
        super(wrapped, UpgradeType.RANGE_BOOST);
    }

    @Override
    public double range() {
        return super.range() + RANGE_BONUS;
    }
}
