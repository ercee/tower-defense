package edu.akdenizcse5051.towerdefense.core.engine;

import edu.akdenizcse5051.towerdefense.core.enemy.Enemy;
import edu.akdenizcse5051.towerdefense.core.game.state.GameContext;
import edu.akdenizcse5051.towerdefense.core.game.state.GameState;
import edu.akdenizcse5051.towerdefense.core.game.state.GameStateType;
import edu.akdenizcse5051.towerdefense.core.game.state.IllegalGameStateException;
import edu.akdenizcse5051.towerdefense.core.game.state.PreparationState;
import edu.akdenizcse5051.towerdefense.core.model.EnemyView;
import edu.akdenizcse5051.towerdefense.core.model.GameSnapshot;
import edu.akdenizcse5051.towerdefense.core.model.Path;
import edu.akdenizcse5051.towerdefense.core.model.Position;
import edu.akdenizcse5051.towerdefense.core.model.TowerView;
import edu.akdenizcse5051.towerdefense.core.tower.Tower;
import edu.akdenizcse5051.towerdefense.core.tower.TowerNotFoundException;
import edu.akdenizcse5051.towerdefense.core.tower.TowerType;
import edu.akdenizcse5051.towerdefense.core.tower.decorator.UpgradeAlreadyAppliedException;
import edu.akdenizcse5051.towerdefense.core.tower.decorator.UpgradeType;
import edu.akdenizcse5051.towerdefense.core.tower.factory.TowerFactories;
import edu.akdenizcse5051.towerdefense.core.tower.strategy.StrategyType;
import edu.akdenizcse5051.towerdefense.core.wave.WaveManager;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;

/** Runs the simulation: movement, firing, rewards and base damage. */
public class GameEngine {

    static final int LEAK_DAMAGE = 1;

    private final Path path;
    private final Economy economy;
    private final List<Tower> towers = new ArrayList<>();
    private final List<Enemy> enemies = new ArrayList<>();
    private final WaveManager waveManager;
    private final GameContext context = new EngineContext();
    private GameState state = PreparationState.INSTANCE;
    private int towerSequence;

    public GameEngine(Path path, Economy economy) {
        this(path, economy, WaveManager.createDefault());
    }

    public GameEngine(Path path, Economy economy, WaveManager waveManager) {
        this.path = path;
        this.economy = economy;
        this.waveManager = waveManager;
    }

    public GameStateType gameState() {
        return state.type();
    }

    public int totalWaves() {
        return waveManager.totalWaves();
    }

    public void startNextWave() {
        state.startNextWave(context);
    }

    public void addTower(Tower tower) {
        towers.add(tower);
    }

    /** Buys and places a tower; fails without side effects if it cannot. */
    public Tower buildTower(TowerType type, Position position) {
        requireChangesAllowed();
        if (towers.stream().anyMatch(t -> t.position().equals(position))) {
            throw new PositionOccupiedException(position);
        }
        String id = "tower-" + (towerSequence + 1);
        Tower tower = TowerFactories.forType(type).build(id, position, economy);
        towerSequence++;
        towers.add(tower);
        return tower;
    }

    public void changeStrategy(String towerId, StrategyType type) {
        requireChangesAllowed();
        towers.get(indexOfTower(towerId)).setTargetingStrategy(type.strategy());
    }

    /** Wraps a tower in an upgrade decorator; fails without side effects if it cannot. */
    public Tower upgradeTower(String towerId, UpgradeType upgrade) {
        requireChangesAllowed();
        int index = indexOfTower(towerId);
        Tower current = towers.get(index);
        if (current.upgrades().contains(upgrade)) {
            throw new UpgradeAlreadyAppliedException(towerId, upgrade);
        }
        economy.spend(upgrade.cost());
        Tower upgraded = upgrade.applyTo(current);
        towers.set(index, upgraded);
        return upgraded;
    }

