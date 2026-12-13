# Elevator System – Requirements

What the implementation does, how each requirement is realised, and why.
In an interview, this is the "clarify requirements" step. State scope and assumptions out loud before drawing classes.

## 1. Actors
| Actor | Interaction |
|---|---|
| Passenger (outside) | Presses UP or DOWN on a floor (**hall call / external request**). |
| Passenger (inside) | Presses a floor button in the car (**internal request**). |
| Admin / setup | Configures floors and elevators before the system starts (done in `Main`). |

## 2. Functional requirements

| # | Requirement | Implemented by | Why this way |
|---|---|---|---|
| F1 | The building has **N floors** (`minFloor..maxFloor`) and **multiple elevators**. | `ElevatorController.elevators`, `minFloor`, `maxFloor` | Controller owns the fleet and the building limits. |
| F2 | A hall call carries **floor + direction (UP/DOWN)**. | `ElevatorController.requestElevator` | Direction is needed so a car heading the same way can take the passenger on the way. |
| F3 | The system **chooses which elevator** answers a hall call. | `ElevatorSelectionStrategy.select` | Policy varies (nearest, least loaded, zoned), so it is an interface. |
| F4 | Default policy: **lowest cost wins**. Cost = distance, plus a penalty if the car is moving away or in the opposite direction. | `NearestElevatorStrategy.cost` | Simple, explainable, and handles "car already passing by". |
| F5 | A passenger inside **selects a destination**. It goes to that specific car. | `Elevator.internalRequest` → `addStop` | The button is on the car itself, so no dispatch is needed. |
| F6 | Each car **keeps moving in one direction**, stopping at every requested floor on the way, and reverses only when nothing is left ahead. | `Elevator.move` (LOOK algorithm) | Minimises direction changes and waiting time versus first-come-first-served. |
| F7 | A car with no pending stops becomes **IDLE**. | `Elevator.chooseDirection` | Idle cars are cheap to dispatch. |
| F8 | A request for the **car's current floor** just opens the doors. | `Elevator.addStop` | No movement needed. |
| F9 | **Invalid requests are rejected**: floor out of range, IDLE as a hall-call direction, UP from the top floor, DOWN from the bottom floor. | `ElevatorController.requestElevator` (hall calls) and `Elevator.internalRequest` (car buttons) → `ElevatorException` | Hall-call rules (direction at the top and bottom) live in the controller. Both check the floor range; the car gets `minFloor`/`maxFloor` for that. |
| F10 | Duplicate stops are harmless. | `TreeSet` | Set semantics de-duplicate for free. |
| F11 | Print the status of all cars. | `ElevatorController.printStatus` | Simple observability for the demo. |

## 3. Non-functional requirements

| # | Requirement | How it is met |
|---|---|---|
| N1 | **Thread safety**: hall calls and movement ticks may run on different threads. | `Elevator.addStop`, `move` and getters are `synchronized`. One lock per car, so cars never block each other. |
| N2 | **Extensibility** (Open/Closed): new dispatch policies without editing the controller. | `ElevatorSelectionStrategy`. |
| N3 | **Efficiency**: finding the next stop is cheap. | `TreeSet` gives O(log n) insert and remove; the next stop in a direction is always the neighbour. |
| N4 | **Testability**: no global state, no real time. | Constructor injection (no Singleton). Time is the `move()` tick, driven by the caller, not a clock. |
| N5 | **Simplicity**: no pattern without real variation. | One Strategy. `IDLE` enum value instead of State classes. No request classes. |

## 4. Worked example (from `Main`)

E1 starts at floor 0, E2 at floor 10. Building is floors 0..10.

1. Hall call at floor 3, UP. Both cars are IDLE, so no penalty applies. E1 costs 3 and E2 costs 7. **E1 wins**.
2. E1 reaches 3. Passenger presses 8, so `upStops = {8}`.
3. While E1 is moving, another hall call at floor 5, UP. E1 is moving UP and hasn't passed 5, so it is cheap. `upStops = {5, 8}`. E1 stops at 5 **on the way**, then 8.
4. E1 is idle at 8. Passenger presses 2. 2 is below the car, so it goes to `downStops`, E1 reverses and travels down to 2.
5. Requests for floor 11, UP from floor 10, or pressing floor 99 inside the car are rejected with `ElevatorException`.

## 5. Assumptions
1. One tick = one floor of movement. Door time is ignored.
2. No capacity / weight limit.
3. All elevators serve all floors.
4. Hall calls are assigned to a car immediately and permanently (no re-assignment).
5. Floors and elevators are configured once at startup.
6. Single JVM and in-memory state.

## 6. Out of scope (and how it would be added)

| Not implemented | Natural extension |
|---|---|
| Capacity / overload | `load` and `capacity` on `Elevator`; strategy skips full cars |
| Door open / close, hold-door | `DOOR_OPEN` state (State pattern) |
| Out-of-service / maintenance | `inService` flag, filtered in the strategy |
| Fire mode / priority floors | Override mode in the controller that clears queues and sends cars to the ground floor |
| Express or zoned elevators (some skip floors) | Per-car `servedFloors`; strategy filters on it |
| Destination dispatch | New request type and a grouping strategy |
| Floor displays and announcements | Observer on `Elevator` |
| Re-assigning a hall call to a faster car | Controller keeps unserved hall calls and re-runs the strategy |
| Real threads per car | Each `Elevator` runs `move()` in its own loop / scheduled executor |

## 7. Likely interview follow-ups
- *Why LOOK instead of FCFS?* FCFS zig-zags (3 → 9 → 4 → 8). LOOK serves 3, 4, 8, 9 in one sweep. LOOK, not full SCAN, because the car reverses at the last request, not at the top floor.
- *Why two `TreeSet`s and not one queue?* The next stop depends on direction. Up: the smallest floor above. Down: the largest floor below. Sorted sets make that trivial.
- *What if a request arrives for a floor the car just passed?* It lands in the opposite set (relative to the car's position) and is served after the car reverses.
- *How do you pick the best elevator?* Cost function: distance plus a penalty for cars heading away. Mention alternatives: least loaded, zoning, destination dispatch.
- *Where is the state machine?* `Direction` (UP / DOWN / IDLE). If doors, overload or maintenance are added, promote to a State pattern.
- *Thread safety?* Per-car `synchronized`. Dispatch reads car state without a global lock, so two near-simultaneous calls could pick the same car. That is acceptable (the car just gets two stops). Strictly consistent dispatch would need a controller-level lock.
- *How would you scale to a 100-floor building?* Zone the cars (low / mid / high rise) via `servedFloors`, plus destination dispatch.
- *What happens when an elevator breaks?* Mark it out of service, redistribute its pending hall calls through the strategy.
