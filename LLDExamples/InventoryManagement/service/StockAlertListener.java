package LLDExamples.InventoryManagement.service;

/** Observer: told when a product's stock in a warehouse drops below the low-stock threshold. */
public interface StockAlertListener {
    void onLowStock(String warehouseId, String sku, int quantityLeft);
}
