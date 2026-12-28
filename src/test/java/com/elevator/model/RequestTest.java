package com.elevator.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RequestTest {

    @Test
    void storesAllValues() {
        Request r = new Request(7, 12.5, 0, 9);

        assertEquals(7, r.getId());
        assertEquals(12.5, r.getTime());
        assertEquals(0, r.getSrc());
        assertEquals(9, r.getDst());
    }

    @Test
    void directionIsUpWhenDestinationIsAbove() {
        Request r = new Request(1, 0, 2, 5);
        assertEquals(Direction.UP, r.getDirection());
    }

    @Test
    void directionIsDownWhenDestinationIsBelow() {
        Request r = new Request(1, 0, 5, 2);
        assertEquals(Direction.DOWN, r.getDirection());
    }

    @Test
    void rejectsSameSourceAndDestination() {
        assertThrows(IllegalArgumentException.class,
                () -> new Request(1, 0, 3, 3));
    }

    @Test
    void rejectsNegativeTime() {
        assertThrows(IllegalArgumentException.class,
                () -> new Request(1, -1, 0, 4));
    }

    @Test
    void rejectsNegativeFloor() {
        assertThrows(IllegalArgumentException.class,
                () -> new Request(1, 0, -2, 4));
    }
}