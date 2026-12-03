# Tower Defense: Core Game Engine

Java core engine of a 2D tower defense game, built for the CSE5051 Design Patterns
term project. It simulates the whole game (map, waves, enemies, towers, economy)
and exposes it as a local REST/JSON service. A separate C# client draws the game
and sends player actions.

- API contract: [docs/API.md](docs/API.md)
- Stack: Java 17, Spring Boot 3.5, Maven, JUnit 5

## Requirements

- JDK 17 or newer
- Maven 3.9+

## Build, test, run

```bash
mvn verify            # compile and run all tests
mvn spring-boot:run   # start the server on http://localhost:8080
```

Then call `POST /api/game/init` to start a game (see [docs/API.md](docs/API.md)).
The port is set in `src/main/resources/application.properties`.

### Swagger UI and OpenAPI

With the server running, open <http://localhost:8080/swagger-ui.html> to read the
API and try every endpoint from the browser. The raw OpenAPI document is served at
`/v3/api-docs`; a saved copy is in [docs/openapi.json](docs/openapi.json), which the
C# side can feed to a client generator.

### Postman collection

[docs/postman/tower-defense.postman_collection.json](docs/postman/tower-defense.postman_collection.json)
walks through the whole game step by step (import it in Postman, server running):
a full winning game (folders 00-06), error cases (07) and a game over (08). Every
request has tests that state what should be true afterwards. Use the Collection
Runner for automatic runs, or send requests by hand; for the "Run wave N to the
end" requests keep pressing Send until `gameState` leaves `WAVE_ACTIVE`.

### Terminal UI

A small text client for trying the game without the real UI. Start the server as
above, then in a second terminal:

```bash
mvn -q compile exec:java
```

Type `h` for the command list. Example session: `b a 2 2` (build an archer),
`w` (start wave), `r 10` (run 10 seconds in real time). `m` is a read-only monitor
that redraws `GET /api/game/state` twice a second until Enter (or for `m <seconds>`).

For a second terminal that only watches, with no input and no time limit (stop with
Ctrl-C), start the client in watch mode. It never resets or changes the game, so it
is handy while another client, Postman or curl drives it:

```bash
mvn -q compile exec:java -Dexec.args="--watch"
```

The client only uses the public
REST API, so it doubles as a check of the contract. The graded game UI is the
separate C# client.

`.mvn/maven.config` points Maven at `.mvn/settings.xml`, which uses Maven Central
only. Delete both files if you prefer your own Maven settings.

## Design

The `core` package knows nothing about HTTP or Spring, so the whole game logic is
unit-tested without a server. The `api` package is a thin Spring layer on top.

```
edu.akdenizcse5051.towerdefense
├── core
│   ├── engine/        GameEngine (tick loop), Economy
│   ├── model/         Path, GameMap, snapshot and view records
│   ├── enemy/         Enemy
│   │   ├── flyweight/ EnemyType, EnemyTypeRegistry
│   │   ├── prototype/ EnemyPrototype, EnemyPrototypeRegistry
│   │   └── state/     Normal, Frozen, Poisoned, Dead
│   ├── wave/          WaveManager, WaveDefinition
│   ├── tower/         Tower, BasicTower
│   │   ├── factory/   TowerFactory + Archer, Cannon, Ice factories
│   │   ├── strategy/  Nearest, LowestHp, Fastest
│   │   ├── decorator/ Poison arrow, Double shot, Range boost
│   │   └── effect/    HitEffect, FreezeEffect
│   └── game/state/    Preparation, WaveActive, Victory, GameOver
├── cli/               TerminalClient, GameClient, BoardRenderer (text UI)
└── api
    ├── controller/    GameController, WaveController, TowerController
    ├── dto/           request and response records
    ├── config/        GameConfig (map, starting resources)
    ├── error/         ApiExceptionHandler (domain errors to HTTP status)
    └── GameService    serializes access to the one running game
```

### Patterns

| Pattern | Category | Problem it solves | Where |
|---|---|---|---|
| Factory Method | Creational | Building towers (cost and stats per type) without the game loop knowing concrete types | `tower/factory` |
| Prototype | Creational | Producing each wave's enemies as scaled clones of one template per kind | `enemy/prototype`, `wave` |
| Flyweight | Structural | Sharing speed, reward and color across dozens of enemies of one kind | `enemy/flyweight` |
| Decorator | Structural | Stacking runtime tower upgrades without a subclass per combination | `tower/decorator` |
| State | Behavioral | Enemy behavior (normal, frozen, poisoned, dead) and the game lifecycle | `enemy/state`, `game/state` |
| Strategy | Behavioral | Choosing a tower's target with an algorithm that can change at runtime | `tower/strategy` |

Full documentation: [docs/DESIGN.md](docs/DESIGN.md) (summary, pattern mapping,
trade-off analysis, AI usage) and [docs/UML.md](docs/UML.md) (class diagram and one
sequence diagram per pattern).

## Scope

One fixed map, three tower types, three enemy types and five waves. There is no
pathfinding, sound or animation: those are out of scope for this term project.
