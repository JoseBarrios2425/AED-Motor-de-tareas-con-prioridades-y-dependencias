package g04.ds;

public class TaskGraph {

    public static final byte WHITE = 0;
    public static final byte GRAY = 1;
    public static final byte BLACK = 2;

    private static class Frame {
        final int vertex;
        final DynamicArray<Integer> neighbors;
        int nextIndex;

        Frame(int vertex, DynamicArray<Integer> neighbors) {
            this.vertex = vertex;
            this.neighbors = neighbors;
            this.nextIndex = 0;
        }
    }

    private final Graph graph;
    private int lastEnqueued;
    private DynamicArray<Integer> lastOrder = new DynamicArray<>();

    private byte[] lastColors = new byte[0];
    private DynamicArray<Integer> lastEntryOrder = new DynamicArray<>();
    private DynamicArray<Integer> lastExitOrder = new DynamicArray<>();
    private int lastMaxDepth;
    private int lastEdgesScanned;
    private int lastComponentCount;

    public TaskGraph(Graph graph) {
        if (graph == null) {
            throw new IllegalArgumentException("El grafo no puede ser nulo");
        }
        this.graph = graph;
    }

    public int nVertices() {
        return graph.nVertices();
    }

    public void addEdge(int source, int destination) {
        graph.addEdge(source, destination);
    }

    public void removeEdge(int source, int destination) {
        graph.removeEdge(source, destination);
    }

    public boolean hasEdge(int source, int destination) {
        return graph.hasEdge(source, destination);
    }

    public DynamicArray<Integer> outEdges(int vertex) {
        return graph.outEdges(vertex);
    }

    public int outDegree(int vertex) {
        return graph.outDegree(vertex);
    }

    public void addUndirectedEdge(int a, int b) {
        checkVertex(a);
        checkVertex(b);
        graph.addEdge(a, b);
        graph.addEdge(b, a);
    }

    public void removeUndirectedEdge(int a, int b) {
        checkVertex(a);
        checkVertex(b);
        graph.removeEdge(a, b);
        graph.removeEdge(b, a);
    }

    public int[] findBlockers(int source) {
        int n = graph.nVertices();
        checkVertex(source);

        int[] distance = new int[n];
        for (int i = 0; i < n; i++) {
            distance[i] = -1;
        }

        ArrayQueue<Integer> queue = new ArrayQueue<>();
        lastOrder = new DynamicArray<>();
        lastEnqueued = 0;

        distance[source] = 0;
        queue.add(source);
        lastEnqueued++;

        while (!queue.isEmpty()) {
            int u = queue.remove();
            lastOrder.add(u);
            DynamicArray<Integer> neighbors = graph.outEdges(u);
            for (int i = 0; i < neighbors.size(); i++) {
                int v = neighbors.get(i);
                if (distance[v] == -1) {
                    distance[v] = distance[u] + 1;
                    queue.add(v);
                    lastEnqueued++;
                }
            }
        }
        return distance;
    }

    public int lastEnqueued() {
        return lastEnqueued;
    }

    public DynamicArray<Integer> lastOrder() {
        return lastOrder;
    }

    public boolean checkCycles() {
        return checkCyclesRecursive();
    }

    public boolean checkCyclesRecursive() {
        int n = graph.nVertices();
        byte[] color = new byte[n];
        DynamicArray<Integer> entry = new DynamicArray<>(Math.max(1, n));
        DynamicArray<Integer> exit = new DynamicArray<>(Math.max(1, n));
        boolean[] cycleFound = new boolean[1];
        int[] stats = new int[2]; // [0] = maxDepth, [1] = edgesScanned

        for (int v = 0; v < n; v++) {
            if (color[v] == WHITE) {
                dfsVisit(v, color, entry, exit, cycleFound, 1, stats);
            }
        }

        saveDfsTrace(color, entry, exit, stats[0], stats[1]);
        return cycleFound[0];
    }

    private void dfsVisit(
            int u,
            byte[] color,
            DynamicArray<Integer> entry,
            DynamicArray<Integer> exit,
            boolean[] cycleFound,
            int depth,
            int[] stats
    ) {
        color[u] = GRAY;
        entry.add(u);
        if (depth > stats[0]) {
            stats[0] = depth;
        }

        DynamicArray<Integer> neighbors = graph.outEdges(u);
        for (int i = 0; i < neighbors.size(); i++) {
            stats[1]++;
            int v = neighbors.get(i);
            if (color[v] == WHITE) {
                dfsVisit(v, color, entry, exit, cycleFound, depth + 1, stats);
            } else if (color[v] == GRAY) {
                cycleFound[0] = true;
            }
        }

        color[u] = BLACK;
        exit.add(u);
    }

