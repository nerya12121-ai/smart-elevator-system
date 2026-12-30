package com.elevator.allocation;

import com.elevator.model.ElevatorState;
import com.elevator.model.Request;

import java.util.List;

/**
 * An allocation strategy: chooses an elevator for a new request.
 * (Strategy design pattern: the simulator works with any implementation.)
 */
public interface Allocator {

    /**
     * @param request   the new request
     * @param elevators snapshots of all elevators at this moment
     * @param now       current simulation time (seconds)
     * @return the id of the chosen elevator
     */
    int allocate(Request request, List<ElevatorState> elevators, double now);

    /** Short name for reports, e.g. "nearest". */
    String getName();
}