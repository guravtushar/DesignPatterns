# Elevator System - UML Class Diagram

The diagram is [uml.svg](uml.svg), hand-laid-out so lines don't cross. Open it directly, or open [uml.html](uml.html) in a browser.

![Elevator system class diagram](uml.svg)

## How to read it
| Notation | Meaning |
|---|---|
| Filled diamond | Composition: the controller owns its elevators (`1..*`). |
| Open arrow | Association: "uses" or "knows about". |
| Dashed open arrow | Dependency: the strategy only *reads* elevator state. |
| Dashed line, hollow triangle | Implements an interface. |
| Yellow notes | Interview talking points (numbered, explained below). |
| Colours | Blue = classes, orange = interface, grey = enum, green = strategy implementation. |

## Layers
- **Entry points**: `ElevatorController` receives hall calls; each `Elevator` receives its own car-button presses.
- **Domain**: `Elevator` (owns its own stop queues and movement), `Direction`.
- **Variation point** (Strategy): `ElevatorSelectionStrategy`, implemented by `NearestElevatorStrategy`.

## The numbered notes
1. **Hall-call dispatcher.** The controller validates hall calls and asks the strategy for a car. Car buttons skip it: `Elevator.internalRequest` validates the floor and reuses `addStop`.
2. **LOOK / SCAN.** The core algorithm. Two `TreeSet`s (`upStops`, `downStops`) per car.
3. **`IDLE` is the state.** `Direction` is enough; a State-pattern class per state would be over-engineering here.
4. **Strategy.** The one real variation point: which car answers a hall call.

## Sequence: hall call, then destination
```
Passenger -> Controller.requestElevator(3, UP)
             Controller -> Strategy.select(elevators, 3, UP)   // lowest cost wins
             Controller -> Elevator.addStop(3)
... driver loop, every tick -> Elevator.move()  (move 1 floor, stop if floor in set)
Passenger (inside) -> Elevator.internalRequest(8)     // validates range
             Elevator -> addStop(8)
```
