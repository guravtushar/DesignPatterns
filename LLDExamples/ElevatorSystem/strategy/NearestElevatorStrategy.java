package LLDExamples.ElevatorSystem.strategy;

import LLDExamples.ElevatorSystem.exception.ElevatorException;
import LLDExamples.ElevatorSystem.model.Direction;
import LLDExamples.ElevatorSystem.model.Elevator;

import java.util.Comparator;
import java.util.List;

/**
 * Pick the car with the lowest cost. cost = distance to the caller,
 * plus a penalty if the car is busy and not heading towards the caller
 * (it would have to finish its trip and come back).
 */
public class NearestElevatorStrategy implements ElevatorSelectionStrategy {
    private static final int OFF_ROUTE_PENALTY = 100;

    @Override
    public Elevator select(List<Elevator> elevators, int floor, Direction direction) {
        return elevators.stream()
                .min(Comparator.comparingInt(e -> cost(e, floor, direction)))
                .orElseThrow(() -> new ElevatorException("No elevators available"));
    }

    private int cost(Elevator e, int floor, Direction requested) {
        int current = e.getCurrentFloor();
        Direction dir = e.getDirection();
        int distance = Math.abs(current - floor);

        boolean onTheWay = dir == Direction.IDLE
                || (dir == Direction.UP && requested == Direction.UP && current <= floor)
                || (dir == Direction.DOWN && requested == Direction.DOWN && current >= floor);

        return onTheWay ? distance : distance + OFF_ROUTE_PENALTY;
    }
}
