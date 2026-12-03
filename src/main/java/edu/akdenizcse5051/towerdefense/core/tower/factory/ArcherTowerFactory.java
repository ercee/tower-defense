package edu.akdenizcse5051.towerdefense.core.tower.factory;

import edu.akdenizcse5051.towerdefense.core.model.Position;
import edu.akdenizcse5051.towerdefense.core.tower.BasicTower;
import edu.akdenizcse5051.towerdefense.core.tower.Tower;
import edu.akdenizcse5051.towerdefense.core.tower.TowerType;

/** Cheap, fast-firing, low damage. */
public class ArcherTowerFactory extends TowerFactory {

    @Override
    public TowerType type() {
        return TowerType.ARCHER;
    }

    @Override
    public int cost() {
        return 50;
    }

    @Override
    protected Tower createTower(String id, Position position) {
        return new BasicTower(id, TowerType.ARCHER, position, 3, 10, 0.5);
    }
}
