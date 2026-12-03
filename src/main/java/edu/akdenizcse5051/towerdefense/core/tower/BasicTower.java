package edu.akdenizcse5051.towerdefense.core.tower;

import edu.akdenizcse5051.towerdefense.core.enemy.Enemy;
import edu.akdenizcse5051.towerdefense.core.model.Position;
import edu.akdenizcse5051.towerdefense.core.tower.decorator.UpgradeType;
import edu.akdenizcse5051.towerdefense.core.tower.effect.HitEffect;
import edu.akdenizcse5051.towerdefense.core.tower.strategy.StrategyType;
import edu.akdenizcse5051.towerdefense.core.tower.strategy.TargetingStrategy;
import java.util.List;
import java.util.Objects;

/** Plain tower with fixed stats. */
public class BasicTower implements Tower {

    private final String id;
    private final TowerType type;
    private final Position position;
    private final double range;
    private final double damage;
    private final double fireInterval;
    private final HitEffect hitEffect;
    private double cooldown;
    private TargetingStrategy strategy = StrategyType.NEAREST.strategy();

    public BasicTower(String id, TowerType type, Position position, double range,
                      double damage, double fireInterval) {
        this(id, type, position, range, damage, fireInterval, HitEffect.NONE);
    }

    public BasicTower(String id, TowerType type, Position position, double range,
                      double damage, double fireInterval, HitEffect hitEffect) {
        if (range <= 0 || damage <= 0 || fireInterval <= 0) {
            throw new IllegalArgumentException("Invalid tower stats");
        }
        this.id = id;
        this.type = type;
        this.position = position;
        this.range = range;
        this.damage = damage;
        this.fireInterval = fireInterval;
        this.hitEffect = hitEffect;
    }

    @Override
    public void onHit(Enemy enemy) {
        hitEffect.apply(enemy);
    }

    @Override
    public String id() {
        return id;
    }

    @Override
    public TowerType type() {
        return type;
    }

    @Override
    public Position position() {
        return position;
    }

    @Override
    public double range() {
        return range;
    }

    @Override
    public double damage() {
        return damage;
    }

    @Override
    public int shotsPerAttack() {
        return 1;
    }

    @Override
    public List<UpgradeType> upgrades() {
        return List.of();
    }

    @Override
    public TargetingStrategy targetingStrategy() {
        return strategy;
    }

    @Override
    public void setTargetingStrategy(TargetingStrategy strategy) {
        this.strategy = Objects.requireNonNull(strategy);
    }

    @Override
    public void advance(double deltaTime) {
        cooldown = Math.max(0, cooldown - deltaTime);
    }

    @Override
    public boolean isReady() {
        return cooldown <= 0;
    }

    @Override
    public void markFired() {
        cooldown = fireInterval;
    }
}
