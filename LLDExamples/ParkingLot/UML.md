# Parking Lot - UML Class Diagram

The diagram is [uml.svg](uml.svg), hand-laid-out so lines don't cross. Open it directly, or open [uml.html](uml.html) in a browser.

![Parking Lot class diagram](uml.svg)

## How to read it
| Notation | Meaning |
|---|---|
| Filled diamond | Composition: the parts don't exist without the whole (floors in the lot, spots in a floor). |
| Hollow diamond | Aggregation: the whole holds the parts, but they live on their own (active tickets, payment strategies). |
| Open arrow | Association: "uses" or "knows about". |
| Dashed line, hollow triangle | Implements an interface. |
| Colours | Blue = classes, orange = interfaces, grey = enum, green = strategy implementations. |

## Layers
- **Entry points**: `EntryGate`, `ExitGate` call into `ParkingLotService`.
- **Orchestration**: `ParkingLotService` owns the floors and active tickets, and uses a `PricingStrategy` and a `PaymentService`.
- **Domain**: `ParkingFloor`, `ParkingSpot`, `Vehicle`, `Ticket`.
- **Variation points** (Strategy): `PricingStrategy` and `PaymentStrategy`.
