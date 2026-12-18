package g04.ds;

public class AdjacencyListGraph implements Graph {

    private final DynamicArray<Integer>[] adjacency;

    @SuppressWarnings("unchecked")
    public AdjacencyListGraph(int vertices) {
        if (vertices < 0) {
            throw new IllegalArgumentException("El numero de vertices no puede ser negativo");
        }
        this.adjacency = new DynamicArray[vertices];
        for (int i = 0; i < vertices; i++) {
            this.adjacency[i] = new DynamicArray<>();
        }
    }

    @Override
    public int nVertices() {
        return adjacency.length;
    }

    @Override
    public void addEdge(int source, int destination) {
        checkVertex(source);
        checkVertex(destination);
        if (!hasEdge(source, destination)) {
            adjacency[source].add(destination);
        }
    }

    @Override
    public void removeEdge(int source, int destination) {
        checkVertex(source);
        checkVertex(destination);
        DynamicArray<Integer> neighbors = adjacency[source];
        for (int i = 0; i < neighbors.size(); i++) {
            if (neighbors.get(i) == destination) {
                neighbors.removeAt(i);
                return;
            }
        }
    }

    @Override
    public boolean hasEdge(int source, int destination) {
        checkVertex(source);
        checkVertex(destination);
        DynamicArray<Integer> neighbors = adjacency[source];
        for (int i = 0; i < neighbors.size(); i++) {
            if (neighbors.get(i) == destination) {
                return true;
            }
        }
        return false;
    }

    @Override
    public DynamicArray<Integer> outEdges(int vertex) {
        checkVertex(vertex);
        DynamicArray<Integer> neighbors = adjacency[vertex];
        DynamicArray<Integer> copy = new DynamicArray<>(Math.max(1, neighbors.size()));
        for (int i = 0; i < neighbors.size(); i++) {
            copy.add(neighbors.get(i));
        }
        return copy;
    }

    @Override
    public int outDegree(int vertex) {
        checkVertex(vertex);
        return adjacency[vertex].size();
    }

    private void checkVertex(int vertex) {
        if (vertex < 0 || vertex >= adjacency.length) {
            throw new IndexOutOfBoundsException("Vertice fuera de rango: " + vertex);
        }
    }
}