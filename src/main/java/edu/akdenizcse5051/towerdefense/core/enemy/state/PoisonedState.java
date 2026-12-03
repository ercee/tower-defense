package edu.akdenizcse5051.towerdefense.core.enemy.state;

import edu.akdenizcse5051.towerdefense.core.enemy.Enemy;

/** Takes damage over time at full speed. */
public final class PoisonedState implements EnemyState {

    private final double remaining;
    private final double damagePerSecond;

    PoisonedState(double remaining, double damagePerSecond) {
        this.remaining = remaining;
        this.damagePerSecond = damagePerSecond;
    }

    @Override
    public EnemyStateType type() {
        return EnemyStateType.POISONED;
    }

    @Override
    public double speedMultiplier() {
        return 1.0;
    }

    @Override
    public EnemyState update(Enemy enemy, double deltaTime) {
        enemy.takeDamage(damagePerSecond * Math.min(deltaTime, remaining));
        if (enemy.isDead()) {
            return DeadState.INSTANCE;
        }
        double left = remaining - deltaTime;
        return left <= 0 ? NormalState.INSTANCE : new PoisonedState(left, damagePerSecond);
    }

    @Override
    public EnemyState onFreeze(double duration) {
        return new FrozenState(duration);
    }

    @Override
    public EnemyState onPoison(double duration, double damagePerSecond) {
        return new PoisonedState(Math.max(remaining, duration),
                Math.max(this.damagePerSecond, damagePerSecond));
    }
}
