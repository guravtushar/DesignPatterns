# Inventory Management - Requirements

In an interview, this is the "clarify requirements" step. State scope and assumptions out loud before drawing classes.

## 1. Scope
Several warehouses, each holding many products. Add stock, remove stock, transfer between warehouses, and query quantities. Safe when many threads call at once.

## 2. Functional requirements
| # | Requirement | Implemented by |
|---|---|---|
| F1 | Several **warehouses**, each with many **products**. | `Warehouse` -> `StockItem`, `Product` |
| F2 | **Add** stock (goods arrive). | `InventoryService.addStock` -> `StockItem.add` |
| F3 | **Remove** stock (goods leave). Rejected if not enough. | `InventoryService.removeStock` -> `StockItem.remove` |
| F4 | **Transfer** stock between two warehouses. | `InventoryService.transfer` |
| F5 | **Query** quantity in one warehouse, or the total across all. | `getQuantity`, `getTotalQuantity` |
| F6 | **Reject invalid requests**: quantity <= 0, unknown product or warehouse, removing more than exists, transfer to the same warehouse. | `InventoryException` |
| F7 | **Low-stock alert** (Observer): listeners are told when a removal takes stock from at-or-above the threshold to below it. Once per crossing. | `StockAlertListener`, `InventoryService.addListener / alertIfLow` |

## 3. Concurrency (the important part)
Many threads call the service at once. The only shared mutable data is the quantity inside each `StockItem`, plus the map of stock records inside each `Warehouse`.

| # | Problem | What goes wrong | How it is handled |
|---|---|---|---|
| C1 | **Check-then-act race (overselling).** Two threads both see "1 left" and both remove it. | Stock goes negative, or the same unit is sold twice. | `StockItem.remove` is `synchronized` and does the **check and the subtract in one lock hold**. The second thread sees 0 and gets an exception. The check must not live in the caller: it would be stale by the time the change runs. |
| C2 | **Lost update on a new product.** Two threads add a product the warehouse has never held. | Each creates its own `StockItem`; one is overwritten and its stock vanishes. | `ConcurrentHashMap.computeIfAbsent` is atomic. Both threads get the **same** `StockItem`. |
| C3 | **Deadlock in transfer.** A->B and B->A at the same time, each holding one lock and waiting for the other. | Both threads hang forever. | A transfer never holds two locks: `remove` from the source (lock released), then `add` to the destination (a different lock). With no "hold one, wait for another", a lock cycle cannot form. |
| C4 | **Alert fired twice, or never.** 200 threads race across the threshold. If each reads the quantity separately after removing, several see "below" (duplicates) or none do. | Duplicate or missing alerts. | `StockItem.remove` returns the quantity left, read **in the same lock hold** as the subtract. Before = left + removed. Removals are serialised by the lock, so exactly one sees (before >= threshold, left < threshold). No "alerted" flag to keep in sync; a refill re-arms it automatically. |
| C5 | **Calling listeners while holding the lock.** A slow listener (email, network) or one that calls back into the service. | Every other thread on that item blocks; a listener taking another lock can deadlock. | The service notifies **after** `remove` returns, so no stock lock is held. A listener can safely call `getQuantity` or `addStock`. |
| C6 | **Listener list modified during notify.** One thread registers while another iterates. | `ConcurrentModificationException`. | `CopyOnWriteArrayList`: iteration uses a stable snapshot. Reads are frequent, registration is rare, so the copy cost is fine. |

**Lock granularity:** one lock per `StockItem`. Removing a laptop never blocks someone removing a mouse, or a laptop in a different warehouse. A single lock for the whole service would be correct but would serialise everything.

**Trade-offs (good to say out loud):**
- **Transfer is not instantaneous.** For a moment the units are in neither warehouse, so a total computed at that instant is slightly low. The alternative (lock both items in a fixed id order) gives an exact total but needs two locks.
- **Totals are a moving snapshot.** `getTotalQuantity` reads warehouses one by one while others change.
- **Not a transaction.** In production this would be a database transaction. Here it is in memory.

**Proven in `Main`** (real threads released at the same instant):
1. 200 threads each remove 1 from 50 units -> stock ends at 0, never negative.
2. 100 threads add 1 each to a brand-new product -> total is exactly 100 (nothing lost).
3. 100 threads each transfer W1->W2 and W2->W1 -> finishes, total unchanged (no deadlock).

## 4. Assumptions
1. In-memory, single JVM.
2. Whole-unit quantities.
3. Warehouses are fixed at startup; products can be added at any time.
4. Transfers move stock instantly; there is no "in transit" state.

## 5. Out of scope, and how I would add it
| Not implemented | How to add it |
|---|---|
| **Reservations** (hold stock for an order, then confirm / release) | `StockItem` gets a `reserved` count; `available = onHand - reserved`; `Reservation` status changed with compare-and-set so confirm / release happens once. |
| **Choose a warehouse automatically** | **Strategy**: `WarehouseSelectionStrategy` (most stock, nearest, cheapest). |
| **Audit trail** | Append-only `StockMovement` records (type, sku, warehouse, qty, time). |
| **Exact transfer totals** | Lock both `StockItem`s in a fixed order (by warehouse id). |
| **Persistence / multi-server** | Database transaction, row locks or optimistic locking with a version column. |
| **Batches / expiry (FIFO)** | `StockItem` holds a list of batches. |

## 6. Likely interview follow-ups
- *How do you stop overselling?* Check and subtract in one lock hold inside `StockItem` (C1). The common bug is checking in the service and then updating.
- *Why a lock per item, not one big lock?* A global lock is correct but serialises everything. Per-item locks let unrelated stock run in parallel.
- *Why not `AtomicInteger` for the quantity?* For this one number it would work with a compare-and-set loop. A lock is simpler to read, and it extends naturally once a second field (such as `reserved`) must stay consistent with the first.
- *How can transfer deadlock, and how do you avoid it?* Two opposite transfers each hold one lock and wait for the other. Avoid by never holding two locks (our choice), or by always locking in a fixed order.
- *What if `add` fails after `remove` in a transfer?* Here it cannot fail. If it could, undo the `remove`.
- *Why `computeIfAbsent`?* Atomic create-if-missing. `get`, then `put` if null, would let two threads each create a record.
- *How would you add reservations?* See section 5.
- *How do you guarantee the alert fires exactly once?* Decide it from values read under the stock lock (`left`, `left + removed`), never by re-reading the quantity later (C4).
- *Why notify outside the lock?* A slow or re-entrant listener would otherwise block other threads or deadlock (C5).
- *Why `CopyOnWriteArrayList`?* Safe iteration while listeners register; many notifies, few registrations (C6).
- *What if a listener is slow?* Hand the event to an executor / queue so the caller thread is not delayed. Trade-off: alerts become asynchronous and may arrive out of order.
- *What if a listener throws?* Not handled here, to keep it simple: the exception reaches the caller after the stock already changed. In production wrap each call in try/catch so one bad listener cannot affect the others.
- *Can an alert be missed or stale?* Stock may change again before the listener runs, so `quantity` in the event is a snapshot. Listeners should re-query if they need the current value.
- *How would it scale across servers?* JVM locks do not work across machines. Use database row locks or optimistic locking, with the same rule: check and change in one atomic step.
