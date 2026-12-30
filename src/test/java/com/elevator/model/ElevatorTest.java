package com.elevator.model;

import com.elevator.config.SimulationConfig;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class ElevatorTest {

    private static final double DT = 0.5;

    /** One elevator in a 10-floor building: travel 2s/floor, doors 4s, 1s per passenger. */
    private static SimulationConfig config(int capacity, int startFloor) {
        return SimulationConfig.fromJson("""
                {
                  "simulation": { "name": "t", "durationSec": 600, "timeStepSec": 0.5, "randomSeed": 1 },
                  "building":   { "floors": 10, "lobbyFloor": 0, "elevators": 1 },
                  "elevator":   { "capacityPersons": %d, "floorTravelTimeSec": 2.0, "doorTimeSec": 4.0,
                                  "boardingTimePerPersonSec": 1.0, "initialFloors": [%d] },
                  "traffic":    { "profile": "INTER_FLOOR", "arrivalRatePerMin": 10, "lobbyShare": 0.8 },
                  "algorithm":  { "name": "smart", "alpha": 1.0, "peakParking": false }
                }
                """.formatted(capacity, startFloor));
    }

    /** Ticks the elevator until all passengers arrived; returns all stops. */
    private static List<StopEvent> runUntilDone(Elevator e, List<Passenger> passengers) {
        List<StopEvent> stops = new ArrayList<>();
        double t = 0;
        while (!passengers.stream().allMatch(p -> p.getState() == PassengerState.DONE)) {
            t += DT;
            assertTrue(t < 10_000, "simulation did not finish");
            StopEvent s = e.tick(t, DT);
            if (s != null) {
                stops.add(s);
            }
        }
        return stops;
    }

    @Test
    void startsIdleOnTheInitialFloor() {
        Elevator e = new Elevator(0, config(8, 4));

        assertEquals(4, e.getFloor());
        assertEquals(Direction.IDLE, e.getDirection());
        assertTrue(e.isIdle());
    }

    @Test
    void carriesPassengerToDestination() {
        Elevator e = new Elevator(0, config(8, 0));
        Passenger p = new Passenger(new Request(1, 0, 0, 3));
        e.assign(p);

        runUntilDone(e, List.of(p));

        // boards at the first step (0.5), doors 4 + 1 = 5s, then 3 floors * 2s = 6s
        assertEquals(0.5, p.getWaitTime());
        assertEquals(11.5, p.getTotalTime());
    }

    @Test
    void followsTheScanOrder() {
        // car idle at 5; one passenger 2 -> 8 (up), one passenger 7 -> 1 (down)
        Elevator e = new Elevator(0, config(8, 5));
        Passenger up = new Passenger(new Request(1, 0, 2, 8));
        Passenger down = new Passenger(new Request(2, 0, 7, 1));
        e.assign(up);
        e.assign(down);

        List<StopEvent> stops = runUntilDone(e, List.of(up, down));

        // 7 is closer: pick up there, go down to 1 (passing 2 without stopping),
        // turn around, pick up at 2, go up to 8
        List<Integer> floors = stops.stream().map(StopEvent::floor).toList();
        assertEquals(List.of(7, 1, 2, 8), floors);
    }

    @Test
    void stopEventListsWhoBoardedAndWhoExited() {
        Elevator e = new Elevator(0, config(8, 0));
        Passenger p = new Passenger(new Request(1, 0, 0, 3));
        e.assign(p);

        List<StopEvent> stops = runUntilDone(e, List.of(p));

        assertEquals(2, stops.size());
        assertEquals(List.of(p), stops.get(0).boarded());
        assertEquals(List.of(p), stops.get(1).exited());
        assertEquals(3, stops.get(1).floor());
    }

    @Test
    void neverExceedsCapacity() {
        Elevator e = new Elevator(0, config(1, 0));   // room for one person only
        Passenger a = new Passenger(new Request(1, 0, 0, 5));
        Passenger b = new Passenger(new Request(2, 0, 0, 4));
        e.assign(a);
        e.assign(b);

        double t = 0;
        while (a.getState() != PassengerState.DONE || b.getState() != PassengerState.DONE) {
            t += DT;
            assertTrue(t < 10_000);
            e.tick(t, DT);
            assertTrue(e.getLoad() <= 1, "load was " + e.getLoad());
        }
    }

    @Test
    void manyRandomPassengersAllArrive() {
        Random random = new Random(5);
        Elevator e = new Elevator(0, config(4, 3));
        List<Passenger> all = new ArrayList<>();
        int id = 0;

        for (double t = DT; t < 5000; t += DT) {
            if (t < 2000 && random.nextDouble() < 0.05) {     // new passengers for 2000 seconds
                int src = random.nextInt(10);
                int dst = (src + 1 + random.nextInt(9)) % 10;   // any floor except src
                Passenger p = new Passenger(new Request(++id, t, src, dst));
                all.add(p);
                e.assign(p);
            }
            e.tick(t, DT);
            assertTrue(e.getLoad() <= 4);
        }

        assertFalse(all.isEmpty());
        assertTrue(all.stream().allMatch(p -> p.getState() == PassengerState.DONE));
        assertTrue(e.isIdle());
    }

    @Test
    void snapshotShowsTheCurrentState() {
        Elevator e = new Elevator(0, config(8, 2));
        e.assign(new Passenger(new Request(1, 0, 5, 8)));

        ElevatorState s = e.snapshot();

        assertEquals(0, s.id());
        assertEquals(2.0, s.position());
        assertEquals(0, s.load());
        assertEquals(1, s.pendingPickups());
        assertEquals(5, s.waitingRequests().get(0).getSrc());
    }
}