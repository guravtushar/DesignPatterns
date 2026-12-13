package LLDExamples.InventoryManagement.service;

import LLDExamples.InventoryManagement.exception.InventoryException;
import LLDExamples.InventoryManagement.model.Product;
import LLDExamples.InventoryManagement.model.StockItem;
import LLDExamples.InventoryManagement.model.Warehouse;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Entry point of the system. Validates each request and delegates to StockItem (which holds the lock).
 *
 * Operations:
 *   1. addProduct      - register a product in the catalog
 *   2. addListener     - subscribe to low-stock alerts (Observer)
 *   3. addStock        - goods arrive at a warehouse
 *   4. removeStock     - goods leave a warehouse (rejected if not enough)
 *   5. transfer        - move stock between two warehouses
 *   6. getQuantity     - stock of a product in one warehouse
 *   7. getTotalQuantity - stock of a product across all warehouses
 *
 * Helpers (at the bottom): validate, warehouse, existingItem, alertIfLow
 */
public class InventoryService {
    private final Map<String, Warehouse> warehouses = new HashMap<>();              // fixed after the constructor
    private final Map<String, Product> products = new ConcurrentHashMap<>();
    private final List<StockAlertListener> listeners = new CopyOnWriteArrayList<>();
    private final int lowStockThreshold;

    public InventoryService(List<Warehouse> warehouseList, int lowStockThreshold) {
        for (Warehouse w : warehouseList) warehouses.put(w.getId(), w);
        this.lowStockThreshold = lowStockThreshold;
    }

    // =====================  CORE OPERATIONS  =====================

    // 1
    public void addProduct(Product product) {
        products.putIfAbsent(product.getSku(), product);
    }

    // 2
    public void addListener(StockAlertListener listener) {
        listeners.add(listener);
    }

    // 3
    public void addStock(String warehouseId, String sku, int qty) {
        validate(sku, qty);
        warehouse(warehouseId).itemFor(sku).add(qty);
    }

    // 4
    public void removeStock(String warehouseId, String sku, int qty) {
        validate(sku, qty);
        int left = existingItem(warehouseId, sku).remove(qty);   // throws if not enough
        alertIfLow(warehouseId, sku, left, qty);
    }

    // 5. Remove, then add: each step takes and releases its own lock, so a thread never holds
    //    two locks and opposite transfers (A->B, B->A) cannot deadlock.
    public void transfer(String fromId, String toId, String sku, int qty) {
        validate(sku, qty);
        if (fromId.equals(toId)) throw new InventoryException("Cannot transfer to the same warehouse");

        StockItem from = existingItem(fromId, sku);
        StockItem to = warehouse(toId).itemFor(sku);
        int left = from.remove(qty);   // throws if not enough, before anything changed
        to.add(qty);
        alertIfLow(fromId, sku, left, qty);
    }

    // 6
    public int getQuantity(String warehouseId, String sku) {
        return warehouse(warehouseId).quantity(sku);
    }

    // 7
    public int getTotalQuantity(String sku) {
        int total = 0;
        for (Warehouse w : warehouses.values()) total += w.quantity(sku);
        return total;
    }

    // =====================  HELPERS  =====================

    /** Rejects a non-positive quantity or an unknown product. */
    private void validate(String sku, int qty) {
        if (qty <= 0) throw new InventoryException("Quantity must be positive: " + qty);
        if (!products.containsKey(sku)) throw new InventoryException("Unknown product: " + sku);
    }

    /** The warehouse, or an exception if the id is unknown. */
    private Warehouse warehouse(String id) {
        Warehouse w = warehouses.get(id);
        if (w == null) throw new InventoryException("Unknown warehouse: " + id);
        return w;
    }

    /** The stock record, or an exception if this warehouse never held the product. */
    private StockItem existingItem(String warehouseId, String sku) {
        StockItem item = warehouse(warehouseId).find(sku);
        if (item == null) throw new InventoryException(sku + " is not stocked at " + warehouseId);
        return item;
    }

    /**
     * Notifies listeners only on the removal that crosses the threshold (before >= threshold, after < threshold).
     * 'left' was read inside StockItem's lock, so exactly one thread sees the crossing.
     * Runs after the lock is released, so a slow listener does not block other threads.
     */
    private void alertIfLow(String warehouseId, String sku, int left, int removed) {
        int before = left + removed;
        if (before >= lowStockThreshold && left < lowStockThreshold) {
            for (StockAlertListener l : listeners) l.onLowStock(warehouseId, sku, left);
        }
    }
}
