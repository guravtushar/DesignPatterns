package LLDExamples.ElevatorSystem;

import LLDExamples.ElevatorSystem.exception.ElevatorException;
import LLDExamples.ElevatorSystem.model.Direction;
import LLDExamples.ElevatorSystem.model.Elevator;
import LLDExamples.ElevatorSystem.service.ElevatorController;
import LLDExamples.ElevatorSystem.strategy.NearestElevatorStrategy;

import java.util.Arrays;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        // Building with floors 0..10 and two cars: E1 at the ground floor, E2 on the top floor
        List<Elevator> cars = Arrays.asList(new Elevator(1, 0, 0, 10), new Elevator(2, 10, 0, 10));
        ElevatorController controller = new ElevatorController(cars, new NearestElevatorStrategy(), 0, 10);

        System.out.println("--- 1. Hall call on floor 3 (UP): E1 is nearer ---");
        Elevator e = controller.requestElevator(3, Direction.UP);
        tick(cars, 3);                             // E1 reaches floor 3
        e.internalRequest(8);                      // passenger inside presses 8

        System.out.println("\n--- 2. Another UP call on floor 5 while E1 is moving up: picked up on the way ---");
        controller.requestElevator(5, Direction.UP);
        tick(cars, 6);                             // E1 stops at 5, then 8

        System.out.println("\n--- 3. Idle car at 8, destination 2 is below it: goes into the 'down' set and the car reverses ---");
        e.internalRequest(2);
        tick(cars, 6);
        controller.printStatus();

        System.out.println("\n--- 4. Invalid requests ---");
        try { controller.requestElevator(11, Direction.DOWN); }
        catch (ElevatorException ex) { System.out.println("Rejected: " + ex.getMessage()); }
        try { controller.requestElevator(10, Direction.UP); }
        catch (ElevatorException ex) { System.out.println("Rejected: " + ex.getMessage()); }
        try { e.internalRequest(99); }
        catch (ElevatorException ex) { System.out.println("Rejected: " + ex.getMessage()); }
    }

    /** Simulation clock: each tick every car moves one floor. In production each car would run its own loop. */
    private static void tick(List<Elevator> cars, int times) {
        for (int i = 0; i < times; i++) {
            for (Elevator car : cars) car.move();
        }
    }
}
