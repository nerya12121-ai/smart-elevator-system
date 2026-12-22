# Step 6 – Simulation Parameters (JSON)

The simulation is configured by one JSON file (default: `data/config.json`).
This format is our proposal for the class-wide agreed format.

## 1. Example

See [`data/config.json`](../data/config.json).

## 2. Fields

### `simulation`

| Field         | Type    | Unit | Allowed values | Meaning                                                                                |
|---------------|---------|------|----------------|----------------------------------------------------------------------------------------|
| `name`        | string  | –    | any            | scenario name for reports                                                              |
| `durationSec` | number  | s    | > 0            | requests are generated during this time; the run continues until all passengers arrive |
| `timeStepSec` | number  | s    | 0.1 – 1        | simulation clock step                                                                  |
| `randomSeed`  | integer | –    | any            | same seed → same request list                                                          |

### `building`

| Field        | Type    | Unit | Allowed values | Meaning                      |
|--------------|---------|------|----------------|------------------------------|
| `floors`     | integer | –    | ≥ 2            | number of floors N (0 … N-1) |
| `lobbyFloor` | integer | –    | 0 … N-1        | main entrance floor          |
| `elevators`  | integer | –    | ≥ 1            | number of elevators M        |

### `elevator`

| Field                      | Type             | Unit    | Allowed values           | Meaning                                          |
|----------------------------|------------------|---------|--------------------------|--------------------------------------------------|
| `capacityPersons`          | integer          | persons | ≥ 1                      | capacity C                                       |
| `floorTravelTimeSec`       | number           | s       | > 0                      | time to travel one floor (t_floor)               |
| `doorTimeSec`              | number           | s       | ≥ 0                      | open + close time per stop (t_door)              |
| `boardingTimePerPersonSec` | number           | s       | ≥ 0                      | time per passenger entering or exiting (t_board) |
| `initialFloors`            | list of integers | –       | length = M, each 0 … N-1 | starting floor of each elevator                  |

### `traffic`

| Field               | Type   | Unit         | Allowed values                                     | Meaning                                                              |
|---------------------|--------|--------------|----------------------------------------------------|----------------------------------------------------------------------|
| `profile`           | string | –            | `UNIFORM`, `MORNING_PEAK`, `EVENING_PEAK`, `LUNCH` | traffic pattern                                                      |
| `arrivalRatePerMin` | number | requests/min | > 0                                                | average number of new requests per minute                            |
| `lobbyShare`        | number | –            | 0 … 1                                              | share of requests from the lobby (morning) or to the lobby (evening) |

### `algorithm`

| Field         | Type    | Unit | Allowed values              | Meaning                                                |
|---------------|---------|------|-----------------------------|--------------------------------------------------------|
| `name`        | string  | –    | `nearest`, `smart`, `esp32` | which allocator to use                                 |
| `alpha`       | number  | –    | ≥ 0                         | weight of the delay to other passengers                |
| `peakParking` | boolean | –    | `true`, `false`             | idle elevators return to the lobby during morning peak |

### `esp32`

| Field       | Type    | Unit | Allowed values | Meaning                             |
|-------------|---------|------|----------------|-------------------------------------|
| `host`      | string  | –    | IP address     | address of the ESP32 on the network |
| `port`      | integer | –    | 1024 – 65535   | TCP port of the ESP32 server        |
| `timeoutMs` | integer | ms   | > 0            | maximum wait for an answer          |

### `output`

| Field          | Type   | Unit | Allowed values | Meaning                                |
|----------------|--------|------|----------------|----------------------------------------|
| `requestsFile` | string | –    | file path      | request list (input of the simulation) |
| `outputFile`   | string | –    | file path      | allocation and stop log (output)       |

### `gui`

| Field     | Type    | Unit        | Allowed values  | Meaning                   |
|-----------|---------|-------------|-----------------|---------------------------|
| `enabled` | boolean | –           | `true`, `false` | show the graphical window |
| `speed`   | number  | × real time | > 0             | animation speed           |

## 3. Validation

When loading, `SimulationConfig.load()` rejects the file with a clear error message if:

- a required field is missing or has the wrong type;
- a value is outside its allowed range;
- the length of `initialFloors` is different from `elevators`.