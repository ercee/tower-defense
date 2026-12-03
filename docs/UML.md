# UML Diagrams

Diagrams are written in Mermaid and render on GitHub. To get images for a report,
paste a block into <https://mermaid.live> and export PNG or SVG.

- [Class diagram (whole system)](#class-diagram)
- Sequence diagrams: [Factory Method](#1-factory-method---build-a-tower),
  [Prototype](#2-prototype---spawn-an-enemy-of-a-wave),
  [Flyweight](#3-flyweight---shared-enemy-type),
  [Decorator](#4-decorator---upgrade-a-tower),
  [State](#5-state---game-lifecycle-and-enemy-status),
  [Strategy](#6-strategy---choose-a-target)

## Class diagram

Members are limited to the ones that matter for the design. The `api` layer is
shown only as far as it touches the engine.

```mermaid
classDiagram
direction LR

class GameService
class GameEngine {
  +tick(deltaTime)
  +snapshot() GameSnapshot
  +startNextWave()
  +buildTower(type, position) Tower
  +upgradeTower(id, upgrade) Tower
  +changeStrategy(id, type)
}
class Economy {
  +spend(amount)
  +earn(amount)
  +damageBase(amount)
}
class Path
class GameMap

GameService --> GameEngine
GameService --> GameMap
GameEngine --> Economy
GameEngine --> Path
GameMap --> Path

%% ---- State (game lifecycle) ----
class GameContext {
  <<interface>>
  +beginWave()
  +simulate(deltaTime)
  +isBaseDestroyed() boolean
  +isWaveCleared() boolean
  +hasMoreWaves() boolean
  +transitionTo(next)
}
class GameState {
  <<interface>>
  +type() GameStateType
  +startNextWave(context)
  +tick(context, deltaTime)
  +allowsChanges() boolean
}
class PreparationState
class WaveActiveState
class VictoryState
class GameOverState
GameEngine --> GameState : current state
GameEngine ..> GameContext : EngineContext
GameState ..> GameContext
GameState <|.. PreparationState
GameState <|.. WaveActiveState
GameState <|.. VictoryState
GameState <|.. GameOverState

%% ---- Waves, Prototype, Flyweight ----
class WaveManager {
  +startNextWave()
  +update(deltaTime) List~Enemy~
}
class EnemyPrototype {
  <<interface>>
  +cloneWith(id, hpMultiplier) Enemy
}
class EnemyPrototypeRegistry {
  +create(kind, id, hpMultiplier) Enemy
}
class EnemyTypeRegistry {
  +get(kind) EnemyType
}
class EnemyType {
  <<record>>
  kind
  baseHp
  speed
  reward
  color
}
class Enemy {
  -id
  -hp
  -distance
  +advance(deltaTime)
  +takeDamage(amount)
  +freeze(duration)
  +poison(duration, dps)
}
GameEngine --> WaveManager
GameEngine o-- Enemy : enemies
WaveManager --> EnemyPrototypeRegistry
EnemyPrototypeRegistry --> EnemyTypeRegistry
EnemyPrototypeRegistry o-- EnemyPrototype : one template per kind
EnemyPrototype <|.. Enemy
EnemyTypeRegistry o-- EnemyType : one shared instance per kind
Enemy --> EnemyType : shared, not copied

%% ---- State (enemy status) ----
class EnemyState {
  <<interface>>
  +speedMultiplier() double
  +update(enemy, deltaTime) EnemyState
  +onFreeze(duration) EnemyState
  +onPoison(duration, dps) EnemyState
}
class NormalState
class FrozenState
class PoisonedState
class DeadState
Enemy --> EnemyState : current state
EnemyState <|.. NormalState
EnemyState <|.. FrozenState
EnemyState <|.. PoisonedState
EnemyState <|.. DeadState

%% ---- Towers: Factory Method, Decorator, Strategy ----
class Tower {
  <<interface>>
  +range() double
  +damage() double
  +shotsPerAttack() int
  +upgrades() List
  +onHit(enemy)
  +targetingStrategy() TargetingStrategy
  +setTargetingStrategy(strategy)
}
class BasicTower
class TowerDecorator {
  <<abstract>>
}
class PoisonArrowDecorator
class DoubleShotDecorator
class RangeBoostDecorator
GameEngine o-- Tower : towers
Tower <|.. BasicTower
Tower <|.. TowerDecorator
TowerDecorator --> Tower : wraps
TowerDecorator <|-- PoisonArrowDecorator
TowerDecorator <|-- DoubleShotDecorator
TowerDecorator <|-- RangeBoostDecorator

class UpgradeType {
  <<enum>>
  +applyTo(tower) Tower
}
GameEngine ..> UpgradeType
UpgradeType ..> TowerDecorator : creates

class TowerFactory {
  <<abstract>>
  +build(id, position, economy) Tower
  +cost() int
  #createTower(id, position) Tower
}
class ArcherTowerFactory
class CannonTowerFactory
class IceTowerFactory
class TowerFactories {
  +forType(type) TowerFactory
}
GameEngine ..> TowerFactories
TowerFactories o-- TowerFactory
TowerFactory <|-- ArcherTowerFactory
TowerFactory <|-- CannonTowerFactory
TowerFactory <|-- IceTowerFactory
TowerFactory ..> BasicTower : creates
TowerFactory ..> Economy : charges

class TargetingStrategy {
  <<interface>>
  +select(origin, inRange, path) Optional
}
class NearestStrategy
class LowestHpStrategy
class FastestStrategy
class HitEffect {
  <<interface>>
  +apply(enemy)
}
class FreezeEffect
BasicTower --> TargetingStrategy : current strategy
BasicTower --> HitEffect
TargetingStrategy <|.. NearestStrategy
TargetingStrategy <|.. LowestHpStrategy
TargetingStrategy <|.. FastestStrategy
HitEffect <|.. FreezeEffect
```

## Sequence diagrams

### 1. Factory Method - build a tower

`TowerFactory.build` is the creator's fixed flow (charge gold, then create). The
subclass supplies only `createTower`, the factory method.

```mermaid
sequenceDiagram
autonumber
actor C as C# client
participant TC as TowerController
participant GS as GameService
participant GE as GameEngine
participant TF as TowerFactories
participant F as ArcherTowerFactory
participant EC as Economy
participant T as BasicTower

C->>TC: POST /api/towers (type=ARCHER, x=2, y=2)
TC->>GS: buildTower(ARCHER, 2, 2)
GS->>GS: map.isBuildable(2, 2)
GS->>GE: buildTower(ARCHER, position)
GE->>GE: requireChangesAllowed, cell must be free
GE->>TF: forType(ARCHER)
TF-->>GE: ArcherTowerFactory
GE->>F: build(id, position, economy)
F->>EC: spend(50)
EC-->>F: ok (InsufficientGoldException if short)
F->>F: createTower(id, position)
F->>T: new BasicTower(ARCHER, range 3, damage 10)
T-->>F: tower
F-->>GE: Tower
GE-->>GS: tower added
GS-->>TC: GameSnapshot
TC-->>C: 201 snapshot
```

### 2. Prototype - spawn an enemy of a wave

The registry owns one template per enemy kind. Each spawn is a clone whose hit
points are scaled by the wave's multiplier.

```mermaid
sequenceDiagram
autonumber
participant GE as GameEngine
participant WM as WaveManager
participant PR as EnemyPrototypeRegistry
participant TP as Template Enemy (GOBLIN)
participant E as New Enemy

GE->>WM: update(deltaTime)
WM->>WM: next pending kind is GOBLIN, spawn timer elapsed
WM->>PR: create(GOBLIN, enemy-1, hpMultiplier 1.2)
PR->>TP: cloneWith(enemy-1, 1.2)
TP->>E: new Enemy(id, same EnemyType, maxHp x 1.2)
E-->>TP: clone
TP-->>PR: clone
PR-->>WM: clone
WM-->>GE: list of spawned enemies
GE->>GE: enemies.addAll(spawned)
```

### 3. Flyweight - shared enemy type

Intrinsic data (speed, reward, color, base hp) lives once in `EnemyType`. Each
enemy keeps only its own state (id, hp, distance, status).

```mermaid
sequenceDiagram
autonumber
participant WM as WaveManager
participant TR as EnemyTypeRegistry
participant PR as EnemyPrototypeRegistry
participant TY as EnemyType GOBLIN
participant A as Enemy enemy-1
participant B as Enemy enemy-2
participant GE as GameEngine

Note over WM,TR: Startup (createDefault)
WM->>TR: new EnemyTypeRegistry
TR->>TY: create once per kind (speed 1.0, reward 10, green)
WM->>PR: new EnemyPrototypeRegistry(types)
PR->>TR: get(GOBLIN)
TR-->>PR: the shared EnemyType
Note over PR,B: Spawning (see Prototype diagram)
PR->>A: clone keeps reference to the same EnemyType
PR->>B: clone keeps reference to the same EnemyType
Note over A,GE: During play
GE->>A: advance(deltaTime)
A->>TY: speed()
TY-->>A: 1.0 (read, never copied)
GE->>B: advance(deltaTime)
B->>TY: speed()
TY-->>B: 1.0
GE->>TY: color() when building the snapshot view
```

### 4. Decorator - upgrade a tower

The upgrade wraps the existing tower and replaces it in the engine's list under
the same id. Later shots go through the decorator, which adds its effect and
delegates the rest.

```mermaid
sequenceDiagram
autonumber
actor C as C# client
participant TC as TowerController
participant GE as GameEngine
participant EC as Economy
participant UT as UpgradeType POISON_ARROW
participant D as PoisonArrowDecorator
participant B as BasicTower
participant EN as Enemy

C->>TC: POST /api/towers/tower-1/upgrade (POISON_ARROW)
TC->>GE: upgradeTower(tower-1, POISON_ARROW)
GE->>GE: find tower, reject if upgrade already applied
GE->>EC: spend(60)
GE->>UT: applyTo(current tower)
UT->>D: new PoisonArrowDecorator(current tower)
D-->>UT: decorated tower
UT-->>GE: decorated tower
GE->>GE: towers.set(index, decorated tower)
GE-->>TC: GameSnapshot (upgrades lists POISON_ARROW)
TC-->>C: 200 snapshot

Note over GE,EN: Later, during a tick
GE->>D: damage(), shotsPerAttack()
D->>B: delegated
GE->>EN: takeDamage(damage)
GE->>D: onHit(enemy)
D->>B: onHit(enemy) (wrapped behaviour first)
D->>EN: poison(3 s, 4 dps)
```

### 5. State - game lifecycle and enemy status

One diagram for both uses of State in the project.

```mermaid
sequenceDiagram
autonumber
participant GE as GameEngine
participant WS as WaveActiveState
participant CX as GameContext
participant PS as PreparationState
participant IT as Ice tower
participant EN as Enemy
participant NS as NormalState
participant FS as FrozenState

rect rgb(235, 245, 255)
Note over GE,PS: Game lifecycle state
GE->>WS: tick(context, deltaTime)
WS->>CX: simulate(deltaTime)
WS->>CX: isBaseDestroyed()
CX-->>WS: false
WS->>CX: isWaveCleared()
CX-->>WS: true
WS->>CX: hasMoreWaves()
CX-->>WS: true
WS->>CX: transitionTo(PreparationState)
CX->>GE: state = PreparationState
Note over GE,PS: GameEngine now delegates to PreparationState (VictoryState if no waves remain, GameOverState if the base fell)
end

rect rgb(240, 255, 240)
Note over IT,FS: Enemy status state
IT->>EN: onHit by tower, FreezeEffect calls freeze(1.5)
EN->>NS: onFreeze(1.5)
NS-->>EN: new FrozenState(1.5)
Note over EN: state is now FROZEN
GE->>EN: advance(deltaTime)
EN->>FS: speedMultiplier()
FS-->>EN: 0.3 (moves slower)
EN->>FS: update(enemy, deltaTime)
FS-->>EN: FrozenState with less time left, or NormalState when it expires
end
```

### 6. Strategy - choose a target

The tower holds a strategy object. The player can swap it at runtime; the engine
only asks the tower's current strategy to pick among enemies already in range.

```mermaid
sequenceDiagram
autonumber
actor C as C# client
participant TC as TowerController
participant GE as GameEngine
participant ST as StrategyType
participant T as Tower
participant S as TargetingStrategy
participant EN as Enemy

C->>TC: PUT /api/towers/tower-1/strategy (LOWEST_HP)
TC->>GE: changeStrategy(tower-1, LOWEST_HP)
GE->>ST: LOWEST_HP.strategy()
ST-->>GE: LowestHpStrategy (shared, stateless)
GE->>T: setTargetingStrategy(LowestHpStrategy)
TC-->>C: 200 snapshot (strategy is LOWEST_HP)

Note over GE,EN: Next tick
GE->>GE: enemies within tower range
GE->>T: targetingStrategy()
T-->>GE: LowestHpStrategy
GE->>S: select(origin, inRange, path)
S->>EN: hp() of each candidate
S-->>GE: weakest enemy
GE->>EN: takeDamage(tower.damage())
```
