package edu.akdenizcse5051.towerdefense.core.enemy.state;

import edu.akdenizcse5051.towerdefense.core.enemy.Enemy;

/** Heavily slowed; immune to poison until the freeze wears off. */
public final class FrozenState implements EnemyState {

    static final double SLOW_FACTOR = 0.3;

    private final double remaining;

    FrozenState(double remaining) {
        this.remaining = remaining;
    }

    @Override
    public EnemyStateType type() {
        return EnemyStateType.FROZEN;
    }

    @Override
    public double speedMultiplier() {
        return SLOW_FACTOR;
    }

    @Override
    public EnemyState update(Enemy enemy, double deltaTime) {
        double left = remaining - deltaTime;
        return left <= 0 ? NormalState.INSTANCE : new FrozenState(left);
    }

    @Override
    public EnemyState onFreeze(double duration) {
        return new FrozenState(Math.max(remaining, duration));
    }

    @Override
    public EnemyState onPoison(double duration, double damagePerSecond) {
        return this;
    }
}
