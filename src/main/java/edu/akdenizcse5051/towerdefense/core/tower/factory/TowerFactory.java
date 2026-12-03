package edu.akdenizcse5051.towerdefense.core.tower.factory;

import edu.akdenizcse5051.towerdefense.core.engine.Economy;
import edu.akdenizcse5051.towerdefense.core.model.Position;
import edu.akdenizcse5051.towerdefense.core.tower.Tower;
import edu.akdenizcse5051.towerdefense.core.tower.TowerType;

/** Factory Method creator: shared purchase flow, subclasses pick the product. */
public abstract class TowerFactory {

    public abstract TowerType type();

    public abstract int cost();

    protected abstract Tower createTower(String id, Position position);

    /** Charges the cost first, so a failed purchase creates nothing. */
    public final Tower build(String id, Position position, Economy economy) {
        economy.spend(cost());
        return createTower(id, position);
    }
}
