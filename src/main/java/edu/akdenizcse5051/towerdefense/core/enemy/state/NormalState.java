package edu.akdenizcse5051.towerdefense.core.enemy.state;

import edu.akdenizcse5051.towerdefense.core.enemy.Enemy;

public final class NormalState implements EnemyState {

    public static final NormalState INSTANCE = new NormalState();

    private NormalState() {
    }

    @Override
    public EnemyStateType type() {
        return EnemyStateType.NORMAL;
    }

    @Override
    public double speedMultiplier() {
        return 1.0;
    }

    @Override
    public EnemyState update(Enemy enemy, double deltaTime) {
        return this;
    }

    @Override
    public EnemyState onFreeze(double duration) {
        return new FrozenState(duration);
    }

    @Override
    public EnemyState onPoison(double duration, double damagePerSecond) {
        return new PoisonedState(duration, damagePerSecond);
    }
}
