package LLDExamples.ElevatorSystem.service;

import LLDExamples.ElevatorSystem.exception.ElevatorException;
import LLDExamples.ElevatorSystem.model.Direction;
import LLDExamples.ElevatorSystem.model.Elevator;
import LLDExamples.ElevatorSystem.strategy.ElevatorSelectionStrategy;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Dispatcher: receives hall calls and decides which car answers.
 * Car buttons (internal requests) do NOT come here; the passenger presses them
 * on the car itself: elevator.internalRequest(floor).
 *
 * Dependencies are injected (no Singleton), so it is easy to test and to run several buildings.
 */
public class ElevatorController {
    private final List<Elevator> elevators;
    private final ElevatorSelectionStrategy strategy;
    private final int minFloor;
    private final int maxFloor;

    public ElevatorController(List<Elevator> elevators, ElevatorSelectionStrategy strategy,
                              int minFloor, int maxFloor) {
        this.elevators = Collections.unmodifiableList(new ArrayList<>(elevators));
        this.strategy = strategy;
        this.minFloor = minFloor;
        this.maxFloor = maxFloor;
    }

    /** Hall call (button outside the car). @return the car that will serve it */
    public Elevator requestElevator(int floor, Direction direction) {
        if (floor < minFloor || floor > maxFloor) {
            throw new ElevatorException("Floor " + floor + " out of range [" + minFloor + ".." + maxFloor + "]");
        }
        if (direction == Direction.IDLE) {
            throw new ElevatorException("Hall call must be UP or DOWN");
        }
        if ((floor == maxFloor && direction == Direction.UP) || (floor == minFloor && direction == Direction.DOWN)) {
            throw new ElevatorException("Cannot go " + direction + " from floor " + floor);
        }
        Elevator chosen = strategy.select(elevators, floor, direction);
        chosen.addStop(floor);
        System.out.println("Hall call floor " + floor + " " + direction + " -> E" + chosen.getId());
        return chosen;
    }

    public void printStatus() {
        System.out.println("Status: " + elevators);
    }
}
