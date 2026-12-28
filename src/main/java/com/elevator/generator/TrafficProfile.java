package com.elevator.generator;

/**
 * Type of traffic in the building. Chosen by "traffic.profile" in config.json.
 */
public enum TrafficProfile {
    /** Morning: most passengers enter at the lobby and go up. */
    MORNING_PEAK,
    /** Evening: most passengers go down to the lobby. */
    EVENING_PEAK,
    /** Normal day: random trips between any two floors. */
    INTER_FLOOR
}