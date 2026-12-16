package edu.caltech.cs2.datastructures;

import edu.caltech.cs2.interfaces.IDictionary;
import edu.caltech.cs2.interfaces.IGraph;
import edu.caltech.cs2.interfaces.ISet;

public class Graph<V, E> implements IGraph<V, E> {
    IDictionary<V, ChainingHashDictionary<V, E>> graph;
    public Graph(){
        graph = new ChainingHashDictionary<>(MoveToFrontDictionary::new);
    }

    @Override
    public boolean addVertex(V vertex) {
        if(graph.containsKey(vertex)) return false;
        graph.put(vertex, new ChainingHashDictionary<>(MoveToFrontDictionary::new));
        return true;
    }

    @Override
    public boolean addEdge(V src, V dest, E e) {
        if(!graph.containsKey(src)||!graph.containsKey(dest)) throw new IllegalArgumentException();
        boolean val = !graph.get(src).containsKey(dest);
        graph.get(src).put(dest, e);
        return val;
    }

    @Override
    public boolean addUndirectedEdge(V n1, V n2, E e) {
        if(!graph.containsKey(n1)||!graph.containsKey(n2)) throw new IllegalArgumentException();
        boolean val = !graph.get(n1).containsKey(n2) && !graph.get(n2).containsKey(n1);
        graph.get(n1).put(n2, e);
        graph.get(n2).put(n1, e);
        return val;
    }

    @Override
    public boolean removeEdge(V src, V dest) {
        if(!graph.containsKey(src)||!graph.containsKey(dest)) throw new IllegalArgumentException();
        if(!graph.get(src).containsKey(dest)) return false;
        graph.get(src).remove(dest);
        return true;
    }

    @Override
    public ISet<V> vertices() {
        return new ChainingHashSet<>(graph.keys());
    }

    @Override
    public E adjacent(V i, V j) {
        if(!graph.containsKey(i)||!graph.containsKey(j)) throw new IllegalArgumentException();
        E val = graph.get(i).get(j);
        return val;
    }

    @Override
    public ISet<V> neighbors(V vertex) {
        if(!graph.containsKey(vertex)) throw new IllegalArgumentException();
        return new ChainingHashSet<>(graph.get(vertex).keys());
    }
}