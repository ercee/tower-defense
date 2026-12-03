package edu.akdenizcse5051.towerdefense.core.enemy;

import edu.akdenizcse5051.towerdefense.core.enemy.flyweight.EnemyType;
import edu.akdenizcse5051.towerdefense.core.enemy.prototype.EnemyPrototype;
import edu.akdenizcse5051.towerdefense.core.enemy.state.DeadState;
import edu.akdenizcse5051.towerdefense.core.enemy.state.EnemyState;
import edu.akdenizcse5051.towerdefense.core.enemy.state.EnemyStateType;
import edu.akdenizcse5051.towerdefense.core.enemy.state.NormalState;
import edu.akdenizcse5051.towerdefense.core.model.Path;
import edu.akdenizcse5051.towerdefense.core.model.Position;

/**
 * A single enemy walking along the path. Shared stats live in the flyweight
 * {@link EnemyType}; only per-enemy (extrinsic) state is stored here.
 */
public class Enemy implements EnemyPrototype {

    private final String id;
    private final EnemyType type;
    private final double maxHp;
    private double hp;
    private double distance;
    private EnemyState state = NormalState.INSTANCE;

    public Enemy(String id, EnemyType type, double maxHp) {
        if (maxHp <= 0) {
            throw new IllegalArgumentException("maxHp must be positive");
        }
        this.id = id;
        this.type = type;
        this.maxHp = maxHp;
        this.hp = maxHp;
    }

    @Override
    public Enemy cloneWith(String newId, double hpMultiplier) {
        if (hpMultiplier <= 0) {
            throw new IllegalArgumentException("hpMultiplier must be positive");
        }
        return new Enemy(newId, type, maxHp * hpMultiplier);
    }

    public void advance(double deltaTime) {
        distance += type.speed() * state.speedMultiplier() * deltaTime;
        state = state.update(this, deltaTime);
    }

    public void takeDamage(double amount) {
        hp = Math.max(0, hp - amount);
        if (hp <= 0) {
            state = DeadState.INSTANCE;
        }
    }

    public void freeze(double duration) {
        state = state.onFreeze(duration);
    }

    public void poison(double duration, double damagePerSecond) {
        state = state.onPoison(duration, damagePerSecond);
    }

    public EnemyStateType stateType() {
        return state.type();
    }

    public boolean isDead() {
        return hp <= 0;
    }

    public boolean hasReachedEnd(Path path) {
        return distance >= path.length();
    }

    public Position position(Path path) {
        return path.positionAt(distance);
    }

    public String id() {
        return id;
    }

    public EnemyType type() {
        return type;
    }

    public double hp() {
        return hp;
    }

    public double maxHp() {
        return maxHp;
    }

    public double speed() {
        return type.speed();
    }

    public int reward() {
        return type.reward();
    }
}
