package LLDExamples.InventoryManagement.model;

import LLDExamples.InventoryManagement.exception.InventoryException;

/**
 * Quantity of ONE product in ONE warehouse. Owns the rule "stock never goes negative".
 * Every method is synchronized: one lock per StockItem, so different items never block each other.
 *
 * Operations:
 *   1. add         - increase stock
 *   2. remove      - decrease stock, rejected if not enough; returns what is left
 *   3. getQuantity - current stock
 */
public class StockItem {
    private final String sku;
    private int quantity;

    public StockItem(String sku) {
        this.sku = sku;
    }

    // =====================  CORE OPERATIONS  =====================

    // 1
    public synchronized void add(int qty) {
        quantity += qty;
    }

    // 2. Check and subtract in ONE lock hold, so two threads can never both take the last unit.
    public synchronized int remove(int qty) {
        if (qty > quantity) {
            throw new InventoryException("Not enough " + sku + ": requested " + qty + ", have " + quantity);
        }
        quantity -= qty;
        return quantity;
    }

    // 3. Synchronized too, so a reader always sees the latest write.
    public synchronized int getQuantity() {
        return quantity;
    }
}
