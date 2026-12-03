package edu.akdenizcse5051.towerdefense.core.tower.decorator;

import edu.akdenizcse5051.towerdefense.core.tower.Tower;

public class DoubleShotDecorator extends TowerDecorator {

    public DoubleShotDecorator(Tower wrapped) {
        super(wrapped, UpgradeType.DOUBLE_SHOT);
    }

    @Override
    public int shotsPerAttack() {
        return super.shotsPerAttack() * 2;
    }
}
