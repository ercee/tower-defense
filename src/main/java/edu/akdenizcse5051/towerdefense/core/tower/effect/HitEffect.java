package edu.akdenizcse5051.towerdefense.core.tower.effect;

import edu.akdenizcse5051.towerdefense.core.enemy.Enemy;

/** Side effect a tower applies to an enemy it hits. */
@FunctionalInterface
public interface HitEffect {

    HitEffect NONE = target -> { };

    void apply(Enemy target);
}
