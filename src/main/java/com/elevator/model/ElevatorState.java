package com.elevator.model;

import java.util.List;

/**
 * A read-only snapshot of one elevator at one moment.
 * This is what the allocation algorithm sees (and what is sent to the ESP32).
 * The algorithm cannot change the real elevator through it.
 */
public record ElevatorState(int id, double position, Direction direction, int capacity,
                            double doorTimeLeft, List<Integer> riderDestinations,
                            List<Request> waitingRequests) {

    public ElevatorState {
        riderDestinations = List.copyOf(riderDestinations);
        waitingRequests = List.copyOf(waitingRequests);
    }

    /** Passengers inside the car. */
    public int load() {
        return riderDestinations.size();
    }

    /** Passengers assigned to this car but not picked up yet. */
    public int pendingPickups() {
        return waitingRequests.size();
    }
}