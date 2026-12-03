package edu.akdenizcse5051.towerdefense.core.game.state;

/** What a game state may ask of the engine, without seeing its internals. */
public interface GameContext {

    void beginWave();

    void simulate(double deltaTime);

    boolean isBaseDestroyed();

    boolean isWaveCleared();

    boolean hasMoreWaves();

    void transitionTo(GameState next);
}
