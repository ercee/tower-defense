package edu.akdenizcse5051.towerdefense.core.game.state;

/** Terminal: the base was destroyed. */
public final class GameOverState implements GameState {

    public static final GameOverState INSTANCE = new GameOverState();

    private GameOverState() {
    }

    @Override
    public GameStateType type() {
        return GameStateType.GAME_OVER;
    }

    @Override
    public void startNextWave(GameContext context) {
        throw new IllegalGameStateException("The game is over");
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
