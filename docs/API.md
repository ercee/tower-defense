# Game Engine API (v2.0)

Base URL: `http://localhost:8080`. All bodies are JSON (`Content-Type: application/json`).
The server keeps exactly one game in memory. The client drives time by calling `tick`.

Interactive docs: <http://localhost:8080/swagger-ui.html>. Machine-readable spec:
`/v3/api-docs` (saved copy: [openapi.json](openapi.json)).

Every mutating call except `init` returns the full **snapshot** (see below), so a
client only needs one rendering path. `GET /api/game/state` returns the same
snapshot without changing anything, and `GET /api/game/info` returns the map and
headline numbers in the `init` format, so monitors and clients that attach later
need neither a reset nor a tick.

## Endpoints

| Method | Path | Body | Success |
|---|---|---|---|
| POST | `/api/game/init` | none | 200, init response |
| GET | `/api/game/info` | none | 200, init response (read-only, does not reset the game) |
| GET | `/api/game/state` | none | 200, snapshot (read-only, time does not advance) |
| POST | `/api/game/tick` | `{ "deltaTime": 0.1 }` | 200, snapshot |
| POST | `/api/waves/next` | none | 200, snapshot |
| POST | `/api/towers` | `{ "type": "ARCHER", "x": 2, "y": 2 }` | 201, snapshot |
| POST | `/api/towers/{towerId}/upgrade` | `{ "upgradeType": "RANGE_BOOST" }` | 200, snapshot |
| PUT | `/api/towers/{towerId}/strategy` | `{ "strategy": "NEAREST" }` | 200, snapshot |

### Init response

```json
{
  "gridWidth": 12, "gridHeight": 8,
  "waypoints": [{"x":0.0,"y":3.0},{"x":3.0,"y":3.0},{"x":3.0,"y":6.0},
                {"x":8.0,"y":6.0},{"x":8.0,"y":1.0},{"x":11.0,"y":1.0}],
  "gold": 200, "baseHealth": 10,
  "currentWave": 0, "totalWaves": 5,
  "gameState": "PREPARATION"
}
```

`init` resets everything, so call it when the client starts or restarts a game.
Enemies walk along the waypoints in order; the base is at the last waypoint.

### Snapshot

```json
{
  "towers": [{"id":"tower-1","type":"ARCHER","x":2.0,"y":2.0,"range":3.0,
              "strategy":"LOWEST_HP","upgrades":["POISON_ARROW"]}],
  "enemies": [{"id":"enemy-1","type":"GOBLIN","state":"POISONED","color":"#4CAF50",
               "x":0.5,"y":3.0,"hp":20.0,"maxHp":30.0}],
  "projectiles": [],
  "gold": 90, "baseHealth": 10,
  "waveNumber": 1, "gameState": "WAVE_ACTIVE"
}
```

- Coordinates are in grid units. A tower at `(x, y)` sits on that cell; enemy
  positions are fractional points on the path. `range` is in grid units.
- `color` is a ready-to-use hex string per enemy type.
- `projectiles` is always empty: shots hit instantly. The field exists so the
  contract does not change if projectiles are added later.
- `upgrades` lists applied upgrades, oldest first. `range` already includes upgrades.

## Enumerations

| Field | Values |
|---|---|
| tower `type` | `ARCHER`, `CANNON`, `ICE` |
| `upgradeType` | `POISON_ARROW`, `DOUBLE_SHOT`, `RANGE_BOOST` |
| `strategy` | `NEAREST`, `LOWEST_HP`, `FASTEST` |
| enemy `type` | `GOBLIN`, `ARMORED`, `BOSS` |
| enemy `state` | `NORMAL`, `FROZEN`, `POISONED`, `DEAD` |
| `gameState` | `PREPARATION`, `WAVE_ACTIVE`, `VICTORY`, `GAME_OVER` |

## Prices and stats

| Tower | Cost | Range | Damage | Reload (s) | Special |
|---|---|---|---|---|---|
| ARCHER | 50 | 3 | 10 | 0.5 | none |
| CANNON | 100 | 2.5 | 40 | 2 | none |
| ICE | 75 | 2.5 | 5 | 1 | freezes the target for 1.5 s |

| Upgrade | Cost | Effect |
|---|---|---|
| POISON_ARROW | 60 | hits poison for 3 s (4 damage per second) |
| DOUBLE_SHOT | 80 | two hits per attack |
| RANGE_BOOST | 40 | range +1 |

Each upgrade can be applied once per tower. Enemies killed give their reward in gold.
A frozen enemy moves at 30% speed and is immune to poison; a dead enemy is removed
on the same tick.

## Game flow

```
PREPARATION --POST /waves/next--> WAVE_ACTIVE --wave cleared--> PREPARATION
                                       |                          (more waves)
                                       +--last wave cleared--> VICTORY
          any state --base health 0--> GAME_OVER
```

- The simulation advances only through `tick`; there is no background timer.
  A client typically ticks every 50-100 ms with `deltaTime` in seconds.
- Towers can be built and upgraded in `PREPARATION` and `WAVE_ACTIVE`.
- In `VICTORY` and `GAME_OVER` the simulation is frozen and every action returns 409.
  Call `init` to start over.
- Each enemy that reaches the base costs 1 base health.

## Errors

Body is always `{ "error": "message" }`.

| Status | When |
|---|---|
| 400 | missing or malformed body, unknown enum value, `deltaTime <= 0`, cell off the grid or on the path |
| 404 | unknown `towerId` |
| 409 | not enough gold, cell already has a tower, upgrade already applied, `waves/next` while a wave is active, any action after `VICTORY` or `GAME_OVER` |

## Quick try

```bash
curl -X POST localhost:8080/api/game/init
curl -X POST localhost:8080/api/towers -H 'Content-Type: application/json' \
     -d '{"type":"ARCHER","x":2,"y":2}'
curl -X POST localhost:8080/api/waves/next
curl -X POST localhost:8080/api/game/tick -H 'Content-Type: application/json' \
     -d '{"deltaTime":0.5}'
```
