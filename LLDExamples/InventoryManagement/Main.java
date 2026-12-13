package LLDExamples.InventoryManagement;

import LLDExamples.InventoryManagement.model.Product;
import LLDExamples.InventoryManagement.model.Warehouse;
import LLDExamples.InventoryManagement.service.ConsoleAlertListener;
import LLDExamples.InventoryManagement.service.InventoryService;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Demos:
 *   1. basicFlow      - add, remove, transfer, low-stock alert
 *   2. noOverselling  - 200 threads buy from 50 units
 *   3. noLostUpdate   - 100 threads add a brand-new product
 *   4. noDeadlock     - opposite transfers at the same time
 *
 * Helper (at the bottom): runInParallel
 */
public class Main {
    public static void main(String[] args) throws Exception {
        basicFlow();
        noOverselling();
        noLostUpdate();
        noDeadlock();
    }

    // =====================  DEMOS  =====================

    // 1
    static void basicFlow() {
        InventoryService inv = newInventory();
        inv.addListener(new ConsoleAlertListener());

        inv.addStock("W1", "LAP-1", 10);
        inv.removeStock("W1", "LAP-1", 3);         // W1: 7
        inv.transfer("W1", "W2", "LAP-1", 4);      // W1: 3 -> below 5, ALERT fires

        System.out.println("1. W1=" + inv.getQuantity("W1", "LAP-1") + ", W2=" + inv.getQuantity("W2", "LAP-1"));
        // expected: W1=3, W2=4
    }

    // 2
    static void noOverselling() throws InterruptedException {
        InventoryService inv = newInventory();
        inv.addStock("W1", "LAP-1", 50);

        runInParallel(200, () -> {
            try { inv.removeStock("W1", "LAP-1", 1); } catch (Exception notEnough) { }
        });

        System.out.println("2. left=" + inv.getQuantity("W1", "LAP-1"));
        // expected: 0 (never negative)
    }

    // 3
    static void noLostUpdate() throws InterruptedException {
        InventoryService inv = newInventory();

        runInParallel(100, () -> inv.addStock("W1", "LAP-1", 1));

        System.out.println("3. W1=" + inv.getQuantity("W1", "LAP-1"));
        // expected: 100
    }

    // 4
    static void noDeadlock() throws InterruptedException {
        InventoryService inv = newInventory();
        inv.addStock("W1", "LAP-1", 100);
        inv.addStock("W2", "LAP-1", 100);

        runInParallel(100, () -> {                     // threads overlap, so A->B and B->A run at the same time
            inv.transfer("W1", "W2", "LAP-1", 1);
            inv.transfer("W2", "W1", "LAP-1", 1);
        });

        System.out.println("4. total=" + inv.getTotalQuantity("LAP-1"));
        // expected: 200, and the program finishes
    }

    // =====================  HELPERS  =====================

    static InventoryService newInventory() {
        InventoryService inv = new InventoryService(Arrays.asList(new Warehouse("W1"), new Warehouse("W2")), 5);
        inv.addProduct(new Product("LAP-1", "Laptop"));
        return inv;
    }

    /** Runs the task on n threads at once and waits for all of them to finish. */
    static void runInParallel(int n, Runnable task) throws InterruptedException {
        List<Thread> threads = new ArrayList<>();

        // 1. create n threads, all running the same task (nothing runs yet)
        for (int i = 0; i < n; i++) {
            Thread thread = new Thread(task);
            threads.add(thread);
        }

        // 2. start all of them, so they run at the same time
        for (Thread thread : threads) {
            thread.start();
        }

        // 3. wait until every thread has finished
        for (Thread thread : threads) {
            thread.join();
        }
    }
}
