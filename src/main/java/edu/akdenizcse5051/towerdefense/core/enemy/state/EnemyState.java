package edu.akdenizcse5051.towerdefense.core.enemy.state;

import edu.akdenizcse5051.towerdefense.core.enemy.Enemy;

/** State: how an enemy moves and reacts to effects right now. */
public interface EnemyState {

    EnemyStateType type();

    /** Factor applied to the enemy's base speed. */
    double speedMultiplier();

    /** Per-tick effects; returns the state to use next. */
    EnemyState update(Enemy enemy, double deltaTime);

    EnemyState onFreeze(double duration);

    EnemyState onPoison(double duration, double damagePerSecond);
}
