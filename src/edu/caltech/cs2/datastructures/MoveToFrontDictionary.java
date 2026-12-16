package edu.caltech.cs2.datastructures;

import edu.caltech.cs2.interfaces.ICollection;
import edu.caltech.cs2.interfaces.IDictionary;

import java.util.Iterator;

public class MoveToFrontDictionary<K, V> implements IDictionary<K,V> {
    private static class Node<K, V> {
        private final V value;
        private final K key;
        private Node<K, V> next;

        public Node(V value, K key) {
            this.value = value;
            this.next = null;
            this.key = key;
        }

        public Node(V value, K key, Node<K, V> next) {
            this.value = value;
            this.next = next;
            this.key = key;
        }
    }
    private Node<K, V> head;
    private int size;

    public MoveToFrontDictionary() {
        this.head = null;
        this.size = 0;
    }

    @Override
    public V remove(K key) {
        if(this.head == null) return null;
        Node<K, V> prev = null;
        Node<K, V> temp = this.head;
        if(this.head.key.equals(key)){
            V val = this.head.value;
            this.head = this.head.next;
            this.size--;
            return val;
        }
        while(temp != null){
            if(temp.key.equals(key)){
                V val = temp.value;
                prev.next = temp.next;
                this.size--;
                return val;
            }
            prev = temp;
            temp = temp.next;
        }
        return null;
    }

    @Override
    public V put(K key, V value) {
        if(this.head == null){
            this.head = new Node<>(value, key);
            this.size++;
            return null;
        }
        V val = remove(key);
        this.size++;
        Node<K, V> temp = new Node<>(value, key, this.head);
        this.head = temp;
        return val;
    }

    @Override
    public boolean containsKey(K key) {
        return this.get(key) != null;
    }

    @Override
    public boolean containsValue(V value) {
        return this.values().contains(value);
    }

    @Override
    public int size() {
        return this.size;
    }

    @Override
    public ICollection<K> keys() {
        ICollection<K> keys = new ArrayDeque<>();
        if(this.head == null) return keys;
        Node<K, V> temp = this.head;
        while(temp != null){
            keys.add(temp.key);
            temp = temp.next;
        }
        return keys;
    }

    @Override
    public ICollection<V> values() {
        ICollection<V> values = new ArrayDeque<>();
        if(this.head == null) return values;
        Node<K, V> temp = this.head;
        while(temp != null){
            values.add(temp.value);
            temp = temp.next;
        }
        return values;
    }

    public V get(K key) {
        if(this.head == null) return null;
        V val = remove(key);
        if(val != null){
            Node<K,V> temp = new Node<>(val, key);
            temp.next = this.head;
            this.head = temp;
            this.size++;
        }
        return val;
    }

    @Override
    public Iterator<K> iterator() {
        return new MoveToFrontDictionaryIterator();
    }

    private class MoveToFrontDictionaryIterator implements Iterator<K> {
        private Node<K, V> curr;

        public MoveToFrontDictionaryIterator() {
            this.curr = MoveToFrontDictionary.this.head;
        }

        public boolean hasNext() {
            return this.curr != null;
        }

        public K next() {
            K key = this.curr.key;
            this.curr = this.curr.next;
            return key;
        }
    }

}