    private void requireChangesAllowed() {
        if (!state.allowsChanges()) {
            throw new IllegalGameStateException("Changes are not allowed in " + state.type());
        }
    }

    private int indexOfTower(String towerId) {
        for (int i = 0; i < towers.size(); i++) {
            if (towers.get(i).id().equals(towerId)) {
                return i;
            }
        }
        throw new TowerNotFoundException(towerId);
    }

    public void spawn(Enemy enemy) {
        enemies.add(enemy);
    }

    public void tick(double deltaTime) {
        if (deltaTime <= 0) {
            throw new IllegalArgumentException("deltaTime must be positive");
        }
        state.tick(context, deltaTime);
    }

    public GameSnapshot snapshot() {
        List<TowerView> towerViews = towers.stream()
                .map(t -> new TowerView(t.id(), t.type().name(), t.position().x(),
                        t.position().y(), t.range(), t.targetingStrategy().type().name(),
                        t.upgrades().stream().map(Enum::name).toList()))
                .toList();
        List<EnemyView> enemyViews = enemies.stream()
                .map(this::toView)
                .toList();
        return new GameSnapshot(towerViews, enemyViews, economy.gold(),
                economy.baseHealth(), waveManager.currentWave(), state.type().name());
    }

    private void simulate(double deltaTime) {
        enemies.addAll(waveManager.update(deltaTime));
        moveEnemies(deltaTime);
        reapDeadEnemies();
        fireTowers(deltaTime);
    }

    private void moveEnemies(double deltaTime) {
        Iterator<Enemy> it = enemies.iterator();
        while (it.hasNext()) {
            Enemy enemy = it.next();
            enemy.advance(deltaTime);
            if (!enemy.isDead() && enemy.hasReachedEnd(path)) {
                economy.damageBase(LEAK_DAMAGE);
                it.remove();
            }
        }
    }

    private void reapDeadEnemies() {
        enemies.removeIf(enemy -> {
            if (enemy.isDead()) {
                economy.earn(enemy.reward());
                return true;
            }
            return false;
        });
    }

    private void fireTowers(double deltaTime) {
        for (Tower tower : towers) {
            tower.advance(deltaTime);
            if (!tower.isReady()) {
                continue;
            }
            findTarget(tower).ifPresent(target -> shoot(tower, target));
        }
    }

    private void shoot(Tower tower, Enemy target) {
        for (int shot = 0; shot < tower.shotsPerAttack() && !target.isDead(); shot++) {
            target.takeDamage(tower.damage());
        }
        tower.onHit(target);
        tower.markFired();
        reapDeadEnemies();
    }

    private Optional<Enemy> findTarget(Tower tower) {
        List<Enemy> inRange = enemies.stream()
                .filter(e -> distance(tower, e) <= tower.range())
                .toList();
        return tower.targetingStrategy().select(tower.position(), inRange, path);
    }

    private double distance(Tower tower, Enemy enemy) {
        return tower.position().distanceTo(enemy.position(path));
    }

    private EnemyView toView(Enemy enemy) {
        Position p = enemy.position(path);
        return new EnemyView(enemy.id(), enemy.type().kind().name(), enemy.stateType().name(),
                enemy.type().color(), p.x(), p.y(), enemy.hp(), enemy.maxHp());
    }

    private final class EngineContext implements GameContext {

        @Override
        public void beginWave() {
            waveManager.startNextWave();
        }

        @Override
        public void simulate(double deltaTime) {
            GameEngine.this.simulate(deltaTime);
        }

        @Override
        public boolean isBaseDestroyed() {
            return economy.isBaseDestroyed();
        }

        @Override
        public boolean isWaveCleared() {
            return !waveManager.isSpawning() && enemies.isEmpty();
        }

        @Override
        public boolean hasMoreWaves() {
            return waveManager.hasMoreWaves();
        }

        @Override
        public void transitionTo(GameState next) {
            state = next;
        }
    }
}
