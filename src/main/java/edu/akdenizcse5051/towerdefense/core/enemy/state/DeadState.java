package edu.akdenizcse5051.towerdefense.core.enemy.state;

import edu.akdenizcse5051.towerdefense.core.enemy.Enemy;

/** Terminal state: no movement, ignores every effect. */
public final class DeadState implements EnemyState {

    public static final DeadState INSTANCE = new DeadState();

    private DeadState() {
    }

    @Override
    public EnemyStateType type() {
        return EnemyStateType.DEAD;
    }

    @Override
    public double speedMultiplier() {
        return 0.0;
    }

    @Override
    public EnemyState update(Enemy enemy, double deltaTime) {
        return this;
    }

    @Override
    public EnemyState onFreeze(double duration) {
        return this;
    }

    @Override
    public EnemyState onPoison(double duration, double damagePerSecond) {
        return this;
    }
}
