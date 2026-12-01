# Super Mario Bros. — CMPE 160 HW2

**▶ [Watch the gameplay demo](https://youtu.be/gHxj_bBb9AQ)**

A side-scrolling platformer remake with four levels, built on `StdDraw` with hand-drawn sprite animation.

## Structure

| Class | Responsibility |
| --- | --- |
| `Main` | Sets up the canvas and starts the game |
| `Game` | Main loop: input, physics step, collisions, HUD, level transitions |
| `Map` | Loads obstacles, coins, pipes and portals from `data/` and draws the world |
| `Mario` | Player state: position, velocity, jumping, crouching, sprite selection |
| `Enemy` | Enemies and their projectiles |
| `Level` | Per-level configuration and goals |

## Levels

Level layouts are data, not code — everything in `data/` is plain text, so a new level
needs no recompilation:

- `obstacles.txt` — block positions
- `coins.txt` — collectible coins
- `pipes.txt` — pipes
- `portals.txt` — portal pairs

Each level has its own objective: reach the exit, avoid mushrooms, collect every coin,
and finally dodge enemy fire on the way to the exit.

## Controls

| Key | Action |
| --- | --- |
| `A` / `D` | Walk left / right |
| `W` | Jump |
| `S` | Crouch |
| `←` `→` `↑` `↓` | Navigate menus |
| `Space` | Confirm |
| `C` | Continue |
| `R` | Restart |

## Build & run

Run from this folder so that `assets/` and `data/` resolve:

```bash
javac -cp stdlib.jar src/*.java -d out
java -cp "out;stdlib.jar" Main
```

## Report

`report/` contains the LaTeX source and the compiled PDF submitted with the assignment.
