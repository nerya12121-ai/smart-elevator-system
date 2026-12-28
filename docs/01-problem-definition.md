# Step 2 – Optimization Problem Definition

## 1. Problem description
A building has several floors and several elevators.
Passengers arrive over time. Each passenger enters a **source floor** and a
**destination floor** on a keypad (Destination Dispatch).
At that moment the system must immediately assign the passenger to one elevator.

## 2. Inputs

### Building parameters (fixed)
| Symbol | Meaning |
|---|---|
| N | number of floors (0 … N-1) |
| M | number of elevators |
| C | capacity of an elevator (max passengers) |
| t_floor | time to travel one floor (seconds) |
| t_door | time to open + close the doors at a stop (seconds) |
| t_board | time for one passenger to enter or exit (seconds) |

### Requests (arrive over time)
Each request is `r_i = (t_i, src_i, dst_i)`:
- `t_i` – time the passenger entered the request
- `src_i` – source floor
- `dst_i` – destination floor (`src_i != dst_i`)

## 3. Decision
When request `r_i` arrives, choose an elevator `e(r_i) ∈ {1 … M}`.
The decision is **final** – the passenger is told which elevator to go to.

## 4. Measured times (per passenger)
- `pickup_i` – time the passenger enters the elevator
- `arrival_i` – time the passenger exits at the destination
- **Waiting time:** `W_i = pickup_i - t_i`
- **Travel time:** `T_i = arrival_i - pickup_i`
- **Total time:** `J_i = W_i + T_i = arrival_i - t_i`

## 5. Objective
Minimize the total time of all passengers:

    minimize  Σ J_i  =  Σ (arrival_i - t_i)

Secondary metrics (reported, not optimized directly):
average and maximum waiting time, average travel time, number of stops.

## 6. Constraints
1. **Capacity:** the number of passengers inside an elevator never exceeds C.
2. **Assignment:** a passenger boards only the elevator assigned to them.
3. **No transfers:** a passenger rides from source to destination in one elevator.
4. **Physics:** an elevator moves one floor per `t_floor`; every stop costs
   `t_door` plus `t_board` per passenger entering or exiting.
5. **Direction rule:** an elevator keeps its direction while it still has stops
   ahead in that direction (standard elevator behavior).
6. **Boarding direction:** a passenger boards only when the elevator moves in
   the passenger's direction (or is idle).

## 7. Why it is hard – the "online" nature
- Future requests are **unknown** when a decision is made.
- A decision cannot be changed later.
- Therefore an optimal solution cannot be guaranteed; we design a
  **heuristic** and compare it to simple baseline methods in the simulator.
- Our heuristic: assign the new passenger to the elevator whose **marginal
    increase** in total journey time (including the delay caused to passengers
    already assigned to it) is the smallest. Details: `04-allocation-algorithm.md`.


## 8. Assumptions
- Each request represents one passenger.
- Constant elevator speed (no acceleration).
- All elevators serve all floors.
- Time is measured in seconds from the start of the simulation.