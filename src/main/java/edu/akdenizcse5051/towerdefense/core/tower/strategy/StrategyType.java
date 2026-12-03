package edu.akdenizcse5051.towerdefense.core.tower.strategy;

/** API-facing names of the targeting strategies. */
public enum StrategyType {
    NEAREST(new NearestStrategy()),
    LOWEST_HP(new LowestHpStrategy()),
    FASTEST(new FastestStrategy());

    private final TargetingStrategy strategy;

    StrategyType(TargetingStrategy strategy) {
        this.strategy = strategy;
    }

    /** Strategies are stateless, so one shared instance is safe. */
    public TargetingStrategy strategy() {
        return strategy;
    }
}
