package edu.akdenizcse5051.towerdefense.core.game.state;

/** Between waves: the player builds and may start the next wave. */
public final class PreparationState implements GameState {

    public static final PreparationState INSTANCE = new PreparationState();

    private PreparationState() {
    }

    @Override
    public GameStateType type() {
        return GameStateType.PREPARATION;
    }

    @Override
    public void startNextWave(GameContext context) {
        context.beginWave();
        context.transitionTo(WaveActiveState.INSTANCE);
    }

    @Override
    public void tick(GameContext context, double deltaTime) {
        context.simulate(deltaTime);
        if (context.isBaseDestroyed()) {
            context.transitionTo(GameOverState.INSTANCE);
        }
    }

    @Override
    public boolean allowsChanges() {
        return true;
    }
}
