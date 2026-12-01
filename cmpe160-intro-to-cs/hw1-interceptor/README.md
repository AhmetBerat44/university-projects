# 2042: Interceptor — CMPE 160 HW1

**▶ [Watch the gameplay demo](https://youtu.be/ZUcX1U3ECKY)**

A top-down arcade shooter written in a single file with Princeton's `StdDraw` library.

## What it does

- A main menu where the frame rate and the ship's speed can be tuned before the game starts.
- The player's interceptor moves in four directions and fires bullets upwards.
- Enemies descend; bullets and enemies are tracked in parallel arrays with an "active" flag, so slots are reused instead of reallocated.
- Collision detection between bullets and enemies, and between enemies and the player.

## Controls

| Key | Action |
| --- | --- |
| `←` `↑` `→` `↓` | Move the interceptor |
| `Space` | Shoot |
| `A` / `D` | Decrease / increase FPS (menu) |
| `Q` / `E` | Decrease / increase speed (menu) |
| `Enter` | Start the game |

## Build & run

```bash
javac -cp stdlib.jar src/Main.java -d out
java -cp "out;stdlib.jar" Main
```

`stdlib.jar` is Princeton's standard library, which provides `StdDraw`.
