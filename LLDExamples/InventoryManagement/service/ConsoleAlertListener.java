package LLDExamples.InventoryManagement.service;

/**
 * A concrete Observer: prints a message when stock runs low.
 * In a real system this could send an email, or place a reorder with a supplier.
 *
 * Operations:
 *   1. onLowStock - called by InventoryService when stock drops below the threshold
 */
public class ConsoleAlertListener implements StockAlertListener {

    // =====================  CORE OPERATIONS  =====================

    // 1
    @Override
    public void onLowStock(String warehouseId, String sku, int quantityLeft) {
        System.out.println("ALERT: " + sku + " is low at " + warehouseId + ", only " + quantityLeft + " left");
    }
}
