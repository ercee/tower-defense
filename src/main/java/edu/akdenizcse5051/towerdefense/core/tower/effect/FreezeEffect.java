package edu.akdenizcse5051.towerdefense.core.tower.effect;

import edu.akdenizcse5051.towerdefense.core.enemy.Enemy;

public record FreezeEffect(double duration) implements HitEffect {

    @Override
    public void apply(Enemy target) {
        target.freeze(duration);
    }
}
