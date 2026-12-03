package edu.akdenizcse5051.towerdefense.api.config;

import edu.akdenizcse5051.towerdefense.core.engine.GameEngine;

/** Builds a fresh engine for a new game. */
@FunctionalInterface
public interface EngineFactory {

    GameEngine create();
}
