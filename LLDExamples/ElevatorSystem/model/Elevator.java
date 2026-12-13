package LLDExamples.ElevatorSystem.model;

import LLDExamples.ElevatorSystem.exception.ElevatorException;

import java.util.TreeSet;

/**
 * One elevator car. Uses the LOOK (elevator / SCAN) algorithm:
 * keep moving in the current direction, stop at every requested floor on the way,
 * reverse only when nothing is left ahead.
 *
 * Stops are split into two sorted sets so the next stop is found in O(log n):
 *  - upStops:   floors above the car when the stop was requested
 *  - downStops: floors below the car when the stop was requested
 *
 * Two ways a stop gets in, both end up in addStop():
 *  - hall call:        the controller calls addStop(pickupFloor)
 *  - internalRequest:  a passenger inside presses a button (validated first)
 *
 * Methods are synchronized: requests and ticks can arrive on different threads.
 */
public class Elevator {
    private final int id;
    private final int minFloor;
    private final int maxFloor;
    private int currentFloor;
    private Direction direction = Direction.IDLE;
    private final TreeSet<Integer> upStops = new TreeSet<>();
    private final TreeSet<Integer> downStops = new TreeSet<>();

    public Elevator(int id, int startFloor, int minFloor, int maxFloor) {
        this.id = id;
        this.currentFloor = startFloor;
        this.minFloor = minFloor;
        this.maxFloor = maxFloor;
    }

    /** Button pressed inside the car: "take me to this floor". */
    public void internalRequest(int destination) {
        if (destination < minFloor || destination > maxFloor) {
            throw new ElevatorException("Floor " + destination + " out of range [" + minFloor + ".." + maxFloor + "]");
        }
        addStop(destination);
        System.out.println("E" + id + " destination " + destination + " selected");
    }

    /** Add a floor to visit. Called for hall calls (by the controller) and by internalRequest. */
    public synchronized void addStop(int floor) {
        if (floor == currentFloor) {
            System.out.println("  E" + id + " already at floor " + floor + " - doors open");
        } else if (floor > currentFloor) {
            upStops.add(floor);
        } else {
            downStops.add(floor);
        }
    }

    /** Advance the simulation by one tick = move one floor (or stay idle). */
    public synchronized void move() {
        if (direction == Direction.IDLE) {
            direction = chooseDirection();
            if (direction == Direction.IDLE) return;
        }

        currentFloor += (direction == Direction.UP) ? 1 : -1;

        TreeSet<Integer> stops = (direction == Direction.UP) ? upStops : downStops;
        if (stops.remove(currentFloor)) {
            System.out.println("  E" + id + " stopped at floor " + currentFloor + " - doors open [" + direction + "]");
        } else {
            System.out.println("  E" + id + " passing floor " + currentFloor + " [" + direction + "]");
        }

        // nothing left in this direction -> reverse or go idle
        if (stops.isEmpty()) {
            direction = chooseDirection();
        }
    }

    private Direction chooseDirection() {
        if (!upStops.isEmpty()) return Direction.UP;
        if (!downStops.isEmpty()) return Direction.DOWN;
        return Direction.IDLE;
    }

    public int getId() { return id; }
    public synchronized int getCurrentFloor() { return currentFloor; }
    public synchronized Direction getDirection() { return direction; }

    @Override
    public synchronized String toString() {
        return "E" + id + "@" + currentFloor + "[" + direction + "]";
    }
}
