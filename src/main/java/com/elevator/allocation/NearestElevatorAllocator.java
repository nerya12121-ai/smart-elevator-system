package com.elevator.allocation;

import com.elevator.model.ElevatorState;
import com.elevator.model.Request;

import java.util.List;

/**
 * Baseline method: the elevator closest to the source floor.
 * Ignores direction, load and planned stops. Used only for comparison.
 * Ties are broken by the lower elevator id.
 */
public final class NearestElevatorAllocator implements Allocator {

    @Override
    public int allocate(Request request, List<ElevatorState> elevators, double now) {
        if (elevators.isEmpty()) {
            throw new IllegalArgumentException("no elevators");
        }
        ElevatorState best = null;
        double bestDistance = Double.MAX_VALUE;
        for (ElevatorState e : elevators) {
            double distance = Math.abs(e.position() - request.getSrc());
            if (distance < bestDistance) {      // strict '<' keeps the lower id on a tie
                best = e;
                bestDistance = distance;
            }
        }
        return best.id();
    }

    @Override
    public String getName() {
        return "nearest";
    }
}