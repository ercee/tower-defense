package edu.akdenizcse5051.towerdefense.core.game.state;

/** Terminal: every wave was cleared. */
public final class VictoryState implements GameState {

    public static final VictoryState INSTANCE = new VictoryState();

    private VictoryState() {
    }

    @Override
    public GameStateType type() {
        return GameStateType.VICTORY;
    }

    @Override
    public void startNextWave(GameContext context) {
        throw new IllegalGameStateException("All waves are cleared");
    }

    @Override
    public void tick(GameContext context, double deltaTime) {
        // Simulation is frozen once the game is decided.
    }

    @Override
    public boolean allowsChanges() {
        return false;
    }
}
