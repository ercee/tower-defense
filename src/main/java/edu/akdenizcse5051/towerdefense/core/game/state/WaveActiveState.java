package edu.akdenizcse5051.towerdefense.core.game.state;

/** A wave is spawning or still alive on the map. */
public final class WaveActiveState implements GameState {

    public static final WaveActiveState INSTANCE = new WaveActiveState();

    private WaveActiveState() {
    }

    @Override
    public GameStateType type() {
        return GameStateType.WAVE_ACTIVE;
    }

    @Override
    public void startNextWave(GameContext context) {
        throw new IllegalGameStateException("A wave is already in progress");
    }

    @Override
    public void tick(GameContext context, double deltaTime) {
        context.simulate(deltaTime);
        if (context.isBaseDestroyed()) {
            context.transitionTo(GameOverState.INSTANCE);
        } else if (context.isWaveCleared()) {
            context.transitionTo(context.hasMoreWaves()
                    ? PreparationState.INSTANCE
                    : VictoryState.INSTANCE);
        }
    }

    @Override
    public boolean allowsChanges() {
        return true;
    }
}
