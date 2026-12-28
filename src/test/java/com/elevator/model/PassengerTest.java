package com.elevator.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PassengerTest {

    private static Passenger newPassenger() {
        return new Passenger(new Request(3, 10.0, 0, 7));   // request at t=10, floor 0 -> 7
    }

    @Test
    void newPassengerIsWaitingAndNotAssigned() {
        Passenger p = newPassenger();

        assertEquals(PassengerState.WAITING, p.getState());
        assertFalse(p.isAssigned());
        assertEquals(3, p.getId());
    }

    @Test
    void fullTripComputesAllTimes() {
        Passenger p = newPassenger();

        p.assignTo(2);
        p.board(25.0);
        p.exit(45.0);

        assertEquals(PassengerState.DONE, p.getState());
        assertEquals(2, p.getElevatorId());
        assertEquals(15.0, p.getWaitTime());    // 25 - 10
        assertEquals(20.0, p.getTravelTime());  // 45 - 25
        assertEquals(35.0, p.getTotalTime());   // 45 - 10 = W + T
    }

    @Test
    void cannotBeAssignedTwice() {
        Passenger p = newPassenger();
        p.assignTo(1);

        assertThrows(IllegalStateException.class, () -> p.assignTo(2));
    }

    @Test
    void cannotBoardBeforeAssignment() {
        Passenger p = newPassenger();

        assertThrows(IllegalStateException.class, () -> p.board(12.0));
    }

    @Test
    void cannotBoardBeforeRequestTime() {
        Passenger p = newPassenger();
        p.assignTo(1);

        assertThrows(IllegalArgumentException.class, () -> p.board(5.0));
    }

    @Test
    void cannotExitBeforeBoarding() {
        Passenger p = newPassenger();
        p.assignTo(1);

        assertThrows(IllegalStateException.class, () -> p.exit(30.0));
    }

    @Test
    void totalTimeIsNotAvailableBeforeArrival() {
        Passenger p = newPassenger();
        p.assignTo(1);
        p.board(20.0);

        assertEquals(10.0, p.getWaitTime());   // wait time is known after boarding
        assertThrows(IllegalStateException.class, p::getTotalTime);
    }
}