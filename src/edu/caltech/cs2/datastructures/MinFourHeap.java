package edu.caltech.cs2.datastructures;

import edu.caltech.cs2.interfaces.IDictionary;
import edu.caltech.cs2.interfaces.IPriorityQueue;

import java.util.Iterator;

public class MinFourHeap<E> implements IPriorityQueue<E> {

    private static final int DEFAULT_CAPACITY = 10;

    private int size;
    private PQElement<E>[] data;
    private IDictionary<E, Integer> keyToIndexMap;

    /**
     * Creates a new empty heap with DEFAULT_CAPACITY.
     */
    public MinFourHeap() {
        this.size = 0;
        this.data = new PQElement[DEFAULT_CAPACITY];
        this.keyToIndexMap = new ChainingHashDictionary<>(MoveToFrontDictionary::new);
    }

    @Override
    public void increaseKey(PQElement<E> key) {
        Integer idx = keyToIndexMap.get(key.data);
        if(idx == null) throw new IllegalArgumentException("key.data not in heap");
        data[idx] = key;
        siftDown(idx);
    }

    @Override
    public void decreaseKey(PQElement<E> key) {
        Integer idx = keyToIndexMap.get(key.data);
        if(idx == null) throw new IllegalArgumentException("key.data not in heap");
        data[idx] = key;
        siftUp(idx);
    }

    private void siftUp(int idx){
        int parent = (idx - 1)/4;
        while(idx > 0 && data[parent].priority > data[idx].priority){
            PQElement<E> temp = data[parent];
            data[parent] = data[idx];
            keyToIndexMap.put(data[parent].data, parent);
            data[idx] = temp;
            keyToIndexMap.put(data[idx].data, idx);
            idx = parent;
            parent = (idx - 1)/4;
        }
    }

    private void siftDown(int idx){
        int child1 = 4 * (idx +1);
        int child2 = 4 * (idx +1) - 1;
        int child3 = 4 * (idx +1) - 2;
        int child4 = 4 * (idx +1) - 3;
        while(child4 < this.size){
            PQElement<E> smallestChild = data[idx];
            int i = -1;
            if(data[child4].priority < smallestChild.priority && data[child4].priority < data[idx].priority){
                smallestChild = data[child4];
                i = child4;
            }
            if(child3 < size && data[child3].priority < smallestChild.priority && data[child3].priority < data[idx].priority){
                smallestChild = data[child3];
                i = child3;
            }
            if(child2 < size && data[child2].priority < smallestChild.priority && data[child2].priority < data[idx].priority){
                smallestChild = data[child2];
                i = child2;
            }
            if(child1 < size && data[child1].priority < smallestChild.priority && data[child1].priority < data[idx].priority){
                smallestChild = data[child1];
                i = child1;
            }
            if(smallestChild.equals(data[idx])) return;
            PQElement<E> temp = data[i];
            data[i] = data[idx];
            keyToIndexMap.put(data[i].data, i);
            data[idx] = temp;
            keyToIndexMap.put(data[idx].data, idx);
            idx = i;
            child1 = 4 * (idx +1);
            child2 = 4 * (idx +1) - 1;
            child3 = 4 * (idx +1) - 2;
            child4 = 4 * (idx +1) - 3;
        }
    }

    @Override
    public boolean enqueue(PQElement<E> epqElement) {
        if(keyToIndexMap.containsKey(epqElement.data)) throw new IllegalArgumentException("already there");
        if(data.length == size) resize();
        this.data[size] = epqElement;
        keyToIndexMap.put(epqElement.data, size);
        siftUp(size);
        size++;
        return true;
    }

    private void resize(){
        PQElement<E>[] temp = new PQElement[data.length * 2];
        for(int i = 0; i < data.length; i++){
            temp[i] = data[i];
        }
        this.data = temp;
    }

    @Override
    public PQElement<E> dequeue() {
        if(size == 0) return null;
        PQElement<E> val = data[0];
        data[0] = data[size-1];
        keyToIndexMap.put(data[0].data, 0);
        data[size - 1] = null;
        keyToIndexMap.remove(val.data);
        size--;
        siftDown(0);
        return val;
    }

    @Override
    public PQElement<E> peek() {
        return data[0];
    }

    @Override
    public int size() {
        return this.size;
    }

    @Override
    public Iterator<PQElement<E>> iterator() {
        return null;
    }
}