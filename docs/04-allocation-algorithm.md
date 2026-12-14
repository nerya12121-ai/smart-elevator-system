# Step 5 – Allocation Algorithm

## 1. Goal
When a new request arrives, choose the elevator that adds the **smallest increase**
to the total passenger time (the objective from step 2).
The method is **greedy**: each decision is the best one given what is known now.

## 2. Elevator movement rule (used by the simulator and by the estimate)
An elevator follows the standard **sweep (SCAN) rule**:
- keep moving in the current direction while there are planned stops ahead;
- then reverse direction and serve the stops on the other side;
- an idle elevator starts moving toward its nearest planned stop.

## 3. Baseline: Nearest Elevator
Choose the elevator whose position is closest to the source floor.
Ties are broken by the lower elevator id.
Used only for comparison.

## 4. Smart method: Cost-Based Allocation

For every elevator `e`, estimate:

| Term | Meaning |
|---|---|
| `W` | time until `e` reaches the source floor (following the sweep rule, including planned stops on the way) |
| `T` | time from boarding until arrival at the destination (including stops on the way) |
| `D` | extra delay caused to the other passengers of `e` by the new stops |
| `P` | capacity penalty |

    cost(e) = W + T + α · D + P

The request is given to the elevator with the **lowest cost**.

### 4.1 Time of one stop

    stopTime = t_door + t_board × (passengers entering + passengers exiting)

If the floor is **already a planned stop**, the new passenger adds only `t_board`
(no extra door time). This makes the algorithm naturally **group** passengers
going from or to the same floor.

### 4.2 Delay to others (D)
A new stop that happens **before the last planned stop** of `e` delays every passenger
who is still inside or waiting for `e`:

    D = (load + pendingPickups) × (t_door + t_board)    if a new stop is added before the last stop
    D = 0                                               otherwise

### 4.3 Capacity penalty (P)
If `load + pendingPickups ≥ C`, then `P = 1,000,000` (choose this elevator only if
all elevators are full). Otherwise `P = 0`.

### 4.4 Weight α
`α` (alpha) controls how much the delay of others matters.
`α = 1` means the cost equals the increase in total passenger time.
`α` is a configuration parameter, tested with several values in the simulator.

### 4.5 Tie-break
Equal cost → the elevator with fewer planned stops → the lower id.

## 5. Pseudocode

```
allocate(request, states, now):
    best = null
    bestCost = +infinity
    for each state s in states:
        c = estimateCost(request, s, now)
        if c < bestCost or (c == bestCost and fewerStops(s, best)):
            best = s
            bestCost = c
    return best.id

estimateCost(request, s, now):
    W = timeToReach(s, request.src, request.direction)
    T = rideTime(s, request.src, request.dst)
    D = delayToOthers(s, request.src, request.dst)
    P = capacityPenalty(s)
    return W + T + ALPHA * D + P
```

## 6. Worked example
Parameters: `t_floor = 2`, `t_door = 4`, `t_board = 1`, `α = 1`.
New request at time 0: floor **0 → 7**.

| Elevator | State | W | T | D | Cost |
|---|---|---|---|---|---|
| A | floor 3, going down, stop at 1 (1 exits) | 11 | 19 | 0 | **30** |
| B | floor 6, idle, empty | 12 | 19 | 0 | 31 |
| C | floor 0, going up, 3 inside, all exit at 5 | 0 | 26 | 15 | 41 |

- **Nearest Elevator** chooses **C** (distance 0) and delays 3 passengers.
- **Cost-Based** chooses **A** (lowest cost).

## 7. Complexity
For `M` elevators with at most `S` planned stops each: **O(M × S)** per request.
This is small enough to run in real time on the ESP32.

## 8. Possible extension – peak-time parking
During `MORNING_PEAK`, an idle elevator returns to the lobby (floor 0),
because most new requests start there. Enabled by a configuration flag.