package g04.ds;

public interface Graph {
    int nVertices();
    void addEdge(int source, int destination);
    void removeEdge(int source, int destination);
    boolean hasEdge(int source, int destination);
    DynamicArray<Integer> outEdges(int vertex);
    int outDegree(int vertex);
}