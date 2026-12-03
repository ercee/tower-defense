package edu.akdenizcse5051.towerdefense.core.tower.factory;

import edu.akdenizcse5051.towerdefense.core.model.Position;
import edu.akdenizcse5051.towerdefense.core.tower.BasicTower;
import edu.akdenizcse5051.towerdefense.core.tower.Tower;
import edu.akdenizcse5051.towerdefense.core.tower.TowerType;

/** Expensive, slow, heavy damage. */
public class CannonTowerFactory extends TowerFactory {

    @Override
    public TowerType type() {
        return TowerType.CANNON;
    }

    @Override
    public int cost() {
        return 100;
    }

    @Override
    protected Tower createTower(String id, Position position) {
        return new BasicTower(id, TowerType.CANNON, position, 2.5, 40, 2);
    }
}
