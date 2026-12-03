package edu.akdenizcse5051.towerdefense.core.tower.strategy;

import edu.akdenizcse5051.towerdefense.core.enemy.Enemy;
import edu.akdenizcse5051.towerdefense.core.model.Path;
import edu.akdenizcse5051.towerdefense.core.model.Position;
import java.util.List;
import java.util.Optional;

/** Strategy: picks which in-range enemy a tower shoots at. */
public interface TargetingStrategy {

    StrategyType type();

    /** Chooses among enemies already known to be in range. */
    Optional<Enemy> select(Position origin, List<Enemy> inRange, Path path);
}
