package com.elevator.allocation;

import com.elevator.model.Direction;
import com.elevator.model.ElevatorState;
import com.elevator.model.Request;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class NearestElevatorAllocatorTest {

    private final Allocator allocator = new NearestElevatorAllocator();

    /** An empty, idle elevator at the given position. */
    private static ElevatorState elevatorAt(int id, double position) {
        return new ElevatorState(id, position, Direction.IDLE, 8, 0, List.of(), List.of());
    }

    @Test
    void choosesTheClosestElevator() {
        Request r = new Request(1, 0, 6, 1);   // waiting on floor 6
        List<ElevatorState> elevators = List.of(elevatorAt(0, 0), elevatorAt(1, 9), elevatorAt(2, 5));

        assertEquals(2, allocator.allocate(r, elevators, 0));
    }

    @Test
    void tieGoesToTheLowerId() {
        Request r = new Request(1, 0, 4, 1);   // floors 2 and 6 are both 2 away
        List<ElevatorState> elevators = List.of(elevatorAt(0, 2), elevatorAt(1, 6));

        assertEquals(0, allocator.allocate(r, elevators, 0));
    }

    @Test
    void worksBetweenFloors() {
        Request r = new Request(1, 0, 3, 8);
        List<ElevatorState> elevators = List.of(elevatorAt(0, 0), elevatorAt(1, 3.5));

        assertEquals(1, allocator.allocate(r, elevators, 0));
    }

    @Test
    void hasAName() {
        assertEquals("nearest", allocator.getName());
    }
}