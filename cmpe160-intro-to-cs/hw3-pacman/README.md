# Pac-Man — CMPE 160 HW3

**▶ [Watch the gameplay demo](https://youtu.be/Aym0jXTzrvI)**

A Pac-Man remake whose three ghosts each chase the player with a different strategy,
all driven by one shared breadth-first search over the maze.

## Ghost AI

`BFSPathFinder` treats the maze as an unweighted graph and runs BFS from a ghost to a
target tile, returning the first step of a shortest path. The ghosts inherit from the
abstract `Enemy` class and override only *which tile they aim at*:

| Ghost | Target |
| --- | --- |
| `Pinky` | Pac-Man's exact tile — relentless direct pursuit |
| `Inky` | Pac-Man's tile 60% of the time, a random walkable neighbour the other 40% — unpredictable |
| `Blinky` | Whichever map corner is currently closest to Pac-Man, cutting off the escape route |

`Queue<T>` is a generic linked queue written for this assignment and used as the BFS frontier —
no `java.util` collections in the search.

## Structure

| Class | Responsibility |
| --- | --- |
| `Main` | Loads the map, wires up entities, drives the ~16 ms frame loop |
| `Game` | Game state: input, movement, pellet collection, lives, win/lose |
| `GameRenderer` | All drawing: maze, animated sprites, HUD, Ready / Game Over screens |
| `MapData` | Immutable parsed map: walls, pellets and the starting tiles |
| `Player` | Pac-Man's position and buffered direction changes |
| `Enemy` + `Blinky` / `Pinky` / `Inky` | Ghost base class and the three strategies |
| `BFSPathFinder`, `Queue`, `Position` | Pathfinding and supporting types |

## Controls

`←` `↑` `→` `↓` steer Pac-Man.

## Maps

`data/map.txt` is the full maze and `data/smallmap.txt` a smaller one; `tests/` holds extra
maps used to check edge cases in parsing and pathfinding.

## Build & run

Run from this folder so that `assets/` and `data/` resolve:

```bash
javac -cp stdlib.jar src/*.java -d out
java -cp "out;stdlib.jar" Main
```

Note: `Main.java` is written as a compact source file (an implicitly declared class),
so it needs a recent JDK — JDK 25+, or JDK 21–24 with `--enable-preview`.
