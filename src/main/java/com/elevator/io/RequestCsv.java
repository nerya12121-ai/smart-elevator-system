package com.elevator.io;

import com.elevator.model.Request;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads and writes a time-based request list as a CSV file:
 *
 * <pre>
 * id,time,src,dst
 * 1,7.87,0,2
 * 2,9.15,0,14
 * </pre>
 */
public final class RequestCsv {

    public static final String HEADER = "id,time,src,dst";

    private RequestCsv() {
        // utility class: only static methods, no objects
    }

    /** Writes the requests to a CSV file (creates the folder if needed). */
    public static void write(List<Request> requests, Path path) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add(HEADER);
        for (Request r : requests) {
            lines.add(r.getId() + "," + r.getTime() + "," + r.getSrc() + "," + r.getDst());
        }
        if (path.getParent() != null) {
            Files.createDirectories(path.getParent());
        }
        Files.write(path, lines);
    }

    /**
     * Reads a CSV file of requests.
     *
     * @param floors number of floors in the building; every floor must be in 0..floors-1
     * @throws IllegalArgumentException if a line is invalid (the message gives the line number)
     */
    public static List<Request> read(Path path, int floors) throws IOException {
        List<String> lines = Files.readAllLines(path);
        List<Request> requests = new ArrayList<>();
        double lastTime = 0;

        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            int lineNumber = i + 1;
            if (line.isEmpty() || line.equals(HEADER)) {
                continue;
            }

            String[] parts = line.split(",");
            if (parts.length != 4) {
                throw new IllegalArgumentException("line " + lineNumber + ": expected 4 values, got: " + line);
            }

            Request r;
            try {
                r = new Request(
                        Integer.parseInt(parts[0].trim()),
                        Double.parseDouble(parts[1].trim()),
                        Integer.parseInt(parts[2].trim()),
                        Integer.parseInt(parts[3].trim()));
            } catch (IllegalArgumentException e) {   // also catches NumberFormatException
                throw new IllegalArgumentException("line " + lineNumber + ": " + e.getMessage(), e);
            }

            if (r.getSrc() >= floors || r.getDst() >= floors) {
                throw new IllegalArgumentException("line " + lineNumber + ": floor outside the building: " + line);
            }
            if (r.getTime() < lastTime) {
                throw new IllegalArgumentException("line " + lineNumber + ": requests must be sorted by time");
            }
            lastTime = r.getTime();
            requests.add(r);
        }
        return requests;
    }
}