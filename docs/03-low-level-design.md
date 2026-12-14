# Step 4 – Low-Level Design

## 1. Class diagram

```mermaid
classDiagram
    class Allocator {
        <<interface>>
        +allocate(Request, List~ElevatorState~, double now) int
        +getName() String
    }
    class NearestElevatorAllocator
    class CostBasedAllocator
    class RemoteAllocator
    Allocator <|.. NearestElevatorAllocator
    Allocator <|.. CostBasedAllocator
    Allocator <|.. RemoteAllocator
    RemoteAllocator --> Esp32Client

    class SimulationListener {
        <<interface>>
        +onAssigned(Passenger, double time)
        +onStop(StopEvent)
        +onTick(double time)
    }
    SimulationListener <|.. OutputWriter
    SimulationListener <|.. Statistics
    SimulationListener <|.. SimulationWindow

    Simulator --> Building
    Simulator --> Allocator
    Simulator --> SimulationListener
    Building "1" *-- "many" Elevator
    Elevator "1" o-- "many" Passenger
    Passenger --> Request
    Elevator ..> ElevatorState : creates
```

## 2. Packages and classes

### 2.1 `com.elevator.config`

**SimulationConfig** – all simulation parameters (read from JSON).

| Method | Description |
|---|---|
| `static SimulationConfig load(Path file)` | read and validate the JSON file |
| `int getFloors()`, `int getElevators()`, `int getCapacity()` | building parameters |
| `double getFloorTravelTime()`, `double getDoorTime()`, `double getBoardingTime()` | timing parameters (seconds) |
| `double getDuration()`, `long getSeed()` | simulation length and random seed |
| `TrafficProfile getTrafficProfile()`, `double getArrivalRatePerMinute()` | request generation parameters |

### 2.2 `com.elevator.model`

**Direction** (enum) – `UP`, `DOWN`, `IDLE`.

**Request** – one call from the time-based list (immutable).

| Method | Description |
|---|---|
| `Request(int id, double time, int src, int dst)` | constructor |
| `int getId()`, `double getTime()`, `int getSrc()`, `int getDst()` | getters |
| `Direction getDirection()` | UP if dst > src, otherwise DOWN |

**Passenger** – a request plus what happened to it.

| Method | Description |
|---|---|
| `Passenger(Request request)` | constructor |
| `Request getRequest()` | the original request |
| `void assignTo(int elevatorId)` | set the allocated elevator |
| `void board(double time)`, `void exit(double time)` | record pickup / arrival times |
| `double getWaitTime()`, `double getTravelTime()`, `double getTotalTime()` | W, T, J from the problem definition |
| `PassengerState getState()` | WAITING, RIDING or DONE |

**Elevator** – one elevator car.

| Method | Description |
|---|---|
| `Elevator(int id, SimulationConfig config)` | constructor |
| `int getId()`, `double getPosition()`, `Direction getDirection()` | current state |
| `int getLoad()`, `int getCapacity()` | passengers inside / maximum |
| `void assign(Passenger p)` | add a passenger to pick up |
| `StopEvent tick(double now, double dt)` | advance the car by dt seconds; returns a stop event or null |
| `boolean isIdle()` | no passengers and no stops |
| `ElevatorState snapshot()` | read-only copy of the current state |

**ElevatorState** – immutable snapshot given to the allocator (and sent to the ESP32).

| Method | Description |
|---|---|
| `int getId()`, `double getPosition()`, `Direction getDirection()` | position and movement |
| `int getLoad()`, `int getCapacity()` | occupancy |
| `int getPendingPickups()` | passengers assigned but not yet picked up |
| `List<Integer> getStops()` | planned stops (pickups and drop-offs) |

**Building** – the elevators of the building.

| Method | Description |
|---|---|
| `Building(SimulationConfig config)` | creates the elevators |
| `int getFloors()` | number of floors |
| `List<Elevator> getElevators()`, `Elevator getElevator(int id)` | access to cars |
| `List<ElevatorState> getStates()` | snapshots of all cars |

**StopEvent** – one stop of one elevator (used for the output file).

