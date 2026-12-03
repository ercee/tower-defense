package edu.akdenizcse5051.towerdefense.core.tower.strategy;

import edu.akdenizcse5051.towerdefense.core.enemy.Enemy;
import edu.akdenizcse5051.towerdefense.core.model.Path;
import edu.akdenizcse5051.towerdefense.core.model.Position;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class NearestStrategy implements TargetingStrategy {

    @Override
    public StrategyType type() {
        return StrategyType.NEAREST;
    }

    @Override
    public Optional<Enemy> select(Position origin, List<Enemy> inRange, Path path) {
        return inRange.stream()
                .min(Comparator.comparingDouble(e -> origin.distanceTo(e.position(path))));
    }
}
