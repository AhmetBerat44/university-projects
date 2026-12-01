/**
 * Campus map: an undirected weighted graph stored in compressed adjacency form.
 *
 * Two strategies answer a walking-time query:
 *
 *   - For nodes that are asked about again and again (course buildings, and any
 *     Route endpoint that keeps coming back) a complete distance vector is
 *     computed once with Dijkstra and kept in a bounded cache. Because the graph
 *     is undirected, a cached vector of either endpoint answers the query.
 *   - Otherwise a bidirectional Dijkstra is run for that single pair. It stops as
 *     soon as the two search fronts meet, which is far cheaper than sweeping the
 *     whole graph for a one-off query.
 *
 * A node is promoted into the cache once it has been queried often enough to beat
 * the least useful cached vector, so hot buildings are never evicted by one-off
 * Route commands.
 */
public class Graph {

    static final int INF = Integer.MAX_VALUE;

    private final StringMap nodeIds = new StringMap(1 << 16);
    private String[] names = new String[1024];
    private int nodeCount;

    /* Edge list collected while reading, then converted to adjacency arrays. */
    private int[] edgeFrom = new int[1024];
    private int[] edgeTo = new int[1024];
    private int[] edgeWeight = new int[1024];
    private int edgeCount;

    private int[] adjStart;
    private int[] adjTarget;
    private int[] adjWeight;

    /* ------------------------------------------------- distance vector cache */
    /** Number of queries a node must take part in before it may be cached. */
    private static final int PROMOTE_AFTER = 3;
    /** Hard ceiling on the number of cached vectors. */
    private static final int MAX_CACHE_SLOTS = 4096;
    /** Upper bound on the memory spent on cached distance vectors. */
    private static final long CACHE_MEMORY_BUDGET = 192L * 1024 * 1024;

    private int cacheCapacity;
    private int[][] cacheDist;
    private int[] cacheNode;
    /** How many queries each cached vector has already answered. */
    private long[] cacheHits;
    private int cacheSize;
    private int[] nodeSlot;
    /** How many queries a node has taken part in, used to decide promotion. */
    private int[] queryCount;
    /** Connected component of each node; nodes in different components never meet. */
    private int[] component;

    /* ------------------------------------------------------ search scratch */
    private int[] heapNode;
    private int[] heapDist;

    private int[] distForward;
    private int[] distBackward;
    private int[] stampForward;
    private int[] stampBackward;
    private int stamp;
    private int[] heapNodeF;
    private int[] heapDistF;
    private int[] heapNodeB;
    private int[] heapDistB;

    /** Returns the id of a node, creating it when it is seen for the first time. */
    int intern(String name) {
        Object existing = nodeIds.get(name);
        if (existing != null) {
            return (Integer) existing;
        }
        if (nodeCount == names.length) {
            String[] bigger = new String[nodeCount << 1];
            System.arraycopy(names, 0, bigger, 0, nodeCount);
            names = bigger;
        }
        names[nodeCount] = name;
        nodeIds.put(name, Integer.valueOf(nodeCount));
        return nodeCount++;
    }

    /** Returns the id of an existing node, or -1 when the node is unknown. */
    int lookup(String name) {
        Object existing = nodeIds.get(name);
        return existing == null ? -1 : (Integer) existing;
    }

    void addEdge(String a, String b, int minutes) {
        int u = intern(a);
        int v = intern(b);
        if (edgeCount == edgeFrom.length) {
            int cap = edgeCount << 1;
            int[] f = new int[cap];
            int[] t = new int[cap];
            int[] w = new int[cap];
            System.arraycopy(edgeFrom, 0, f, 0, edgeCount);
            System.arraycopy(edgeTo, 0, t, 0, edgeCount);
            System.arraycopy(edgeWeight, 0, w, 0, edgeCount);
            edgeFrom = f;
            edgeTo = t;
            edgeWeight = w;
        }
        edgeFrom[edgeCount] = u;
        edgeTo[edgeCount] = v;
        edgeWeight[edgeCount] = minutes;
        edgeCount++;
    }

