# Design Documentation

CSE5051 Design Patterns term project: 2D Tower Defense.
Diagrams are in [UML.md](UML.md); the HTTP contract is in [API.md](API.md).

## 1. Project summary

The game is split into two loosely coupled programs that talk over local REST/JSON:

| Part | Responsibility | Language |
|---|---|---|
| Core game engine (this repository) | All game rules and state: map, waves, enemies, towers, economy, game lifecycle. Serves `http://localhost:8080`. | Java 17, Spring Boot |
| UI and input client | Draws each snapshot, sends player actions, polls `tick`. | C# (separate repository) |

The client drives time: it calls `POST /api/game/tick` with a `deltaTime` and receives
the new snapshot. There is no real-time synchronisation, which keeps the two
programs independent and the engine fully testable on its own.

Scope is one vertical slice: a fixed map and path, 3 tower types, 3 enemy types,
5 waves, 3 tower upgrades, 3 targeting strategies.

### Architecture

```
C# client  --HTTP/JSON-->  api (controllers, DTOs, GameService)  -->  core (engine)
```

- `core` has no dependency on Spring or HTTP. It is plain Java and is unit-tested
  directly.
- `api` is a thin layer: controllers validate input, `GameService` serialises
  access to the single running game, `ApiExceptionHandler` maps domain errors to
  400, 404 and 409.
- `cli` is a small text client used for development and demos (not part of the
  graded UI).

## 2. Pattern mapping

Six patterns from three categories (Creational, Structural, Behavioral).

| Pattern | Category | Problem it solves | Participant roles | Classes in the project |
|---|---|---|---|---|
| Factory Method | Creational | Build towers with per-type cost and stats, charging gold in one place, without the engine knowing concrete types | **Creator**: `TowerFactory`<br>**ConcreteCreators**: `ArcherTowerFactory`, `CannonTowerFactory`, `IceTowerFactory`<br>**Product**: `Tower`<br>**ConcreteProduct**: `BasicTower`<br>**Client**: `GameEngine` (via `TowerFactories`) | `core/tower/factory/*`, `core/tower/Tower`, `BasicTower` |
| Prototype | Creational | Produce each wave's enemies as scaled copies of one template per kind | **Prototype**: `EnemyPrototype`<br>**ConcretePrototype**: `Enemy`<br>**Client/registry**: `EnemyPrototypeRegistry`, used by `WaveManager` | `core/enemy/prototype/*`, `core/enemy/Enemy`, `core/wave/WaveManager` |
| Flyweight | Structural | Share the data that is identical for all enemies of a kind instead of repeating it per enemy | **Flyweight**: `EnemyType` (immutable record)<br>**FlyweightFactory**: `EnemyTypeRegistry`<br>**Context (extrinsic state)**: `Enemy` (id, hp, distance, status)<br>**Client**: `EnemyPrototypeRegistry` | `core/enemy/flyweight/*`, `core/enemy/Enemy` |
| Decorator | Structural | Stack runtime upgrades on a tower without a subclass for every combination | **Component**: `Tower`<br>**ConcreteComponent**: `BasicTower`<br>**Decorator**: `TowerDecorator`<br>**ConcreteDecorators**: `PoisonArrowDecorator`, `DoubleShotDecorator`, `RangeBoostDecorator`<br>**Client**: `GameEngine.upgradeTower` via `UpgradeType` | `core/tower/decorator/*` |
| State | Behavioral | (a) Enemy behaviour that changes with status; (b) what the game allows in each lifecycle phase | **Context**: `Enemy`; `GameEngine` (through `GameContext`)<br>**State**: `EnemyState`; `GameState`<br>**ConcreteStates**: `NormalState`, `FrozenState`, `PoisonedState`, `DeadState`; `PreparationState`, `WaveActiveState`, `VictoryState`, `GameOverState` | `core/enemy/state/*`, `core/game/state/*` |
| Strategy | Behavioral | Let a tower's target-selection rule be swapped at runtime | **Strategy**: `TargetingStrategy`<br>**ConcreteStrategies**: `NearestStrategy`, `LowestHpStrategy`, `FastestStrategy`<br>**Context**: `Tower` (`BasicTower`)<br>**Client**: `GameEngine` | `core/tower/strategy/*` |

