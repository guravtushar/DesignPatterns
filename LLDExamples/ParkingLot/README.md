# Parking Lot – LLD

## Requirements
Full detail: [REQUIREMENTS.md](REQUIREMENTS.md)

- Multiple floors; each spot is typed (BIKE / CAR / TRUCK).
- Entry gate issues a ticket; exit gate calculates the fee, takes payment, frees the spot.
- Pricing and payment are swappable.
- Two vehicles must never get the same spot (thread-safe allocation).

## UML

See [UML.md](UML.md) for the class diagram, or open [uml.svg](uml.svg) directly.

## Package layout
| Package | Contents |
|---|---|
| `model` | Vehicle, Ticket, ParkingSpot, ParkingFloor, enums |
| `service` | ParkingLotService (orchestrator), EntryGate, ExitGate |
| `pricing` | PricingStrategy + FlatRate / PeakHour |
| `payment` | PaymentStrategy + Cash / Upi / Card, PaymentService |
| `exception` | ParkingException |

## Run
```
javac -d out $(find ParkingLot -name "*.java")
java -cp out ParkingLot.Main
```

## Design decisions (good interview talking points)
| Decision | Why |
|---|---|
| **Strategy** for pricing & payment | Real variation points; add a new rate or payment method without touching `ParkingLotService` (Open/Closed). |
| **No Singleton** | Hidden global state, hard to test, can't run two lots. Dependencies are constructor-injected instead. |
| **No Car/Bike/Truck subclasses, no VehicleFactory** | They had no behaviour of their own, so an enum field is enough. Subclasses only pay off when behaviour differs. |
| **No factories for strategies** | An `EnumMap` in `PaymentService` does the same job with less code. |
| **`AtomicBoolean.compareAndSet` on the spot** | Lock-free, so two threads can't take the same spot. `ConcurrentHashMap.remove` guards double-exit. |
| **Ticket holds the spot/floor object** | Avoids ID lookups at exit time. Ticket is immutable. |
| **Exceptions instead of `null` + `println`** | Callers can handle "no spot" and "bad ticket" properly. |
| **Time passed in as a parameter** | Pricing is deterministic and testable (could be replaced by an injected `Clock`). |

## Known simplifications / follow-ups if asked
- Spot selection is first-fit; a `SpotAllocationStrategy` (nearest to entry, lowest floor) would be the next extension point.
- A bike could take a larger spot when bike spots are full (fallback rules).
- No duplicate-vehicle check (same plate parked twice).
- Payment is simulated; a real flow would keep the ticket `PENDING` and handle gateway retries.
- `ParkingFloor.addSpot` / `ParkingLotService.addFloor` are setup-time only, not thread-safe.
