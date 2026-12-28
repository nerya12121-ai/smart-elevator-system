package com.elevator.model;

import java.util.Objects;

/**
 * A request plus what happened to it during the simulation:
 * which elevator was assigned, when the passenger boarded and when he arrived.
 *
 * Life cycle (each step is allowed only once, and only in this order):
 * assignTo(elevator) -> board(time) -> exit(time)
 */
public final class Passenger {

    public static final int NOT_ASSIGNED = -1;

    private final Request request;
    private int elevatorId = NOT_ASSIGNED;
    private PassengerState state = PassengerState.WAITING;
    private double boardTime = Double.NaN;
    private double exitTime = Double.NaN;

    public Passenger(Request request) {
        this.request = Objects.requireNonNull(request, "request");
    }

    public Request getRequest() {
        return request;
    }

    public int getId() {
        return request.getId();
    }

    public int getElevatorId() {
        return elevatorId;
    }

    public PassengerState getState() {
        return state;
    }

    public boolean isAssigned() {
        return elevatorId != NOT_ASSIGNED;
    }

    /** The allocation decision. It is final, so it can be made only once. */
    public void assignTo(int elevatorId) {
        if (elevatorId < 0) {
            throw new IllegalArgumentException("elevator id must be >= 0, got " + elevatorId);
        }
        if (isAssigned()) {
            throw new IllegalStateException("passenger " + getId() + " is already assigned to elevator " + this.elevatorId);
        }
        this.elevatorId = elevatorId;
    }

    /** The passenger enters the elevator at the given time. */
    public void board(double time) {
        if (!isAssigned()) {
            throw new IllegalStateException("passenger " + getId() + " cannot board before being assigned");
        }
        if (state != PassengerState.WAITING) {
            throw new IllegalStateException("passenger " + getId() + " cannot board in state " + state);
        }
        if (time < request.getTime()) {
            throw new IllegalArgumentException("board time " + time + " is before the request time " + request.getTime());
        }
        boardTime = time;
        state = PassengerState.RIDING;
    }

    /** The passenger leaves the elevator at the destination floor. */
    public void exit(double time) {
        if (state != PassengerState.RIDING) {
            throw new IllegalStateException("passenger " + getId() + " cannot exit in state " + state);
        }
        if (time < boardTime) {
            throw new IllegalArgumentException("exit time " + time + " is before the board time " + boardTime);
        }
        exitTime = time;
        state = PassengerState.DONE;
    }

    /** W = pickup - request time. Available after boarding. */
    public double getWaitTime() {
        if (state == PassengerState.WAITING) {
            throw new IllegalStateException("passenger " + getId() + " has not boarded yet");
        }
        return boardTime - request.getTime();
    }

    /** T = arrival - pickup. Available after exit. */
    public double getTravelTime() {
        requireDone();
        return exitTime - boardTime;
    }

    /** J = arrival - request time = W + T. Available after exit. */
    public double getTotalTime() {
        requireDone();
        return exitTime - request.getTime();
    }

    private void requireDone() {
        if (state != PassengerState.DONE) {
            throw new IllegalStateException("passenger " + getId() + " has not arrived yet");
        }
    }

    @Override
    public String toString() {
        return "Passenger{id=" + getId() + ", " + request.getSrc() + "->" + request.getDst()
                + ", elevator=" + elevatorId + ", state=" + state + "}";
    }
}