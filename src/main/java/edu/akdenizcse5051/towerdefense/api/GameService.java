package edu.akdenizcse5051.towerdefense.api;

import edu.akdenizcse5051.towerdefense.api.config.EngineFactory;
import edu.akdenizcse5051.towerdefense.api.dto.InitResponse;
import edu.akdenizcse5051.towerdefense.api.dto.PointDto;
import edu.akdenizcse5051.towerdefense.core.engine.GameEngine;
import edu.akdenizcse5051.towerdefense.core.model.GameMap;
import edu.akdenizcse5051.towerdefense.core.model.GameSnapshot;
import edu.akdenizcse5051.towerdefense.core.model.InvalidPlacementException;
import edu.akdenizcse5051.towerdefense.core.model.Position;
import edu.akdenizcse5051.towerdefense.core.tower.TowerType;
import edu.akdenizcse5051.towerdefense.core.tower.decorator.UpgradeType;
import edu.akdenizcse5051.towerdefense.core.tower.strategy.StrategyType;
import org.springframework.stereotype.Service;

/** Single entry point to the one running game; methods are serialized. */
@Service
public class GameService {

    private final GameMap map;
    private final EngineFactory engineFactory;
    private GameEngine engine;

    public GameService(GameMap map, EngineFactory engineFactory) {
        this.map = map;
        this.engineFactory = engineFactory;
        this.engine = engineFactory.create();
    }

    public synchronized InitResponse init() {
        engine = engineFactory.create();
        return info();
    }

    /** Map and current headline numbers, without resetting the game. */
    public synchronized InitResponse info() {
        GameSnapshot snapshot = engine.snapshot();
        return new InitResponse(map.gridWidth(), map.gridHeight(),
                map.path().waypoints().stream().map(p -> new PointDto(p.x(), p.y())).toList(),
                snapshot.gold(), snapshot.baseHealth(), snapshot.waveNumber(),
                engine.totalWaves(), snapshot.gameState());
    }

    /** Read-only view; does not advance time. */
    public synchronized GameSnapshot state() {
        return engine.snapshot();
    }

    public synchronized GameSnapshot tick(double deltaTime) {
        engine.tick(deltaTime);
        return engine.snapshot();
    }

    public synchronized GameSnapshot startNextWave() {
        engine.startNextWave();
        return engine.snapshot();
    }

    public synchronized GameSnapshot buildTower(TowerType type, int x, int y) {
        if (!map.isBuildable(x, y)) {
            throw new InvalidPlacementException(x, y);
        }
        engine.buildTower(type, new Position(x, y));
        return engine.snapshot();
    }

    public synchronized GameSnapshot upgradeTower(String towerId, UpgradeType upgrade) {
        engine.upgradeTower(towerId, upgrade);
        return engine.snapshot();
    }

    public synchronized GameSnapshot changeStrategy(String towerId, StrategyType strategy) {
        engine.changeStrategy(towerId, strategy);
        return engine.snapshot();
    }
}
