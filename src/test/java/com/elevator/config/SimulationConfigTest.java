package com.elevator.config;

import org.junit.jupiter.api.Test;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class SimulationConfigTest {

    /** A small valid config. Tests change one value in it to make it invalid. */
    private static final String VALID = """
            {
              "simulation": { "name": "test", "durationSec": 600, "timeStepSec": 0.5, "randomSeed": 1 },
              "building":   { "floors": 10, "lobbyFloor": 0, "elevators": 2 },
              "elevator":   { "capacityPersons": 8, "floorTravelTimeSec": 2.0, "doorTimeSec": 4.0,
                              "boardingTimePerPersonSec": 1.0, "initialFloors": [0, 0] },
              "traffic":    { "profile": "MORNING_PEAK", "arrivalRatePerMin": 10, "lobbyShare": 0.8 },
              "algorithm":  { "name": "smart", "alpha": 1.0, "peakParking": false }
            }
            """;

    @Test
    void loadsTheRealConfigFile() throws Exception {
        SimulationConfig c = SimulationConfig.load(Path.of("data/config.json"));

        assertEquals(20, c.building().floors());
        assertEquals(4, c.building().elevators());
        assertEquals(10, c.elevator().capacityPersons());
        assertEquals(4, c.elevator().initialFloors().size());
    }

    @Test
    void parsesValidJson() {
        SimulationConfig c = SimulationConfig.fromJson(VALID);

        assertEquals(10, c.building().floors());
        assertEquals(2.0, c.elevator().floorTravelTimeSec());
        assertEquals(0.8, c.traffic().lobbyShare());
    }

    @Test
    void rejectsWrongNumberOfInitialFloors() {
        String json = VALID.replace("\"initialFloors\": [0, 0]", "\"initialFloors\": [0]");
        assertThrows(IllegalArgumentException.class, () -> SimulationConfig.fromJson(json));
    }

    @Test
    void rejectsInitialFloorOutsideBuilding() {
        String json = VALID.replace("\"initialFloors\": [0, 0]", "\"initialFloors\": [0, 15]");
        assertThrows(IllegalArgumentException.class, () -> SimulationConfig.fromJson(json));
    }

    @Test
    void rejectsLobbyShareAboveOne() {
        String json = VALID.replace("\"lobbyShare\": 0.8", "\"lobbyShare\": 1.5");
        assertThrows(IllegalArgumentException.class, () -> SimulationConfig.fromJson(json));
    }

    @Test
    void rejectsMissingSection() {
        String json = VALID.replace("\"building\":", "\"buildingX\":");
        assertThrows(IllegalArgumentException.class, () -> SimulationConfig.fromJson(json));
    }
}