    /** Builds the adjacency arrays and the search scratch space. */
    void build() {
        adjStart = new int[nodeCount + 1];
        for (int i = 0; i < edgeCount; i++) {
            adjStart[edgeFrom[i]]++;
            adjStart[edgeTo[i]]++;
        }
        int running = 0;
        for (int i = 0; i < nodeCount; i++) {
            int degree = adjStart[i];
            adjStart[i] = running;
            running += degree;
        }
        adjStart[nodeCount] = running;
        adjTarget = new int[running];
        adjWeight = new int[running];
        int[] cursor = new int[nodeCount];
        System.arraycopy(adjStart, 0, cursor, 0, nodeCount);
        for (int i = 0; i < edgeCount; i++) {
            int u = edgeFrom[i];
            int v = edgeTo[i];
            int w = edgeWeight[i];
            adjTarget[cursor[u]] = v;
            adjWeight[cursor[u]] = w;
            cursor[u]++;
            adjTarget[cursor[v]] = u;
            adjWeight[cursor[v]] = w;
            cursor[v]++;
        }
        edgeFrom = null;
        edgeTo = null;
        edgeWeight = null;

        // How many full distance vectors fit into the memory budget.
        long budget = Math.min(CACHE_MEMORY_BUDGET, Runtime.getRuntime().maxMemory() / 4);
        long fitting = budget / (4L * Math.max(1, nodeCount));
        cacheCapacity = (int) Math.min(Math.min(fitting, MAX_CACHE_SLOTS), nodeCount);
        if (cacheCapacity < 8) {
            cacheCapacity = 8;
        }
        cacheDist = new int[cacheCapacity][];
        cacheNode = new int[cacheCapacity];
        cacheHits = new long[cacheCapacity];

        nodeSlot = new int[nodeCount];
        for (int i = 0; i < nodeCount; i++) {
            nodeSlot[i] = -1;
        }
        queryCount = new int[nodeCount];
        distForward = new int[nodeCount];
        distBackward = new int[nodeCount];
        stampForward = new int[nodeCount];
        stampBackward = new int[nodeCount];

        labelComponents();

        int heapCapacity = running + 2;
        heapNode = new int[heapCapacity];
        heapDist = new int[heapCapacity];
        heapNodeF = new int[heapCapacity];
        heapDistF = new int[heapCapacity];
        heapNodeB = new int[heapCapacity];
        heapDistB = new int[heapCapacity];
    }

    /** Marks every node with the id of its connected component (iterative BFS). */
    private void labelComponents() {
        component = new int[nodeCount];
        for (int i = 0; i < nodeCount; i++) {
            component[i] = -1;
        }
        int[] queue = new int[nodeCount];
        int label = 0;
        for (int root = 0; root < nodeCount; root++) {
            if (component[root] != -1) {
                continue;
            }
            component[root] = label;
            int head = 0;
            int tail = 0;
            queue[tail++] = root;
            while (head < tail) {
                int u = queue[head++];
                int end = adjStart[u + 1];
                for (int e = adjStart[u]; e < end; e++) {
                    int v = adjTarget[e];
                    if (component[v] == -1) {
                        component[v] = label;
                        queue[tail++] = v;
                    }
                }
            }
            label++;
        }
    }

    /**
     * Walking time between two node ids, or {@link #INF} when unreachable.
     * Either id may be -1, meaning that the node does not exist.
     */
    int distance(int from, int to) {
        if (from < 0 || to < 0) {
            return INF;
        }
        if (from == to) {
            return 0;
        }
        if (component[from] != component[to]) {
            return INF;
        }
        int slot = nodeSlot[from];
        if (slot >= 0) {
            cacheHits[slot]++;
            return cacheDist[slot][to];
        }
        slot = nodeSlot[to];
        if (slot >= 0) {
            cacheHits[slot]++;
            return cacheDist[slot][from];
        }
        queryCount[from]++;
        queryCount[to]++;
        int source = queryCount[from] >= queryCount[to] ? from : to;
        if (queryCount[source] >= PROMOTE_AFTER && tryPromote(source)) {
            int other = source == from ? to : from;
            return cacheDist[nodeSlot[source]][other];
        }
        return bidirectional(from, to);
    }

    /**
     * Computes and caches the full distance vector of {@code source}, unless the
     * cache is full of vectors that are more useful than this node.
     */
    private boolean tryPromote(int source) {
        int slot;
        if (cacheSize < cacheCapacity) {
            slot = cacheSize++;
        } else {
            slot = 0;
            for (int i = 1; i < cacheCapacity; i++) {
                if (cacheHits[i] < cacheHits[slot]) {
                    slot = i;
                }
            }
            if (cacheHits[slot] >= queryCount[source]) {
                return false;
            }
            nodeSlot[cacheNode[slot]] = -1;
        }
        int[] dist = cacheDist[slot];
        if (dist == null) {
            dist = new int[nodeCount];
            cacheDist[slot] = dist;
        }
        dijkstra(source, dist);
        cacheNode[slot] = source;
        cacheHits[slot] = 1;
        nodeSlot[source] = slot;
        return true;
    }

    /** Single-source Dijkstra with a lazy-deletion binary heap. */
    private void dijkstra(int source, int[] dist) {
        for (int i = 0; i < nodeCount; i++) {
            dist[i] = INF;
        }
        dist[source] = 0;
        heapNode[0] = source;
        heapDist[0] = 0;
        int heapSize = 1;
        while (heapSize > 0) {
            int topNode = heapNode[0];
            int topDist = heapDist[0];
            heapSize = popRoot(heapNode, heapDist, heapSize);
            if (topDist > dist[topNode]) {
                continue;
            }
            int end = adjStart[topNode + 1];
            for (int e = adjStart[topNode]; e < end; e++) {
                int next = adjTarget[e];
                int candidate = topDist + adjWeight[e];
                if (candidate < dist[next]) {
                    dist[next] = candidate;
                    heapSize = push(0, next, candidate, heapSize);
                }
            }
        }
    }

