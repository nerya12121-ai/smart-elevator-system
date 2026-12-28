package com.elevator.generator;

import com.elevator.config.SimulationConfig;
import com.elevator.model.Request;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Random;

/**
 * Creates a random, time-sorted list of requests (time, src, dst)
 * from the parameters in the simulation config.
 *
 * Arrivals follow a Poisson process: the time between two passengers
 * is random (exponential), with an average of 60 / arrivalRatePerMin seconds.
 * The same config (same randomSeed) always gives the same list.
 */
public final class RequestGenerator {

    private final SimulationConfig config;

    public RequestGenerator(SimulationConfig config) {
        this.config = Objects.requireNonNull(config, "config");
    }

    public List<Request> generate() {
        Random random = new Random(config.simulation().randomSeed());
        TrafficProfile profile = TrafficProfile.valueOf(config.traffic().profile());
        double ratePerSec = config.traffic().arrivalRatePerMin() / 60.0;
        double duration = config.simulation().durationSec();

        List<Request> requests = new ArrayList<>();
        if (ratePerSec <= 0) {
            return requests;
        }

        double time = 0;
        int id = 1;
        while (true) {
            time += nextGap(ratePerSec, random);
            if (time >= duration) {
                break;
            }
            requests.add(createRequest(id, round2(time), profile, random));
            id++;
        }
        return requests;
    }

    /** Random time until the next passenger (exponential distribution). */
    private static double nextGap(double ratePerSec, Random random) {
        return -Math.log(1 - random.nextDouble()) / ratePerSec;
    }

    /** Chooses source and destination according to the traffic profile. */
    private Request createRequest(int id, double time, TrafficProfile profile, Random random) {
        int lobby = config.building().lobbyFloor();
        boolean lobbyTrip = random.nextDouble() < config.traffic().lobbyShare();

        if (lobbyTrip && profile == TrafficProfile.MORNING_PEAK) {
            return new Request(id, time, lobby, randomFloorExcept(lobby, random));
        }
        if (lobbyTrip && profile == TrafficProfile.EVENING_PEAK) {
            return new Request(id, time, randomFloorExcept(lobby, random), lobby);
        }
        int src = random.nextInt(config.building().floors());
        return new Request(id, time, src, randomFloorExcept(src, random));
    }

    /** A random floor of the building that is different from 'excluded'. */
    private int randomFloorExcept(int excluded, Random random) {
        int floor = random.nextInt(config.building().floors() - 1);
        if (floor >= excluded) {
            floor++;
        }
        return floor;
    }

    private static double round2(double value) {
        return Math.round(value * 100) / 100.0;
    }
}