    public boolean checkCyclesIterative() {
        int n = graph.nVertices();
        byte[] color = new byte[n];
        DynamicArray<Integer> entry = new DynamicArray<>(Math.max(1, n));
        DynamicArray<Integer> exit = new DynamicArray<>(Math.max(1, n));
        DynamicArray<Frame> stack = new DynamicArray<>(Math.max(1, n));
        boolean cycleFound = false;
        int maxDepth = 0;
        int edgesScanned = 0;

        for (int start = 0; start < n; start++) {
            if (color[start] != WHITE) {
                continue;
            }
            color[start] = GRAY;
            entry.add(start);
            stack.add(new Frame(start, graph.outEdges(start)));
            if (stack.size() > maxDepth) {
                maxDepth = stack.size();
            }

            while (!stack.isEmpty()) {
                Frame top = stack.get(stack.size() - 1);
                if (top.nextIndex < top.neighbors.size()) {
                    int v = top.neighbors.get(top.nextIndex);
                    top.nextIndex++;
                    edgesScanned++;
                    if (color[v] == WHITE) {
                        color[v] = GRAY;
                        entry.add(v);
                        stack.add(new Frame(v, graph.outEdges(v)));
                        if (stack.size() > maxDepth) {
                            maxDepth = stack.size();
                        }
                    } else if (color[v] == GRAY) {
                        cycleFound = true;
                    }
                } else {
                    color[top.vertex] = BLACK;
                    exit.add(top.vertex);
                    stack.removeLast();
                }
            }
        }

        saveDfsTrace(color, entry, exit, maxDepth, edgesScanned);
        return cycleFound;
    }

    public int[] connectedComponents() {
        int n = graph.nVertices();
        AdjacencyListGraph undirected = new AdjacencyListGraph(n);
        for (int u = 0; u < n; u++) {
            DynamicArray<Integer> neighbors = graph.outEdges(u);
            for (int i = 0; i < neighbors.size(); i++) {
                int v = neighbors.get(i);
                undirected.addEdge(u, v);
                undirected.addEdge(v, u);
            }
        }

        int[] label = new int[n];
        for (int i = 0; i < n; i++) {
            label[i] = -1;
        }

        DynamicArray<Integer> stack = new DynamicArray<>(Math.max(1, n));
        int components = 0;

        for (int start = 0; start < n; start++) {
            if (label[start] != -1) {
                continue;
            }
            label[start] = components;
            stack.add(start);
            while (!stack.isEmpty()) {
                int u = stack.removeLast();
                DynamicArray<Integer> neighbors = undirected.outEdges(u);
                for (int i = 0; i < neighbors.size(); i++) {
                    int v = neighbors.get(i);
                    if (label[v] == -1) {
                        label[v] = components;
                        stack.add(v);
                    }
                }
            }
            components++;
        }

        lastComponentCount = components;
        return label;
    }

    public byte[] lastColors() {
        return lastColors;
    }

    public DynamicArray<Integer> lastEntryOrder() {
        return lastEntryOrder;
    }

    public DynamicArray<Integer> lastExitOrder() {
        return lastExitOrder;
    }

    public int lastMaxDepth() {
        return lastMaxDepth;
    }

    public int lastEdgesScanned() {
        return lastEdgesScanned;
    }

    public int lastComponentCount() {
        return lastComponentCount;
    }

    private void saveDfsTrace(
            byte[] color,
            DynamicArray<Integer> entry,
            DynamicArray<Integer> exit,
            int maxDepth,
            int edgesScanned
    ) {
        this.lastColors = color;
        this.lastEntryOrder = entry;
        this.lastExitOrder = exit;
        this.lastMaxDepth = maxDepth;
        this.lastEdgesScanned = edgesScanned;
    }

    private void checkVertex(int vertex) {
        if (vertex < 0 || vertex >= graph.nVertices()) {
            throw new IndexOutOfBoundsException("Vertice fuera de rango: " + vertex);
        }
    }
}