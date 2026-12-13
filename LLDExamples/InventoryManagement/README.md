# Inventory Management - LLD

A small, interview-sized design. The point is clean responsibilities and **correct concurrency**, not many classes.

## Requirements
Full detail: [REQUIREMENTS.md](REQUIREMENTS.md)

- Several warehouses, each holding many products.
- Add stock, remove stock, transfer between warehouses, query quantities.
- Invalid requests are rejected.
- Safe under many threads: no overselling, no lost stock, no deadlock.

## UML
See [UML.md](UML.md) for the diagram and an explanation of each class, or open [uml.svg](uml.svg) directly.

## Package layout
| Package | Contents |
|---|---|
| `model` | Product, StockItem, Warehouse |
| `service` | InventoryService (the entry point), StockAlertListener (observer interface) |
| `exception` | InventoryException |

## Run
From the `DesignPatterns` folder:
```
javac -d out $(find LLDExamples/InventoryManagement -name "*.java")
java -cp out LLDExamples.InventoryManagement.Main
```

## Design decisions
| Decision | Why |
|---|---|
| **`StockItem` = one product in one warehouse** | Quantity belongs to the pair, not to the product. It is also the unit of locking. |
| **`Product` has no quantity** | Quantity depends on the warehouse. Product stays a tiny immutable value. |
| **The "never negative" rule lives in `StockItem`** | It cannot be bypassed, and the check and the change sit in one lock hold. |
| **One lock per `StockItem` (`synchronized`)** | Unrelated stock never blocks each other. |
| **`ConcurrentHashMap.computeIfAbsent` in `Warehouse`** | Two threads adding a new product share one `StockItem`; no lost stock. |
| **Transfer holds one lock at a time** | `remove` then `add`, each under its own lock. No deadlock possible. |
| **Service is a thin coordinator** | Validates, finds, delegates. No locks, no numbers. |
| **Observer for low-stock alerts** | `StockAlertListener`; the service notifies after the lock is released, once per threshold crossing. |
| **No other patterns forced in** | Nothing else varies yet. Strategy is the natural next step (see below). |
| **Exceptions, not `null` / `println`** | Callers can handle bad input. |

## Concurrency, in short
| Demo in `Main` | What it proves |
|---|---|
| 200 threads remove 1 each from 50 units | stock ends at 0, never negative (check-then-act) |
| 100 threads add to a product the warehouse has never held | total exactly 100 (`computeIfAbsent`) |
| 100 threads each transfer W1->W2 and W2->W1 | finishes, total unchanged (no deadlock) |

Full table with the "what goes wrong" for each: [REQUIREMENTS.md](REQUIREMENTS.md#3-concurrency-the-important-part).

## If the interviewer asks for more
| Ask | Answer |
|---|---|
| Reserve stock for an order | `reserved` count on `StockItem`, `available = onHand - reserved`, reservation status via compare-and-set. |
| Slow alert listeners | Hand events to an executor / queue (asynchronous, may reorder). |
| Pick a warehouse automatically | **Strategy** (`WarehouseSelectionStrategy`). |
| Audit history | Append-only `StockMovement` records. |
| Exact totals during transfer | Lock both items in a fixed order. |
