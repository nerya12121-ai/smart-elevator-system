package com.elevator.model;

import java.util.List;

/**
 * One stop of one elevator: when, where, who got in and who got out.
 * Used for the output file (one line per stop) and for the GUI.
 */
public record StopEvent(double time, int elevatorId, int floor, Direction direction,
                        List<Passenger> boarded, List<Passenger> exited) {

    public StopEvent {
        boarded = List.copyOf(boarded);   // immutable copies
        exited = List.copyOf(exited);
    }
}