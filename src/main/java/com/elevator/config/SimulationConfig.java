package com.elevator.config;

import com.google.gson.Gson;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * All simulation parameters, loaded from data/config.json.
 * Each JSON section is a nested record (immutable data class).
 * The field names must match the JSON keys exactly.
 */
public record SimulationConfig(
        Simulation simulation,
        Building building,
        ElevatorParams elevator,
        Traffic traffic,
        Algorithm algorithm,
        Esp32 esp32,
        Output output,
        Gui gui) {

    public record Simulation(String name, double durationSec, double timeStepSec, long randomSeed) { }

    public record Building(int floors, int lobbyFloor, int elevators) { }

    public record ElevatorParams(int capacityPersons, double floorTravelTimeSec, double doorTimeSec,
                                 double boardingTimePerPersonSec, List<Integer> initialFloors) { }

    public record Traffic(String profile, double arrivalRatePerMin, double lobbyShare) { }

    public record Algorithm(String name, double alpha, boolean peakParking) { }

    public record Esp32(String host, int port, int timeoutMs) { }

    public record Output(String requestsFile, String outputFile) { }

    public record Gui(boolean enabled, double speed) { }

    /** Reads a JSON file, parses it and validates it. */
    public static SimulationConfig load(Path path) throws IOException {
        return fromJson(Files.readString(path));
    }

    /** Parses a JSON string and validates it. */
    public static SimulationConfig fromJson(String json) {
        SimulationConfig config = new Gson().fromJson(json, SimulationConfig.class);
        if (config == null) {
            throw new IllegalArgumentException("Invalid config: empty JSON");
        }
        config.validate();
        return config;
    }

    /** Throws IllegalArgumentException if any parameter is missing or out of range. */
    public void validate() {
        require(simulation != null, "missing section 'simulation'");
        require(building != null, "missing section 'building'");
        require(elevator != null, "missing section 'elevator'");
        require(traffic != null, "missing section 'traffic'");
        require(algorithm != null, "missing section 'algorithm'");

        require(simulation.durationSec() > 0, "simulation.durationSec must be > 0");
        require(simulation.timeStepSec() > 0, "simulation.timeStepSec must be > 0");

        require(building.floors() >= 2, "building.floors must be >= 2");
        require(building.elevators() >= 1, "building.elevators must be >= 1");
        require(building.lobbyFloor() >= 0 && building.lobbyFloor() < building.floors(),
                "building.lobbyFloor must be a floor of the building");

        require(elevator.capacityPersons() >= 1, "elevator.capacityPersons must be >= 1");
        require(elevator.floorTravelTimeSec() > 0, "elevator.floorTravelTimeSec must be > 0");
        require(elevator.doorTimeSec() >= 0, "elevator.doorTimeSec must be >= 0");
        require(elevator.boardingTimePerPersonSec() >= 0, "elevator.boardingTimePerPersonSec must be >= 0");

        List<Integer> start = elevator.initialFloors();
        require(start != null && start.size() == building.elevators(),
                "elevator.initialFloors must have one floor per elevator");
        for (int floor : start) {
            require(floor >= 0 && floor < building.floors(), "initial floor out of range: " + floor);
        }

        require(traffic.arrivalRatePerMin() >= 0, "traffic.arrivalRatePerMin must be >= 0");
        require(traffic.lobbyShare() >= 0 && traffic.lobbyShare() <= 1,
                "traffic.lobbyShare must be between 0 and 1");
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new IllegalArgumentException("Invalid config: " + message);
        }
    }
}