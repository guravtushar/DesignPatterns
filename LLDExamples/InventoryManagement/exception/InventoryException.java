package LLDExamples.InventoryManagement.exception;

/** Thrown for any rule violation: bad quantity, unknown product / warehouse, not enough stock. */
public class InventoryException extends RuntimeException {
    public InventoryException(String message) {
        super(message);
    }
}