| Method | Description |
|---|---|
| `double getTime()`, `int getElevatorId()`, `int getFloor()` | when and where |
| `List<Passenger> getBoarded()`, `List<Passenger> getExited()` | who entered / left |

### 2.3 `com.elevator.allocation`

**Allocator** (interface) – the allocation strategy.

| Method | Description |
|---|---|
| `int allocate(Request r, List<ElevatorState> states, double now)` | return the chosen elevator id |
| `String getName()` | name for reports |

**NearestElevatorAllocator** – baseline: the closest elevator.

**CostBasedAllocator** – our method: the elevator with the lowest estimated cost (designed in step 5).

| Method | Description |
|---|---|
| `double estimateCost(Request r, ElevatorState s, double now)` | estimated extra time if r is given to s |

**AllocatorFactory**

| Method | Description |
|---|---|
| `static Allocator create(String name, SimulationConfig config)` | "nearest", "smart" or "esp32" |

### 2.4 `com.elevator.comm`

**Esp32Client** – TCP connection to the ESP32.

| Method | Description |
|---|---|
| `void connect(String host, int port)` | open the connection |
| `int requestAllocation(Request r, List<ElevatorState> states, double now)` | send one request, wait for the answer |
| `void close()` | close the connection |

**RemoteAllocator** – implements `Allocator` by calling `Esp32Client`.

### 2.5 `com.elevator.generator`

**TrafficProfile** (enum) – `UNIFORM`, `MORNING_PEAK`, `EVENING_PEAK`, `LUNCH`.

**RequestGenerator**

| Method | Description |
|---|---|
| `RequestGenerator(SimulationConfig config)` | constructor |
| `List<Request> generate()` | create requests sorted by time (same seed → same list) |

### 2.6 `com.elevator.simulation`

**SimulationListener** (interface) – observer of simulation events.

| Method | Description |
|---|---|
| `void onAssigned(Passenger p, double time)` | a request was allocated |
| `void onStop(StopEvent e)` | an elevator stopped |
| `void onTick(double time)` | the clock advanced |

**Simulator** – the engine.

| Method | Description |
|---|---|
| `Simulator(SimulationConfig c, List<Request> reqs, Allocator a)` | constructor |
| `void addListener(SimulationListener l)` | register an observer |
| `void step()` | advance one time step |
| `void run()` | run until all passengers arrived |
| `double getTime()`, `boolean isFinished()` | clock and status |
| `Building getBuilding()` | for the GUI |

**Statistics** – implements `SimulationListener`; computes metrics.

| Method | Description |
|---|---|
| `double getAverageTotalTime()`, `double getAverageWaitTime()` | averages |
| `double getMaxWaitTime()`, `double getSumTotalTime()` | max and objective value |
| `int getStopCount()` | number of stops |
| `String summary()` | text report |

### 2.7 `com.elevator.io`

**RequestCsv**

| Method | Description |
|---|---|
| `static List<Request> read(Path file)` | load a request list |
| `static void write(Path file, List<Request> requests)` | save a request list |

**OutputWriter** – implements `SimulationListener`; writes the output file
(allocation lines + one line per stop).

| Method | Description |
|---|---|
| `OutputWriter(Path file)` | open the output file |
| `void close()` | flush and close |

### 2.8 `com.elevator.gui`

**SimulationWindow** – implements `SimulationListener`; draws the building,
elevators and live statistics (Java Swing).

| Method | Description |
|---|---|
| `SimulationWindow(Simulator sim)` | build the window |
| `void start()` | show the window and run the simulation with animation |

### 2.9 `com.elevator`

**Main** – entry point: load config → generate or read requests → create allocator →
run simulator → write output and statistics.

## 3. Design patterns used
| Pattern | Where | Why |
|---|---|---|
| Strategy | `Allocator` | swap algorithms (and the ESP32) without changing the simulator |
| Observer | `SimulationListener` | GUI, output and statistics react to events independently |
| Factory | `AllocatorFactory` | create an allocator from a name in the config |
| Immutable snapshot | `ElevatorState`, `Request` | algorithms cannot change the simulation by mistake; easy to send to the ESP32 |