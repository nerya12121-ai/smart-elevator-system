package com.elevator.model;

/**
 * One request from the time-based list: at a given time,
 * a passenger on floor src asks to go to floor dst.
 * Immutable: the values never change after creation.
 */
public class Request {

    private final int id;
    private final double time;
    private final int src;
    private final int dst;

    public Request(int id, double time, int src, int dst) {
        if (time < 0) {
            throw new IllegalArgumentException("time must be >= 0, got " + time);
        }
        if (src < 0 || dst < 0) {
            throw new IllegalArgumentException("floors must be >= 0");
        }
        if (src == dst) {
            throw new IllegalArgumentException("src and dst must be different, got " + src);
        }
        this.id = id;
        this.time = time;
        this.src = src;
        this.dst = dst;
    }

    public int getId() {
        return id;
    }

    public double getTime() {
        return time;
    }

    public int getSrc() {
        return src;
    }

    public int getDst() {
        return dst;
    }

    public Direction getDirection() {
        if (dst > src) {
            return Direction.UP;
        }
        return Direction.DOWN;
    }

    @Override
    public String toString() {
        return "Request{id=" + id + ", time=" + time + ", " + src + "->" + dst + "}";
    }
}