How they fit together: Prototype creates an enemy that points at a shared
Flyweight; State changes how that enemy behaves; Factory Method creates the tower
that shoots it; a Decorator can wrap that tower; its Strategy picks the target.

## 3. Trade-off analysis

### 3.1 Factory Method (towers)

- **Problem.** The engine must create three kinds of tower with different cost
  and stats, and the "pay then build" rule must not be repeated or skipped.
- **Alternatives.** (a) A `switch` on the type inside the engine. (b) A static
  factory method with a switch. (c) Abstract Factory. (d) A data table of stats
  passed to one constructor.
- **Why this one.** `TowerFactory.build` is a final template: it charges gold and
  then calls the abstract `createTower`. The rule lives in one place, and a new
  tower type is a new subclass plus one registry line, with no change to the engine
  (open/closed). Abstract Factory was rejected because there is only one product
  family; there is nothing to keep consistent across families.
- **Cost.** Four classes for what is currently mostly different numbers. All three
  products are the same class (`BasicTower`); the ice tower differs only by a
  `FreezeEffect`. A pure data table (option d) would be shorter. The pattern pays
  off if towers later get genuinely different behaviour or construction.

### 3.2 Prototype (wave enemies)

- **Problem.** Every wave needs many enemies of a few kinds, tougher in later waves.
- **Alternatives.** (a) `new Enemy(...)` with all stats at every spawn. (b) One
  factory per kind. (c) `Object.clone()` / `Cloneable`. (d) A copy constructor.
- **Why this one.** A template per kind is configured once; spawning is
  `cloneWith(id, hpMultiplier)`, which is exactly the wave-difficulty knob and keeps
  `WaveManager` free of stat details. A custom `cloneWith` was chosen over
  `Cloneable` because `clone()` is awkward (checked exception, no parameters,
  shallow by default) and we need to pass the multiplier.
- **Cost.** A registry of templates that must stay consistent with the type
  registry. The copy is shallow, which is safe here only because the shared part is
  immutable and the rest is primitives. A copy constructor (d) would be nearly
  equivalent; Prototype is justified mainly by the registry and by creating a
  correctly typed copy through an interface.

### 3.3 Flyweight (enemy types)

- **Problem.** Many enemies of the same kind carry identical data: base hp, speed,
  reward, color.
- **Alternatives.** (a) Copy every field into each `Enemy`. (b) An enum with
  fields. (c) Static constants.
- **Why this one.** `EnemyType` is an immutable record held once per kind in
  `EnemyTypeRegistry`; enemies keep only their own state. Balancing a kind is a
  one-line change, and the intrinsic/extrinsic split is explicit.
- **Cost.** An extra indirection (`enemy.type().speed()`). Be honest about the
  benefit: with a few dozen enemies the memory saving is negligible. The real gain
  is a single source of truth for each kind and a clear model, not performance. An
  enum (b) would also work; the registry was preferred so that types are data that
  can be loaded or changed without touching code. The shared object must stay
  immutable, otherwise one enemy could change all of them.

### 3.4 Decorator (tower upgrades)

- **Problem.** Three upgrades can be combined freely on three tower types.
- **Alternatives.** (a) A subclass per combination: 3 upgrades give 8 combinations,
  times 3 tower types, so up to 24 classes. (b) Boolean flags or an upgrade list
  inside `BasicTower` with `if` chains. (c) Composition of behaviour objects.
- **Why this one.** Each upgrade is one small class that wraps a `Tower` and
  changes one thing (`range`, `shotsPerAttack`, `onHit`). Combinations come for
  free, and upgrades apply at runtime to a tower that already exists.
- **Cost.** `TowerDecorator` forwards every `Tower` method, which is boilerplate.
  The engine must replace the tower in its list (the id is preserved by delegation).
  Adding `shotsPerAttack` required widening the `Tower` interface so a decorator
  could change shooting. Order can matter, and "each upgrade once per tower" is
  enforced by the engine through `upgrades()`, not by the decorators. Flags (b)
  would be simpler for three upgrades; Decorator is chosen because the set of
  upgrades is expected to grow.