    /**
     * Bidirectional Dijkstra for a single pair. Both fronts grow alternately and
     * the search stops as soon as the sum of the two front keys can no longer
     * improve the best meeting point found so far.
     */
    private int bidirectional(int source, int target) {
        stamp++;
        int version = stamp;
        stampForward[source] = version;
        distForward[source] = 0;
        stampBackward[target] = version;
        distBackward[target] = 0;
        heapNodeF[0] = source;
        heapDistF[0] = 0;
        int sizeF = 1;
        heapNodeB[0] = target;
        heapDistB[0] = 0;
        int sizeB = 1;
        int best = INF;

        while (sizeF > 0 && sizeB > 0) {
            long sum = (long) heapDistF[0] + (long) heapDistB[0];
            if (sum >= best) {
                break;
            }
            if (heapDistF[0] <= heapDistB[0]) {
                int topNode = heapNodeF[0];
                int topDist = heapDistF[0];
                sizeF = popRoot(heapNodeF, heapDistF, sizeF);
                if (stampForward[topNode] != version || topDist > distForward[topNode]) {
                    continue;
                }
                int end = adjStart[topNode + 1];
                for (int e = adjStart[topNode]; e < end; e++) {
                    int next = adjTarget[e];
                    int candidate = topDist + adjWeight[e];
                    if (stampForward[next] != version || candidate < distForward[next]) {
                        stampForward[next] = version;
                        distForward[next] = candidate;
                        sizeF = push(1, next, candidate, sizeF);
                    }
                    if (stampBackward[next] == version) {
                        int through = candidate + distBackward[next];
                        if (through < best) {
                            best = through;
                        }
                    }
                }
            } else {
                int topNode = heapNodeB[0];
                int topDist = heapDistB[0];
                sizeB = popRoot(heapNodeB, heapDistB, sizeB);
                if (stampBackward[topNode] != version || topDist > distBackward[topNode]) {
                    continue;
                }
                int end = adjStart[topNode + 1];
                for (int e = adjStart[topNode]; e < end; e++) {
                    int next = adjTarget[e];
                    int candidate = topDist + adjWeight[e];
                    if (stampBackward[next] != version || candidate < distBackward[next]) {
                        stampBackward[next] = version;
                        distBackward[next] = candidate;
                        sizeB = push(2, next, candidate, sizeB);
                    }
                    if (stampForward[next] == version) {
                        int through = candidate + distForward[next];
                        if (through < best) {
                            best = through;
                        }
                    }
                }
            }
        }
        return best;
    }

    /** Removes the root of a binary min-heap and returns the new size. */
    private static int popRoot(int[] nodes, int[] dists, int size) {
        size--;
        if (size > 0) {
            int lastNode = nodes[size];
            int lastDist = dists[size];
            int index = 0;
            int half = size >>> 1;
            while (index < half) {
                int child = (index << 1) + 1;
                int right = child + 1;
                if (right < size && dists[right] < dists[child]) {
                    child = right;
                }
                if (dists[child] >= lastDist) {
                    break;
                }
                nodes[index] = nodes[child];
                dists[index] = dists[child];
                index = child;
            }
            nodes[index] = lastNode;
            dists[index] = lastDist;
        }
        return size;
    }

    /** Pushes onto heap number {@code which} (0 = plain, 1 = forward, 2 = backward). */
    private int push(int which, int node, int dist, int size) {
        int[] nodes;
        int[] dists;
        if (which == 0) {
            if (size == heapNode.length) {
                heapNode = grow(heapNode, size);
                heapDist = grow(heapDist, size);
            }
            nodes = heapNode;
            dists = heapDist;
        } else if (which == 1) {
            if (size == heapNodeF.length) {
                heapNodeF = grow(heapNodeF, size);
                heapDistF = grow(heapDistF, size);
            }
            nodes = heapNodeF;
            dists = heapDistF;
        } else {
            if (size == heapNodeB.length) {
                heapNodeB = grow(heapNodeB, size);
                heapDistB = grow(heapDistB, size);
            }
            nodes = heapNodeB;
            dists = heapDistB;
        }
        int index = size++;
        while (index > 0) {
            int parent = (index - 1) >>> 1;
            if (dists[parent] <= dist) {
                break;
            }
            nodes[index] = nodes[parent];
            dists[index] = dists[parent];
            index = parent;
        }
        nodes[index] = node;
        dists[index] = dist;
        return size;
    }

    private static int[] grow(int[] array, int size) {
        int[] bigger = new int[size << 1];
        System.arraycopy(array, 0, bigger, 0, size);
        return bigger;
    }
}
