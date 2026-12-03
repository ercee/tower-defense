package edu.akdenizcse5051.towerdefense.api.config;

import edu.akdenizcse5051.towerdefense.core.engine.Economy;
import edu.akdenizcse5051.towerdefense.core.engine.GameEngine;
import edu.akdenizcse5051.towerdefense.core.model.GameMap;
import edu.akdenizcse5051.towerdefense.core.model.Path;
import edu.akdenizcse5051.towerdefense.core.model.Position;
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Wires the Spring-free core: the single fixed map and starting resources. */
@Configuration
public class GameConfig {

    private static final int STARTING_GOLD = 200;
    private static final int BASE_HEALTH = 10;

    @Bean
    GameMap gameMap() {
        Path path = new Path(List.of(
                new Position(0, 3), new Position(3, 3), new Position(3, 6),
                new Position(8, 6), new Position(8, 1), new Position(11, 1)));
        return new GameMap(12, 8, path);
    }

    @Bean
    EngineFactory engineFactory(GameMap map) {
        return () -> new GameEngine(map.path(), new Economy(STARTING_GOLD, BASE_HEALTH));
    }
}
