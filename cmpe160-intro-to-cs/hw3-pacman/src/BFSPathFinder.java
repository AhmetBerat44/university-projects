import java.util.ArrayList;

// * Finds the shortest path between two grid positions using Breadth-First Search (BFS)

public class BFSPathFinder {

    // Direction changes in the required priority order: UP, DOWN, LEFT, RIGHT
    private static final int[] D_ROW = {-1, 1, 0, 0};
    private static final int[] D_COL = { 0, 0,-1, 1};

    public ArrayList<Position> getFullShortestPath(Position start,
                                                   Position goal,
                                                   MapData mapData) {
        // Trivial case
        if (start.equals(goal)) {
            ArrayList<Position> path = new ArrayList<>();
            path.add(start);
            return path;
        }

        int rows = mapData.getRows();
        int cols = mapData.getCols();

        // parent[r][c] tracks how we arrived at each cell
        Position[][] parent = new Position[rows][cols];
        boolean[][] visited = new boolean[rows][cols];

        Queue<Position> queue = new Queue<>();
        queue.addQueue(start);
        visited[start.getRow()][start.getCol()] = true;

        boolean found = false;

        // BFS exploration
        while (!queue.isEmpty()) {
            Position current = queue.deletequeue();

            if (current.equals(goal)) {
                found = true;
                break;
            }

            // Expand neighbours in UP, DOWN, LEFT, RIGHT order
            for (int i = 0; i < 4; i++) {
                int nr = current.getRow() + D_ROW[i];
                int nc = current.getCol() + D_COL[i];

                if (mapData.isValidMove(nr, nc) && !visited[nr][nc]) {
                    visited[nr][nc] = true;
                    parent[nr][nc] = current;
                    queue.addQueue(new Position(nr, nc));
                }
            }
        }

        if (!found) return null;

        // Reconstruct path by walking parent pointers from goal → start
        ArrayList<Position> path = new ArrayList<>();
        Position cur = goal;
        while (cur != null && !cur.equals(start)) {
            path.add(0, cur);
            cur = parent[cur.getRow()][cur.getCol()];
        }
        path.add(0, start);

        return path;
    }
}