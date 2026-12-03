package edu.akdenizcse5051.towerdefense.core.tower.decorator;

import edu.akdenizcse5051.towerdefense.core.enemy.Enemy;
import edu.akdenizcse5051.towerdefense.core.tower.Tower;

public class PoisonArrowDecorator extends TowerDecorator {

    static final double POISON_SECONDS = 3.0;
    static final double POISON_DPS = 4.0;

    public PoisonArrowDecorator(Tower wrapped) {
        super(wrapped, UpgradeType.POISON_ARROW);
    }

    @Override
    public void onHit(Enemy enemy) {
        super.onHit(enemy);
        enemy.poison(POISON_SECONDS, POISON_DPS);
    }
}
