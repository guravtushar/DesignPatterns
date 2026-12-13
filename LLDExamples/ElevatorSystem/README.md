# Elevator System – LLD

## Requirements
Full detail: [REQUIREMENTS.md](REQUIREMENTS.md)

- A building with N floors and several elevators.
- Two request types: **hall call** (floor + UP/DOWN) and **car button** (destination floor).
- A dispatcher picks which elevator answers a hall call.
- Each elevator serves stops efficiently (no zig-zagging) and goes idle when done.
- Invalid requests are rejected (bad floor, UP from the top floor).

## UML
See [UML.md](UML.md) for the class diagram, or open [uml.svg](uml.svg) directly.

## Package layout
| Package | Contents |
|---|---|
| `model` | Elevator, Direction |
| `service` | ElevatorController (hall-call dispatcher) |
| `strategy` | ElevatorSelectionStrategy + NearestElevatorStrategy |
| `exception` | ElevatorException |

## Run
```
javac -d out $(find ElevatorSystem -name "*.java")
java -cp out ElevatorSystem.Main
```

## Design decisions (good interview talking points)
| Decision | Why |
|---|---|
| **LOOK (elevator) algorithm** inside `Elevator` | The classic answer to "how does one car decide where to go?". Go one way, serve every stop on the way, reverse only when nothing is left ahead. Beats FCFS, which zig-zags. |
| **Two `TreeSet`s (`upStops`, `downStops`)** | Sorted + de-duplicated for free. A stop is filed by where it is *relative to the car at request time*: above → up set, below → down set. |
| **Strategy for car selection** | The one real variation point (nearest, least loaded, zoned, destination dispatch). New policy = new class, no change to the controller. |
| **Cost = distance, + penalty if heading away** | A car that is idle or already moving toward the caller (same direction, not yet passed) is cheap. One that must finish its trip and return is penalised. |
| **`Direction.IDLE` instead of State classes** | There is no behaviour that differs per state beyond "which way to move", so an enum suffices. State pattern is the follow-up if doors, maintenance, overload are added. |
| **No Singleton** | Hidden global state; can't test or run two buildings. Dependencies are constructor-injected. |
| **Simulation tick (`Main` loops over the cars calling `Elevator.move()`), no threads** | The controller only dispatches; it does not drive time. Deterministic and testable. In production each car would run its own loop thread or be driven by a scheduler. |
| **`synchronized` on `Elevator`** | Hall calls and ticks can race on the stop sets. One lock per car, so cars never block each other. |
| **Request type lives with its receiver** | Hall calls (outside) go to the controller because someone must pick a car. Car buttons (inside) go straight to `Elevator.internalRequest`, like a real panel, so the controller needs no id lookup. |
| **`internalRequest` reuses `addStop`** | Both only add a floor to the car's stops. They differ in *who* calls them, not in how they work. `internalRequest` adds range validation first. |
| **Range validated in both places** | Controller checks hall calls (and "UP from top floor"). `Elevator` gets `minFloor`/`maxFloor` so a bad button press is rejected too. |
| **Fleet and strategy are constructor arguments** | The controller is fully configured the moment it exists and never changes afterwards, so its fields are `final` and there is nothing to synchronize. |
| **Exceptions instead of `null` + `println`** | Callers can handle bad input properly. |

## Known simplifications / follow-ups if asked
- **Weight / capacity limit**: add `capacity` + `load`; skip stops when full; strategy ignores full cars.
- **Door open/close timing**: add a `DOOR_OPEN` state (State pattern); a tick would spend time at a stop.
- **Maintenance / out-of-service**: an `inService` flag the strategy filters on.
- **Hall call direction is not tracked once assigned**: a car reaching floor 3 going DOWN would pick up a passenger who pressed UP. Fix: store `(floor, direction)` stops, or keep separate up/down hall-call sets.
- **Priority floors** (fire mode, VIP): a priority queue or an override mode in the controller.
- **Peak-hour tuning**: a different strategy (e.g. park idle cars at lobby in the morning).
- **Destination dispatch** (passenger keys destination in the hall): new request type and a grouping strategy.
- **Observer** for floor displays / "arriving" announcements.
