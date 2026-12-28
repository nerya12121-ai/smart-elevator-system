package com.elevator;

import com.elevator.config.SimulationConfig;
import com.elevator.generator.RequestGenerator;
import com.elevator.io.RequestCsv;
import com.elevator.model.Request;

import java.nio.file.Path;
import java.util.List;

/**
 * Program: reads data/config.json, generates requests and saves them
 * to the file named in "output.requestsFile" (data/requests.csv).
 */
public class GenerateRequests {

    public static void main(String[] args) throws Exception {
        Path configPath = Path.of(args.length > 0 ? args[0] : "data/config.json");
        SimulationConfig config = SimulationConfig.load(configPath);

        List<Request> requests = new RequestGenerator(config).generate();
        Path output = Path.of(config.output().requestsFile());
        RequestCsv.write(requests, output);

        System.out.println("Generated " + requests.size() + " requests ("
                + config.traffic().profile() + ") -> " + output);
    }
}