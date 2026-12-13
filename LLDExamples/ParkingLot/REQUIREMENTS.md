# Parking Lot – Requirements

What the implementation does, how each requirement is realised, and why.
In an interview, this is the "clarify requirements" step. State scope and assumptions out loud before drawing classes.

## 1. Actors
| Actor | Interaction |
|---|---|
| Driver | Arrives at an entry gate, receives a ticket; later presents the ticket at an exit gate and pays. |
| Admin / setup | Configures floors and spots before the lot opens (done in code in `Main`). |

## 2. Functional requirements

| # | Requirement | Implemented by | Why this way |
|---|---|---|---|
| F1 | The lot has **multiple floors**, each with many spots. | `ParkingLotService.floors`, `ParkingFloor.spots` | Floor is its own class because spot search is per floor. |
| F2 | Each spot has a **fixed type** (BIKE / CAR / TRUCK) and only accepts that vehicle type. | `ParkingSpot.type`, `ParkingFloor.reserveSpot(type)` | Exact-match keeps allocation simple. Fallback rules are listed as an extension. |
| F3 | A vehicle **entering** is assigned the first free spot of its type (scanning floors in order). | `EntryGate.enter` → `ParkingLotService.park` | First-fit is the simplest correct policy. |
| F4 | Entry **issues a ticket** with id, vehicle, floor, spot and entry time. | `Ticket` (immutable) | The ticket is the only thing the driver carries. Everything else is looked up from it. |
| F5 | If **no spot is free** for that vehicle type, entry is rejected with a clear error. | `ParkingException("No free spot…")` | An exception, not `null` plus a print, so the caller can decide what to do. |
| F6 | On **exit**, the fee is calculated from vehicle type, entry time and exit time. | `ParkingLotService.unpark` → `PricingStrategy.calculateFee` | Pricing varies by policy, so it sits behind an interface. |
| F7 | Pricing is **pluggable**. Two policies are provided: flat hourly rate and peak/off-peak rate. | `FlatRatePricing`, `PeakHourPricing` | Strategy pattern: a new rate plan is a new class, with no change to the service. |
| F8 | Billing rules: partial hours **round up**, **minimum 1 hour**, and exit before entry is **invalid**. | `PricingUtil.billableHours`, `PricingUtil.validate` | Shared by both strategies so the rules stay consistent. |
| F9 | Peak hours are **08:00 ≤ t < 17:00**. Each billed hour is priced by when that hour starts. | `PeakHourPricing.isPeak` | Simple, deterministic rule that is easy to explain and test. |
| F10 | Rates (₹/hour): Bike 10 / 15, Car 20 / 30, Truck 30 / 50 (off-peak / peak). Flat rate uses the off-peak numbers. | `PeakHourPricing`, `FlatRatePricing` | Hard-coded for clarity. Config or DB-driven rates are an extension. |
| F11 | The driver pays at exit with **CASH, UPI or CARD**. | `PaymentMode`, `PaymentService`, `PaymentStrategy` impls | Strategy again: a new payment method is a new class plus one map entry. |
| F12 | The vehicle may leave **only if payment succeeds**. On failure the spot stays occupied and the ticket stays valid, so the driver can retry. | `ParkingLotService.unpark` | The spot is freed and the ticket removed only after payment returns true. |
| F13 | On successful exit the **spot is freed** and the ticket is closed. | `ParkingSpot.vacate`, `activeTickets.remove` | Frees capacity for the next vehicle. |
| F14 | An **invalid or already-used ticket** is rejected. | `ParkingException("Invalid or already used ticket")` | Closed tickets are removed from `activeTickets`. |
| F15 | **Gates** are the physical entry and exit points. | `EntryGate`, `ExitGate` | Thin delegates, kept because gates are real domain objects in the problem statement. |
| F16 | Print current lot status. | `ParkingLotService.printStatus` | Simple observability for the demo. |

## 3. Non-functional requirements

| # | Requirement | How it is met |
|---|---|---|
| N1 | **Thread safety on allocation**: two vehicles arriving at the same time must never get the same spot. | `ParkingSpot.tryOccupy()` uses `AtomicBoolean.compareAndSet(false, true)`. Only one thread wins. The loser moves to the next spot. No global lock, so entries to different spots run in parallel. |
| N2 | **Thread safety on exit**: the same ticket used twice concurrently must not free the spot twice. | `ConcurrentHashMap.remove(id)` is atomic. Only the caller who removes the ticket frees the spot. |
| N3 | **Extensibility** (Open/Closed): new pricing and payment types without editing core logic. | Strategy interfaces. |
| N4 | **Testability**: no global state, no hidden clock. | Dependencies are constructor-injected (no Singleton). Entry and exit times are parameters. |
| N5 | **Simplicity**: no pattern without real variation. | No vehicle subclasses or factories. Enums and an `EnumMap` do the job. |

## 4. Worked example (from `Main`)

Car `KA01AB1234`, entry **07:30**, exit **13:15**, `PeakHourPricing`, pay by UPI.

- Duration is 5 h 45 min, rounded up to **6 billable hours**.
- Hour starts: 07:30 (off-peak, ₹20), then 08:30, 09:30, 10:30, 11:30, 12:30 (peak, 5 × ₹30 = ₹150).
- **Fee = ₹170**. Spot is freed and the ticket is closed.

Race demo: two bikes arrive together and only one bike spot exists. One gets it and the other gets "No free spot".

## 5. Assumptions
1. One vehicle per spot, and a spot only takes its own type.
2. A vehicle parks only once at a time (not enforced; see out of scope).
3. Payment is simulated and always succeeds.
4. Time is supplied by the caller. There is no system clock inside the lot.
5. Floors and spots are configured once at startup.
6. Single JVM and in-memory state.

## 6. Out of scope (and how it would be added)

| Not implemented | Natural extension |
|---|---|
| Choose the spot by nearest entry / lowest floor | `SpotAllocationStrategy` (Strategy) |
| Bike in a car spot when bike spots are full | Fallback rules in the allocation strategy |
| Reject the same plate parked twice | `Set<String>` of active plate numbers in the service |
| Lost ticket, ticket lifecycle states | State pattern on `Ticket` |
| Payment gateway, retries, refunds | Real `PaymentStrategy` implementations plus a `PENDING` ticket state |
| Display boards / availability alerts | Observer |
| EV charging, reserved or handicapped spots | New `VehicleType` / spot attributes |
| Persistence, multi-node deployment | Repository layer; distributed lock or DB-level uniqueness for spot allocation |
| Dynamic or config-driven rates | Rate table injected into the strategies |

## 7. Likely interview follow-ups
- *Why compare-and-set instead of `synchronized`?* It's lock-free and per-spot, so there's no lock contention across the lot.
- *Where would you put a new vehicle type?* Add an enum value and rates. The compiler flags the `switch` statements you'd need to update.
- *How would this scale across several servers?* Allocation needs a shared source of truth, such as DB row-level locking or an atomic update on the spot row.
- *Why is `Ticket` holding `ParkingSpot` rather than an id?* It avoids a lookup at exit. With persistence you'd store ids instead.
