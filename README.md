# Smart Elevator System – Destination Dispatch

Ex3 – Introduction to Software Engineering (OOP / OOD)

## Goal
A system for real-time allocation of elevators in a multi-story building,
minimizing total passenger time (from request until arrival at destination).

## Components
- **Simulator** (Java) – building, elevators, time-based requests, GUI
- **Allocation algorithm** (Java, later ported to ESP32)
- **ESP32 firmware** – receives src/dst requests from the simulator over WiFi/BLE

## Project structure
- `src/main/java` – Java source code
- `src/test/java` – unit tests
- `docs/` – design documents
- `data/` – simulation config (JSON), request lists, outputs
- `esp32/` – microcontroller code

## Status
- [x] Step 1 – Project setup
- [x] Step 2 – Optimization problem definition
- [x] Step 3 – High-level design
- [x] Step 4 – Low-level design
- [x] Step 5 – Allocation algorithm design
- [x] Step 6 – Simulation parameters (JSON)
