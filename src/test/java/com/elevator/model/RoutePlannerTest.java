package com.elevator.model;

import com.elevator.model.RoutePlanner.Plan;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.elevator.model.Direction.*;
import static org.junit.jupiter.api.Assertions.*;

class RoutePlannerTest {

    /** A waiting passenger from src to dst. */
    private static Request waiting(int src, int dst) {
        return new Request(1, 0, src, dst);
    }

    @Test
    void nothingToDoMeansIdle() {
        Plan p = RoutePlanner.plan(4, UP, List.of(), List.of());
        assertEquals(new Plan(4, IDLE), p);
    }

    @Test
    void goesToTheNearestRiderDestination() {
        Plan p = RoutePlanner.plan(2, UP, List.of(8, 5), List.of());
        assertEquals(new Plan(5, UP), p);
    }

    @Test
    void doesNotStopForPassengerGoingTheOtherWay() {
        // at 2 going up, rider to 9, someone at 5 wants to go DOWN -> continue to 9
        Plan p = RoutePlanner.plan(2, UP, List.of(9), List.of(waiting(5, 1)));
        assertEquals(new Plan(9, UP), p);
    }

    @Test
    void picksUpPassengerGoingTheSameWay() {
        Plan p = RoutePlanner.plan(5, UP, List.of(9), List.of(waiting(7, 9)));
        assertEquals(new Plan(7, UP), p);
    }

    @Test
    void turnsAroundAtTheFarthestCaller() {
        // two passengers above want to go down: go to the highest one first
        Plan p = RoutePlanner.plan(3, UP, List.of(), List.of(waiting(8, 1), waiting(6, 2)));
        assertEquals(new Plan(8, DOWN), p);
    }

    @Test
    void reversesWhenNothingIsAhead() {
        Plan p = RoutePlanner.plan(5, UP, List.of(2), List.of());
        assertEquals(new Plan(2, DOWN), p);
    }

    @Test
    void idleElevatorGoesToTheCaller() {
        // idle at floor 6, passenger at 0 wants to go up to 7
        Plan p = RoutePlanner.plan(6, IDLE, List.of(), List.of(waiting(0, 7)));
        assertEquals(new Plan(0, UP), p);
    }

    @Test
    void boardsPassengerOnTheCurrentFloor() {
        Plan p = RoutePlanner.plan(4, UP, List.of(9), List.of(waiting(4, 6)));
        assertEquals(new Plan(4, UP), p);
    }

    @Test
    void stopsWhenARiderArrivesAtTheCurrentFloor() {
        // the car is on floor 3 and a rider wants to exit at 3
        Plan p = RoutePlanner.plan(3, UP, List.of(3, 7), List.of());
        assertEquals(new Plan(3, UP), p);
    }
}