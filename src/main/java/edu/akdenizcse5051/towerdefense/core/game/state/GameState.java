package edu.akdenizcse5051.towerdefense.core.game.state;

/** State: the game lifecycle phase and what it allows. */
public interface GameState {

    GameStateType type();

    void startNextWave(GameContext context);

    void tick(GameContext context, double deltaTime);

    /** Whether towers may be built or retargeted. */
    boolean allowsChanges();
}
