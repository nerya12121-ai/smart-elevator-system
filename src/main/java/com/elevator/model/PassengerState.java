package com.elevator.model;

/** Life cycle of a passenger: WAITING -> RIDING -> DONE. */
public enum PassengerState {
    /** Entered the request, waiting on the source floor. */
    WAITING,
    /** Inside the elevator. */
    RIDING,
    /** Arrived at the destination floor. */
    DONE
}