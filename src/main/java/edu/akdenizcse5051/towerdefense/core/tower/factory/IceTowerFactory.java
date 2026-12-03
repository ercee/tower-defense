package edu.akdenizcse5051.towerdefense.core.tower.factory;

import edu.akdenizcse5051.towerdefense.core.model.Position;
import edu.akdenizcse5051.towerdefense.core.tower.BasicTower;
import edu.akdenizcse5051.towerdefense.core.tower.Tower;
import edu.akdenizcse5051.towerdefense.core.tower.TowerType;
import edu.akdenizcse5051.towerdefense.core.tower.effect.FreezeEffect;

/** Low damage, but freezes enemies it hits. */
public class IceTowerFactory extends TowerFactory {

    @Override
    public TowerType type() {
        return TowerType.ICE;
    }

    @Override
    public int cost() {
        return 75;
    }

    @Override
    protected Tower createTower(String id, Position position) {
        return new BasicTower(id, TowerType.ICE, position, 2.5, 5, 1, new FreezeEffect(1.5));
    }
}
