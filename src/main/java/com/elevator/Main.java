package com.elevator;

import com.elevator.model.Request;

public class Main {
    public static void main(String[] args) {
        Request r = new Request(1, 30.0, 0, 7);
        System.out.println(r);
        System.out.println("Direction: " + r.getDirection());
    }
}