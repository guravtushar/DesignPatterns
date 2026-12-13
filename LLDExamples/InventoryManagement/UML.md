# Inventory Management - UML Class Diagram

The diagram is [uml.svg](uml.svg). Open it directly, or open [uml.html](uml.html) in a browser.

![Inventory management class diagram](uml.svg)

## How to read it
| Notation | Meaning |
|---|---|
| Blue box | A class: name, fields, methods. `-` private, `+` public. |
| Green box | An interface. |
| Line with **filled diamond** | **Composition**: the diamond side *owns* the other. The service owns its warehouses; a warehouse owns its stock records. |
| Line with **open diamond** | **Aggregation**: holds references it does not own. The service holds its listeners. |
| Line with **open arrow** | **Association**: "knows about / uses". |
| **Dashed** line with **hollow triangle** | **Implements** an interface. |
| `1..*`, `0..*` | Multiplicity: one-or-more, zero-or-more. |
| Yellow numbered notes | Interview talking points (concurrency, Observer). |

## What each class does
| Class | Role |
|---|---|
| **InventoryService** | The only entry point. Validates the request (quantity > 0, known product, known warehouse), then delegates to `StockItem`. Holds no locks and no stock numbers. Notifies listeners when stock drops below `lowStockThreshold`. |
| **Warehouse** | A location. Holds one `StockItem` per product in a `ConcurrentHashMap`. `itemFor` creates the record on first use, atomically. |
| **StockItem** | The quantity of one product in one warehouse. Owns the rule "never negative". Its methods are `synchronized`: one lock per item. |
| **Product** | Identity only (sku, name). It has no quantity, because quantity depends on the warehouse. |
| **StockAlertListener** | Observer interface: `onLowStock(warehouseId, sku, quantityLeft)`. |
| **ConsoleAlertListener** | A concrete observer that prints the alert. Others (email, reorder) would be new classes. |
| **InventoryException** | Any rule violation (bad quantity, unknown id, not enough stock). |

## Why `StockItem` is its own class
It is the unit of locking. One lock per (warehouse, product) means unrelated stock never blocks each other, and the "check then change" rule sits in one lock hold. If quantity were just an `int` inside `Warehouse`, you would need one lock for the whole warehouse.

## Sequence: removeStock
```
Caller -> InventoryService.removeStock("W1", "LAP-1", 3)
   Service -> validate qty > 0, product exists
   Service -> Warehouse.find("LAP-1")           // StockItem for this warehouse and product
   Service -> StockItem.remove(3)               // [lock] if (3 > quantity) throw; quantity -= 3; return left [unlock]
   Service -> alertIfLow(left)                  // crossed the threshold? notify every listener (no lock held)
```

## Sequence: transfer
```
Caller -> InventoryService.transfer("W1", "W2", "LAP-1", 4)
   Service -> StockItem(W1).remove(4)           // [W1 lock] check + subtract [unlock]
   Service -> StockItem(W2).add(4)              // [W2 lock] add [unlock]    (never both locks at once)
   Service -> alertIfLow(W1, left)              // source may have gone low
```
