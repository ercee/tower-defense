package edu.akdenizcse5051.towerdefense.core.tower;

import edu.akdenizcse5051.towerdefense.core.enemy.Enemy;
import edu.akdenizcse5051.towerdefense.core.model.Position;
import edu.akdenizcse5051.towerdefense.core.tower.decorator.UpgradeType;
import edu.akdenizcse5051.towerdefense.core.tower.strategy.TargetingStrategy;
import java.util.List;

/** A defensive structure that fires at enemies in range. */
public interface Tower {

    String id();

    TowerType type();

    Position position();

    double range();

    double damage();

    /** Projectiles fired per attack, each dealing {@link #damage()}. */
    int shotsPerAttack();

    /** Upgrades applied so far, oldest first. */
    List<UpgradeType> upgrades();

    TargetingStrategy targetingStrategy();

    void setTargetingStrategy(TargetingStrategy strategy);

    /** Advances the reload timer. */
    void advance(double deltaTime);

    boolean isReady();

    /** Applies this tower's side effects to an enemy it just hit. */
    void onHit(Enemy enemy);

    /** Starts the reload timer after a shot. */
    void markFired();
}
