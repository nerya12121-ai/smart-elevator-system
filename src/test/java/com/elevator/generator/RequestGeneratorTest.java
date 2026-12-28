package com.elevator.generator;

import com.elevator.config.SimulationConfig;
import com.elevator.model.Request;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RequestGeneratorTest {

    /** Building with 10 floors, 1 hour, given profile and arrival rate. */
    private static SimulationConfig config(String profile, double ratePerMin) {
        return SimulationConfig.fromJson("""
                {
                  "simulation": { "name": "test", "durationSec": 3600, "timeStepSec": 0.5, "randomSeed": 7 },
                  "building":   { "floors": 10, "lobbyFloor": 0, "elevators": 2 },
                  "elevator":   { "capacityPersons": 8, "floorTravelTimeSec": 2.0, "doorTimeSec": 4.0,
                                  "boardingTimePerPersonSec": 1.0, "initialFloors": [0, 0] },
                  "traffic":    { "profile": "%s", "arrivalRatePerMin": %s, "lobbyShare": 0.8 },
                  "algorithm":  { "name": "smart", "alpha": 1.0, "peakParking": false }
                }
                """.formatted(profile, ratePerMin));
    }

    @Test
    void sameSeedGivesSameRequests() {
        List<Request> first = new RequestGenerator(config("MORNING_PEAK", 10)).generate();
        List<Request> second = new RequestGenerator(config("MORNING_PEAK", 10)).generate();

        assertEquals(first.toString(), second.toString());
    }

    @Test
    void numberOfRequestsMatchesArrivalRate() {
        // 10 per minute * 60 minutes = about 600
        List<Request> requests = new RequestGenerator(config("INTER_FLOOR", 10)).generate();

        assertTrue(requests.size() > 500 && requests.size() < 700,
                "expected about 600 requests, got " + requests.size());
    }

    @Test
    void requestsAreSortedByTimeAndInsideTheSimulation() {
        List<Request> requests = new RequestGenerator(config("INTER_FLOOR", 10)).generate();

        for (int i = 1; i < requests.size(); i++) {
            assertTrue(requests.get(i).getTime() >= requests.get(i - 1).getTime());
        }
        for (Request r : requests) {
            assertTrue(r.getTime() < 3600);
            assertTrue(r.getSrc() >= 0 && r.getSrc() < 10);
            assertTrue(r.getDst() >= 0 && r.getDst() < 10);
        }
    }

    @Test
    void morningPeakStartsMostlyAtTheLobby() {
        List<Request> requests = new RequestGenerator(config("MORNING_PEAK", 10)).generate();

        long fromLobby = requests.stream().filter(r -> r.getSrc() == 0).count();
        double share = (double) fromLobby / requests.size();

        assertTrue(share > 0.7 && share < 0.95, "share from lobby was " + share);
    }

    @Test
    void eveningPeakEndsMostlyAtTheLobby() {
        List<Request> requests = new RequestGenerator(config("EVENING_PEAK", 10)).generate();

        long toLobby = requests.stream().filter(r -> r.getDst() == 0).count();
        double share = (double) toLobby / requests.size();

        assertTrue(share > 0.7 && share < 0.95, "share to lobby was " + share);
    }

    @Test
    void zeroRateGivesNoRequests() {
        assertTrue(new RequestGenerator(config("INTER_FLOOR", 0)).generate().isEmpty());
    }

    @Test
    void unknownProfileIsRejected() {
        RequestGenerator generator = new RequestGenerator(config("RUSH_HOUR", 10));
        assertThrows(IllegalArgumentException.class, generator::generate);
    }
}