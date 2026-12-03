package edu.akdenizcse5051.towerdefense.core.tower.decorator;

import edu.akdenizcse5051.towerdefense.core.enemy.Enemy;
import edu.akdenizcse5051.towerdefense.core.model.Position;
import edu.akdenizcse5051.towerdefense.core.tower.Tower;
import edu.akdenizcse5051.towerdefense.core.tower.TowerType;
import edu.akdenizcse5051.towerdefense.core.tower.strategy.TargetingStrategy;
import java.util.ArrayList;
import java.util.List;

/** Decorator base: forwards everything; subclasses override what they change. */
public abstract class TowerDecorator implements Tower {

    private final Tower wrapped;
    private final UpgradeType upgrade;

    protected TowerDecorator(Tower wrapped, UpgradeType upgrade) {
        this.wrapped = wrapped;
        this.upgrade = upgrade;
    }

    @Override
    public String id() {
        return wrapped.id();
    }

    @Override
    public TowerType type() {
        return wrapped.type();
    }

    @Override
    public Position position() {
        return wrapped.position();
    }

    @Override
    public double range() {
        return wrapped.range();
    }

    @Override
    public double damage() {
        return wrapped.damage();
    }

    @Override
    public int shotsPerAttack() {
        return wrapped.shotsPerAttack();
    }

    @Override
    public List<UpgradeType> upgrades() {
        List<UpgradeType> all = new ArrayList<>(wrapped.upgrades());
        all.add(upgrade);
        return List.copyOf(all);
    }

    @Override
    public TargetingStrategy targetingStrategy() {
        return wrapped.targetingStrategy();
    }

    @Override
    public void setTargetingStrategy(TargetingStrategy strategy) {
        wrapped.setTargetingStrategy(strategy);
    }

    @Override
    public void onHit(Enemy enemy) {
        wrapped.onHit(enemy);
    }

    @Override
    public void advance(double deltaTime) {
        wrapped.advance(deltaTime);
    }

    @Override
    public boolean isReady() {
        return wrapped.isReady();
    }

    @Override
    public void markFired() {
        wrapped.markFired();
    }
}
