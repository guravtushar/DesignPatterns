package LLDExamples.InventoryManagement.model;

import java.util.concurrent.ConcurrentHashMap;

/**
 * A storage location. Holds one StockItem per product.
 *
 * Operations:
 *   1. itemFor  - the stock record for a product, created on first use
 *   2. find     - the stock record, or null if never held
 *   3. quantity - how many of a product are here (0 if never held)
 */
public class Warehouse {
    private final String id;
    private final ConcurrentHashMap<String, StockItem> items = new ConcurrentHashMap<>();

    public Warehouse(String id) {
        this.id = id;
    }

    // =====================  CORE OPERATIONS  =====================

    // 1. computeIfAbsent is atomic: two threads adding a new product get the SAME StockItem
    //    (with get-then-put, each could create its own and one thread's stock would be lost).
    public StockItem itemFor(String sku) {
        return items.computeIfAbsent(sku, StockItem::new);
    }

    // 2
    public StockItem find(String sku) {
        return items.get(sku);
    }

    // 3
    public int quantity(String sku) {
        StockItem item = items.get(sku);
        return item == null ? 0 : item.getQuantity();
    }

    public String getId() {
        return id;
    }
}
