package g04.ds;

public class AdjacencyMatrixGraph implements Graph {

    private final boolean[][] matrix;

    public AdjacencyMatrixGraph(int vertices) {
        if (vertices < 0) {
            throw new IllegalArgumentException("El numero de vertices no puede ser negativo");
        }
        this.matrix = new boolean[vertices][vertices];
    }

    @Override
    public int nVertices() {
        return matrix.length;
    }

    @Override
    public void addEdge(int source, int destination) {
        checkVertex(source);
        checkVertex(destination);
        matrix[source][destination] = true;
    }

    @Override
    public void removeEdge(int source, int destination) {
        checkVertex(source);
        checkVertex(destination);
        matrix[source][destination] = false;
    }

    @Override
    public boolean hasEdge(int source, int destination) {
        checkVertex(source);
        checkVertex(destination);
        return matrix[source][destination];
    }

    @Override
    public DynamicArray<Integer> outEdges(int vertex) {
        checkVertex(vertex);
        DynamicArray<Integer> result = new DynamicArray<>();
        for (int destination = 0; destination < matrix.length; destination++) {
            if (matrix[vertex][destination]) {
                result.add(destination);
            }
        }
        return result;
    }

    @Override
    public int outDegree(int vertex) {
        checkVertex(vertex);
        int degree = 0;
        for (int destination = 0; destination < matrix.length; destination++) {
            if (matrix[vertex][destination]) {
                degree++;
            }
        }
        return degree;
    }

    private void checkVertex(int vertex) {
        if (vertex < 0 || vertex >= matrix.length) {
            throw new IndexOutOfBoundsException("Vertice fuera de rango: " + vertex);
        }
    }
}