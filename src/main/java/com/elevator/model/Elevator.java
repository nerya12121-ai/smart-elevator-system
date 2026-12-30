package com.elevator.model;

import com.elevator.config.SimulationConfig;
import com.elevator.model.RoutePlanner.Plan;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * One elevator car.
 *
 * The simulator calls tick(now, dt) every time step. In each step the car does ONE of:
 * - doors open: wait until the stop time is over;
 * - between floors: move dt / floorTravelTime floors;
 * - on a floor: ask RoutePlanner what to do: stop here, start moving, or stay idle.
 */
public final class Elevator {

    private static final double EPS = 1e-9;

    private final int id;
    private final int capacity;
    private final double floorTravelTime;
    private final double doorTime;
    private final double boardingTime;

    private double position;                 // e.g. 3.0 = on floor 3, 3.5 = between 3 and 4
    private Direction direction = Direction.IDLE;
    private double doorTimeLeft = 0;         // > 0 while the doors are open
    private final List<Passenger> riders = new ArrayList<>();   // inside the car
    private final List<Passenger> waiting = new ArrayList<>();  // assigned, not picked up yet

    public Elevator(int id, SimulationConfig config) {
        this.id = id;
        this.capacity = config.elevator().capacityPersons();
        this.floorTravelTime = config.elevator().floorTravelTimeSec();
        this.doorTime = config.elevator().doorTimeSec();
        this.boardingTime = config.elevator().boardingTimePerPersonSec();
        this.position = config.elevator().initialFloors().get(id);
    }

    // ---------- queries ----------

    public int getId() { return id; }

    public double getPosition() { return position; }

    /** The floor the car is on, or the last floor it passed. */
    public int getFloor() { return (int) Math.round(position); }

    public Direction getDirection() { return direction; }

    public int getLoad() { return riders.size(); }

    public int getCapacity() { return capacity; }

    public boolean isDoorOpen() { return doorTimeLeft > 0; }

    public boolean isIdle() {
        return riders.isEmpty() && waiting.isEmpty() && !isDoorOpen();
    }

    public List<Passenger> getRiders() { return Collections.unmodifiableList(riders); }

    public List<Passenger> getWaiting() { return Collections.unmodifiableList(waiting); }

    // ---------- commands ----------

    /** Gives a new passenger to this car (the allocation decision). */
    public void assign(Passenger p) {
        p.assignTo(id);
        waiting.add(p);
    }

    /**
     * Advances the car by one time step.
     *
     * @param now time at the end of this step
     * @param dt  length of the step (seconds)
     * @return a StopEvent if the car stopped at a floor in this step, otherwise null
     */
    public StopEvent tick(double now, double dt) {
        if (isDoorOpen()) {
            doorTimeLeft -= dt;
            if (doorTimeLeft < EPS) {
                doorTimeLeft = 0;        // doors closed; we decide what next in the next step
            }
            return null;
        }

        boolean movedThisStep = false;
        if (!isOnFloor()) {
            moveOneStep(dt);
            movedThisStep = true;
            if (!isOnFloor()) {
                return null;             // still between floors
            }
        }

        // on a floor with closed doors: what next?
        int floor = getFloor();
        Plan plan = RoutePlanner.plan(floor, direction, riderDestinations(), waitingRequestsForPlanning(floor));

        if (plan.direction() == Direction.IDLE) {
            direction = Direction.IDLE;
            return null;
        }
        if (plan.nextFloor() == floor) {
            return stopHere(now, floor, plan.direction());
        }
        direction = plan.nextFloor() > floor ? Direction.UP : Direction.DOWN;
        if (!movedThisStep) {
            moveOneStep(dt);
        }
        return null;
    }

    // ---------- private helpers ----------

    private StopEvent stopHere(double now, int floor, Direction serviceDirection) {
        List<Passenger> exited = new ArrayList<>();
        for (Passenger p : new ArrayList<>(riders)) {
            if (p.getRequest().getDst() == floor) {
                p.exit(now);
                riders.remove(p);
                exited.add(p);
            }
        }

        List<Passenger> boarded = new ArrayList<>();
        for (Passenger p : new ArrayList<>(waiting)) {
            Request r = p.getRequest();
            if (r.getSrc() == floor && r.getDirection() == serviceDirection && riders.size() < capacity) {
                p.board(now);
                waiting.remove(p);
                riders.add(p);
                boarded.add(p);
            }
        }

        direction = serviceDirection;
        doorTimeLeft = doorTime + boardingTime * (boarded.size() + exited.size());
        return new StopEvent(now, id, floor, direction, boarded, exited);
    }

    private void moveOneStep(double dt) {
        double step = dt / floorTravelTime;
        if (direction == Direction.UP) {
            double nextFloor = Math.floor(position + EPS) + 1;
            position = Math.min(position + step, nextFloor);
        } else if (direction == Direction.DOWN) {
            double nextFloor = Math.ceil(position - EPS) - 1;
            position = Math.max(position - step, nextFloor);
        }
    }

    private boolean isOnFloor() {
        return Math.abs(position - Math.round(position)) < EPS;
    }

    private List<Integer> riderDestinations() {
        List<Integer> result = new ArrayList<>();
        for (Passenger p : riders) {
            result.add(p.getRequest().getDst());
        }
        return result;
    }

    /** Waiting requests. When the car is full, people on this floor cannot board, so ignore them. */
    private List<Request> waitingRequestsForPlanning(int floor) {
        List<Request> result = new ArrayList<>();
        for (Passenger p : waiting) {
            boolean cannotBoardHere = p.getRequest().getSrc() == floor && riders.size() >= capacity;
            if (!cannotBoardHere) {
                result.add(p.getRequest());
            }
        }
        return result;
    }

    /** A read-only copy of the current state, for the allocation algorithm. */
    public ElevatorState snapshot() {
        List<Request> waitingRequests = new ArrayList<>();
        for (Passenger p : waiting) {
            waitingRequests.add(p.getRequest());
        }
        return new ElevatorState(id, position, direction, capacity, doorTimeLeft,
                riderDestinations(), waitingRequests);
    }

    @Override
    public String toString() {
        return "Elevator{id=" + id + ", pos=" + position + ", dir=" + direction
                + ", load=" + riders.size() + ", waiting=" + waiting.size() + "}";
    }
}