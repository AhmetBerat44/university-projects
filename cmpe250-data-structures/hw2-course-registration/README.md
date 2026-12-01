# Course Registration System — CMPE 250 HW2 (Project 2)

A course registration engine with a campus map on top of it. Every data structure here —
hash map, two kinds of heap, a treap, merge sort and the graph itself — is written from
scratch; `java.util.ArrayList` is the only library collection the assignment allowed.

The program runs in two phases:

```bash
# Phase 1 — registration only
java -cp out Main 1 testcases/p1_easy.txt output.txt

# Phase 2 — registration plus the campus map and Route queries
java -cp out Main 2 testcases/graph_easy.txt testcases/p2_easy.txt output.txt
```

## Data structures

| Class | What it is | Why it is built this way |
| --- | --- | --- |
| `Graph` | Undirected weighted campus map in compressed adjacency (CSR) form | Two shortest-path strategies, see below |
| `AppHeap` | Binary heap of applications | Each application stores its own heap index, so removing a student who drops a course is `O(log n)` instead of a linear scan. Runs as a max-heap for the waiting list and a min-heap for the enrolled list, so the weakest enrolled student and the strongest waiting one are both one peek away |
| `Schedule` | Treap keyed by `(day, start time)` | Two sessions with the same key always conflict, so the key is a total order — "is this student already busy then?" becomes a single lookup |
| `StringMap` | Hash map with separate chaining, power-of-two capacity, cached hash codes | IDs and course codes are strings; `java.util.HashMap` was off limits |
| `Sorter` | Hand-written merge sort | Stable and `O(n log n)` worst case, which the report commands rely on |
| `Application` | One student's application to one course | The same object is simultaneously a heap entry, a treap node and the carrier of the priority score — one object instead of three, which matters at ~2·10⁶ records |

## Shortest paths

`Route` asks for the walking time between two buildings, and the two cases are handled
differently on purpose:

- **Hot nodes** — course buildings and endpoints that keep coming back get a full
  distance vector computed once with **Dijkstra** and cached. The graph is undirected,
  so a cached vector of *either* endpoint answers the query. A node is promoted into
  the cache only after it has taken part in enough queries to beat the least useful
  cached vector, so one-off `Route` commands cannot evict a busy building.
- **One-off pairs** — answered with a **bidirectional Dijkstra** that stops as soon as
  the two search fronts meet, instead of sweeping the whole graph.

Connected components are labelled up front, so a query between two unreachable
buildings is rejected without any search at all. The priority queue behind both searches
is a hand-written binary heap over parallel `int` arrays.

## Admission priority

An application's score is fixed at creation:

```
score = 325 * (student department == course department) + 125 * year + gpa * 100
```

Ties are broken by application time, earliest first. When a course is full, a new
application only takes a seat if it outscores the weakest enrolled one, which is then
moved to the waiting list.

## Commands

`AddStudent`, `AddCourse`, `Apply`, `Drop`, `GetRegistrationStatus`, `GetStudent`,
`GetCourse`, `CourseOccupancy`, `StudentRegistration`, and `Route` (phase 2 only).

## Build & run

```bash
javac src/*.java -d out
java -cp out Main 2 testcases/graph_easy.txt testcases/p2_easy.txt output.txt
```

`testcases/` holds the small sample graph and inputs provided with the assignment;
the medium and hard cases are too large to keep in the repository.
