# Real Estate System — CMPE 250 HW1

A command-driven listing system built on data structures written from scratch:
no `java.util` tree or map is used for the core storage.

## Data structures

| Class | Role |
| --- | --- |
| `AvlTree` | Self-balancing BST over the active houses, ordered by price, then size, then arrival order. Nodes carry subtree size and price sums, so ranked lookups and range sums stay `O(log n)` |
| `Myhashmap` | Hand-written hash map from house ID to `House`, keeping sold and removed IDs so they can never be reused |
| `SessionTable` | Table of open search sessions, each resumable by its `SearchID` |
| `House`, `Node`, `Session` | Records for a listing, a tree node and a search session |
| `Main_System` | Holds all state and implements the command semantics |
| `Main` | Reads the input file line by line and writes each result to the output file |

## Commands

| Command | Meaning |
| --- | --- |
| `Add <ID> <Price> <Size>` | Register a new listing; fails on a reused ID, retired ones included |
| `Remove <ID>` | Retire a listing |
| `Update <ID> <NewPrice>` | Reprice a listing, which re-ranks it in the tree |
| `Count` | Number of active listings |
| `Search <SearchID> <MaxPrice> <MinSize> <Count>` | Open a search session and return the top `Count` matches |
| `Buy <SearchID> <Index>` | Buy the listing at that index of an open session's results |
| `Close <SearchID>` | Close an open search session |
| `TotalPrice <MaxPrice> <MinSize>` | Sum of matching prices, answered from the tree's subtree sums |

## Build & run

```bash
javac src/*.java -d out
java -cp out Main input.txt output.txt
```

Both the input and the output path are required; results are written line by line in
the order the commands appear.