### 3.5 State (enemy status and game lifecycle)

- **Problem.** Enemy speed and reactions depend on status (normal, frozen,
  poisoned, dead); the game allows different actions in each phase (for example no
  new wave while one is active, nothing after game over).
- **Alternatives.** (a) An enum plus `switch` or `if` chains in `Enemy` and
  `GameEngine`. (b) Boolean flags such as `frozen` and `poisoned`.
- **Why this one.** Each state owns its behaviour and its transitions. For example
  `FrozenState` ignores poison, `DeadState` ignores everything, and
  `WaveActiveState` rejects `startNextWave`. Flags would allow impossible
  combinations (frozen and poisoned and dead) and scatter the rules. Game states
  talk to the engine only through the small `GameContext` interface, so they cannot
  reach into engine internals.
- **Cost.** Eight small state classes plus three interfaces (`EnemyState`, `GameState`, `GameContext`). Timed states are
  immutable, so a new object is created on each tick while an effect is active.
  Transition rules are spread across the state classes, so reading the full rule
  set means opening several files. With only these few rules, an enum and a switch
  would have been shorter.

### 3.6 Strategy (targeting)

- **Problem.** Towers must choose among enemies in range by different rules that
  the player can change during play.
- **Alternatives.** (a) A `switch` on a strategy enum in the engine. (b) A
  `Comparator<Enemy>` or lambdas. (c) Subclassing towers per targeting rule.
- **Why this one.** Each rule is a small class behind `TargetingStrategy`;
  replacing it is one call and adding a rule does not touch the engine. Subclassing
  towers (c) would multiply with the tower types and upgrades. The strategies are
  stateless, so one shared instance per rule is safe (held by `StrategyType`).
- **Cost.** Three tiny classes. Java lambdas (b) could express the same thing in
  fewer lines; explicit classes were chosen to keep the pattern visible and to carry
  a `type()` for the API. The interface takes `Path` because positions are derived
  from it, which leaks a little geometry into the strategy signature.

## 4. SOLID and code quality notes

- **Single responsibility.** Engine loop, economy, wave spawning, targeting and HTTP
  mapping each live in their own class or package.
- **Open/closed.** New tower type: add a factory. New upgrade: add a decorator and
  an `UpgradeType` entry. New targeting rule: add a strategy. New enemy kind: add
  an `EnemyKind` and a type entry.
- **Liskov.** Any `Tower` (basic or decorated) can be used by the engine unchanged.
- **Interface segregation.** `GameState` objects see only `GameContext`, not the
  whole engine.
- **Dependency inversion.** The engine depends on interfaces (`Tower`,
  `TargetingStrategy`, `GameState`). Spring appears only in `api`.
- **Known compromises.** `GameEngine` is the largest class and still orchestrates
  towers, enemies and waves. Placement rules (grid and path) live in `GameMap`,
  which the service layer calls before the engine, rather than inside the engine.

## 5. Testing

JUnit 5 tests run without a server for everything in `core` (103 tests at the time
of writing, `mvn verify`). They cover each pattern's behaviour (for example clones
share one `EnemyType`, decorators keep the wrapped tower's strategy and effects,
state transitions end in `VICTORY` and `GAME_OVER`). `GameApiTest` checks the six
endpoints and their status codes against the running application context.
[docs/postman](postman/tower-defense.postman_collection.json) plays a full winning
game, the error cases and a game over step by step.

## 6. AI usage declaration

<!-- Authors: confirm and adapt this section before submission. -->

| Tool | Used for |
|---|---|
| Claude Code (Anthropic, Claude Sonnet 5.5) | Proposing the package structure and pattern placement; generating first drafts of the Java engine, unit tests, API layer, terminal client and Postman collection; drafting this documentation and the UML diagrams |

The authors chose the architecture, scope, patterns and API contract, reviewed
and ran all generated code and tests, and are responsible for every line. The C#
client is written separately by the second team member.
