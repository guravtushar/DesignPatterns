package LLDExamples.InventoryManagement.model;

/** What an item IS. Immutable. It holds no quantity, because quantity depends on the warehouse. */
public class Product {
    private final String sku;
    private final String name;

    public Product(String sku, String name) {
        this.sku = sku;
        this.name = name;
    }

    public String getSku() { return sku; }
    public String getName() { return name; }

    @Override
    public String toString() { return sku + " (" + name + ")"; }
}
