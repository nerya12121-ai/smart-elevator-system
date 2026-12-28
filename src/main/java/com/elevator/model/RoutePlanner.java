package com.elevator.model;

import java.util.List;

/**
 * The sweep (SCAN) rule of an elevator: where should it go next?
 *
 * 1. Keep the current direction while there is something to do ahead:
 *    a rider's destination, or a waiting passenger who goes the same way.
 * 2. If not, go to the farthest waiting passenger ahead who goes the other way,
 *    and turn around there.
 * 3. If there is nothing ahead at all, turn around and look the other way.
 *
 * Used by the elevator in the simulation AND by the allocation algorithm,
 * so the estimate follows exactly the same rule as the simulated elevator.
 */
public final class RoutePlanner {

    /** The answer: the next floor to stop at, and the direction after that stop. */
    public record Plan(int nextFloor, Direction direction) { }

    private RoutePlanner() {
        // utility class
    }

    /**
     * @param floor     current floor of the elevator
     * @param direction current direction (UP, DOWN or IDLE)
     * @param riderDestinations destination floor of every passenger inside
     * @param waiting   requests assigned to this elevator that were not picked up yet
     * @return the plan; direction IDLE means there is nothing to do
     */
    public static Plan plan(int floor, Direction direction,
                            List<Integer> riderDestinations, List<Request> waiting) {
        if (riderDestinations.isEmpty() && waiting.isEmpty()) {
            return new Plan(floor, Direction.IDLE);
        }
        Direction dir = direction;
        if (dir == Direction.IDLE) {
            dir = directionOfNearestTask(floor, riderDestinations, waiting);
        }

        for (int attempt = 0; attempt < 2; attempt++) {
            Integer stop = nearestStopAhead(floor, dir, riderDestinations, waiting);
            if (stop != null) {
                return new Plan(stop, dir);
            }
            Integer turn = farthestTurnAhead(floor, dir, waiting);
            if (turn != null) {
                return new Plan(turn, opposite(dir));
            }
            dir = opposite(dir);
        }
        throw new IllegalStateException("no plan found");   // cannot happen
    }

    /** The closest floor ahead where a rider exits or a same-direction passenger waits. */
    private static Integer nearestStopAhead(int floor, Direction dir,
                                            List<Integer> riderDestinations, List<Request> waiting) {
        Integer best = null;
        for (int dst : riderDestinations) {
            if (isAhead(floor, dst, dir) && dst != floor) {
                best = closer(floor, best, dst);
            }
        }
        for (Request r : waiting) {
            if (r.getDirection() == dir && isAhead(floor, r.getSrc(), dir)) {
                best = closer(floor, best, r.getSrc());
            }
        }
        return best;
    }

    /** The farthest floor ahead where a passenger waits to go the other way. */
    private static Integer farthestTurnAhead(int floor, Direction dir, List<Request> waiting) {
        Integer best = null;
        for (Request r : waiting) {
            if (r.getDirection() != dir && isAhead(floor, r.getSrc(), dir)) {
                if (best == null || Math.abs(r.getSrc() - floor) > Math.abs(best - floor)) {
                    best = r.getSrc();
                }
            }
        }
        return best;
    }

    /** For an idle elevator: the direction of the closest task. */
    private static Direction directionOfNearestTask(int floor, List<Integer> riderDestinations,
                                                    List<Request> waiting) {
        int bestDistance = Integer.MAX_VALUE;
        Direction best = Direction.UP;
        for (int dst : riderDestinations) {
            if (Math.abs(dst - floor) < bestDistance) {
                bestDistance = Math.abs(dst - floor);
                best = dst > floor ? Direction.UP : Direction.DOWN;
            }
        }
        for (Request r : waiting) {
            int distance = Math.abs(r.getSrc() - floor);
            if (distance < bestDistance) {
                bestDistance = distance;
                // a passenger on this floor: go in his direction
                best = r.getSrc() == floor ? r.getDirection()
                        : (r.getSrc() > floor ? Direction.UP : Direction.DOWN);
            }
        }
        return best;
    }

    /** Is 'target' on the current floor or ahead of it in direction 'dir'? */
    private static boolean isAhead(int floor, int target, Direction dir) {
        return dir == Direction.UP ? target >= floor : target <= floor;
    }

    private static Integer closer(int floor, Integer current, int candidate) {
        if (current == null || Math.abs(candidate - floor) < Math.abs(current - floor)) {
            return candidate;
        }
        return current;
    }

    public static Direction opposite(Direction dir) {
        return dir == Direction.UP ? Direction.DOWN : Direction.UP;
    }
}