# University Projects

Boğaziçi University — Computer Engineering coursework by **Ahmet Berat Özdemir**.
Each folder is a self-contained assignment: source code, the data files it reads and, where one was required, the report.

All projects are written in **Java**, without external frameworks — the data structures
(AVL tree, treap, hash maps, heaps, queue, graph) and the game loops are implemented from scratch.

## Contents

| Project | Course | What it is | Key topics | Demo |
| --- | --- | --- | --- | --- |
| [2042: Interceptor](cmpe160-intro-to-cs/hw1-interceptor) | CMPE 160 | Top-down arcade shooter with a configurable main menu | Game loop, keyboard input, collision detection, `StdDraw` | [▶ watch](https://youtu.be/ZUcX1U3ECKY) |
| [Super Mario Bros.](cmpe160-intro-to-cs/hw2-super-mario-bros) | CMPE 160 | Side-scrolling platformer with 4 levels, coins, pipes, portals and enemies | OOP design, file-driven level data, sprite animation, physics | [▶ watch](https://youtu.be/gHxj_bBb9AQ) |
| [Pac-Man](cmpe160-intro-to-cs/hw3-pacman) | CMPE 160 | Pac-Man remake with three ghosts that chase on their own strategies | BFS pathfinding, inheritance/polymorphism, generic queue | [▶ watch](https://youtu.be/Aym0jXTzrvI) |
| [Real Estate System](cmpe250-data-structures/hw1-real-estate-system) | CMPE 250 | Command-driven listing system over custom data structures | AVL tree with subtree aggregates, custom hash map, ranked search | — |
| [Course Registration System](cmpe250-data-structures/hw2-course-registration) | CMPE 250 | Registration engine plus a campus map answering walking-time queries | Dijkstra, bidirectional Dijkstra, treap, index-aware heaps | — |

## Highlights

- **Pac-Man ghost AI** — `BFSPathFinder` runs a breadth-first search on the maze graph; `Pinky`, `Inky` and `Blinky` extend a shared abstract `Enemy` and differ only in the tile they target each tick — exact pursuit, a 60/40 mix of pursuit and random movement, and the corner nearest Pac-Man.
- **Real Estate System** — an AVL tree keyed on price, then size, then arrival order carries subtree sums and counts, so ranked search and range-sum queries stay `O(log n)`; a hand-written open-addressing hash map handles ID lookups and keeps retired IDs out of circulation.
- **Course Registration System** — two shortest-path strategies share one graph: cached Dijkstra distance vectors for buildings that are queried repeatedly, bidirectional Dijkstra for one-off pairs. Schedules live in a treap, and applications sit in heaps that know their own index, so a drop costs `O(log n)`.
- **Super Mario Bros.** — levels, obstacles, coins, pipes and portals are all loaded from plain text files, so new levels need no code change.

## Running the projects

A JDK and, for the CMPE 160 games, Princeton's `stdlib.jar` (which provides `StdDraw`) are needed:

```bash
# CMPE 160 games (run from the project folder so that assets/ and data/ resolve)
javac -cp stdlib.jar src/*.java -d out
java -cp "out;stdlib.jar" Main

# CMPE 250 real estate system
javac src/*.java -d out
java -cp out Main input.txt output.txt
```

Per-project notes are in each folder's `README.md`.
