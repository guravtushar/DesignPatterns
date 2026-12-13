package LLDExamples.ElevatorSystem.strategy;

import LLDExamples.ElevatorSystem.model.Direction;
import LLDExamples.ElevatorSystem.model.Elevator;

import java.util.List;

/** Variation point: how to pick which car answers a hall call. */
public interface ElevatorSelectionStrategy {
    Elevator select(List<Elevator> elevators, int floor, Direction direction);
}
