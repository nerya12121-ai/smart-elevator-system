# Step 3 – High-Level Design

## 1. Overview
The system has two runtime parts:
- **PC side (Java):** request generator, simulator, allocation algorithms, GUI.
- **ESP32 side (C++):** runs the same allocation algorithm and answers
  allocation requests sent from the PC over WiFi.

## 2. Data flow

```mermaid
flowchart LR
    CFG["config.json"] --> GEN["Request Generator"]
    GEN --> REQ["requests.csv"]
    CFG --> SIM["Simulation Engine"]
    REQ --> SIM
    SIM -- "request + elevator states" --> ALLOC{{"Allocator (interface)"}}
    ALLOC --> BASE["Baseline algorithm"]
    ALLOC --> SMART["Smart algorithm"]
    ALLOC --> REMOTE["Remote allocator"]
    REMOTE -- "WiFi / TCP" --> ESP["ESP32 firmware"]
    SIM --> OUT["output.csv"]
    SIM --> STATS["Statistics"]
    SIM --> GUI["GUI"]
```

## 3. Components

| # | Component | Responsibility |
|---|---|---|
| 1 | Config | Load simulation parameters from a JSON file |
| 2 | Request Generator | Create a time-based request list (time, src, dst) from the config |
| 3 | Simulation Engine | Advance the clock, call the allocator, move elevators, board/exit passengers |
| 4 | Model | Domain classes: Building, Elevator, Passenger, Request |
| 5 | Allocator | Interface: given a request and the elevator states, return an elevator id |
| 6 | Communication | Send allocation requests to the ESP32 over WiFi (TCP) and read the answer |
| 7 | ESP32 Firmware | WiFi server on the microcontroller, runs the allocation algorithm in C++ |
| 8 | Output + Statistics | Write the allocation/stop log and compute performance metrics |
| 9 | GUI | Visualize elevators, passengers and metrics during the simulation |

## 4. Key design decisions
1. **Allocator as an interface (Strategy pattern).**
   The simulation engine depends only on the interface, so algorithms can be
   swapped without changing the engine – including a remote allocator that
   delegates the decision to the ESP32.
2. **Simulation is separate from the GUI.**
   The engine can run without a GUI (fast batch runs and unit tests);
   the GUI only observes the engine state.
3. **WiFi (TCP) instead of BLE.**
   Java has built-in socket support; BLE from Java on Windows requires
   native libraries. The ESP32 supports both.
4. **Shared, simple file formats.**
   Config in JSON; requests and outputs in CSV (one line per event),
   so results can be compared across students.

## 5. Run modes
- **Local mode:** the allocation runs inside the Java simulator.
- **ESP32 mode:** the simulator sends each request to the ESP32 and uses its answer.
  Both modes on the same input should produce the same allocations.

## 6. Planned Java packages
| Package | Contents |
|---|---|
| `com.elevator.config` | configuration loading |
| `com.elevator.model` | domain classes |
| `com.elevator.generator` | request generator |
| `com.elevator.simulation` | simulation engine |
| `com.elevator.allocation` | allocator interface + algorithms |
| `com.elevator.comm` | ESP32 communication |
| `com.elevator.io` | CSV input/output |
| `com.elevator.gui` | graphical interface |