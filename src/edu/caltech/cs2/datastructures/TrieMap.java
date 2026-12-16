package edu.caltech.cs2.datastructures;

import edu.caltech.cs2.interfaces.ICollection;
import edu.caltech.cs2.interfaces.IDeque;
import edu.caltech.cs2.interfaces.ITrieMap;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.function.Function;

public class TrieMap<A, K extends Iterable<A>, V> implements ITrieMap<A, K, V> {
    private TrieNode<A, V> root;
    private Function<IDeque<A>, K> collector;
    private int size;

    public TrieMap(Function<IDeque<A>, K> collector) {
        this.root = null;
        this.collector = collector;
        this.size = 0;
    }
    

    @Override
    public boolean isPrefix(K key) {
        if(this.isEmpty()) return false;
        TrieNode<A, V> temp = this.root;
        for(A keySplit : key){
            if(temp.pointers.containsKey(keySplit)){
                temp = temp.pointers.get(keySplit);
            }
            else{
                return false;
            }
        }
        return true;
    }

    @Override
    public IDeque<V> getCompletions(K prefix) {
        IDeque<V> completions = new ArrayDeque<>();
        if(this.root == null) return completions;
        TrieNode<A, V> temp = this.root;
        for(A keySplit : prefix){
            if(temp.pointers.containsKey(keySplit)){
                temp = temp.pointers.get(keySplit);
            }
            else{
                return completions;
            }
        }
        valuesHelper(completions, temp);
        return completions;
    }

    @Override
    public void clear() {
        this.root = null;
        this.size = 0;
    }

    @Override
    public V get(K key) {
        if(this.root == null) return null;
        TrieNode<A, V> temp = this.root;
        for(A keySplit : key){
            if(temp.pointers.containsKey(keySplit)){
                temp = temp.pointers.get(keySplit);
            }
            else{
                return null;
            }
        }
        return temp.value;
    }

    @Override
    public V remove(K key) {
        if(this.root == null) return null;
        TrieNode<A, V> temp = this.root;
        TrieNode<A, V> lastNode = null;
        A removeKey = null;
        for(A keySplit : key){
            if(temp.value != null || lastNode == null || temp.pointers.size() > 1){
                lastNode = temp;
                removeKey = keySplit;
            }
            if(temp.pointers.containsKey(keySplit)){
                temp = temp.pointers.get(keySplit);
            }
            else return null;
        }
        if(temp.pointers.size() == 0 && lastNode != null){
            lastNode.pointers.remove(removeKey);
        }
        if(size == 0){
            this.root = null;
        }
        V value = temp.value;
        if(temp != null){
            if(temp.value != null) size--;
            temp.value = null;
        }
        if(this.root.pointers.size() == 0) this.root = null;
        return value;
    }

    @Override
    public V put(K key, V value) {
        if(this.root == null){
            this.root = new TrieNode<>();
        }
        TrieNode<A, V> temp = this.root;
        for(A keySplit : key){
            if(temp.pointers.containsKey(keySplit)){
                temp = temp.pointers.get(keySplit);
            }
            else{
                TrieNode<A, V> newNode = new TrieNode<>();
                temp.pointers.put(keySplit, newNode);
                temp = newNode;
            }
        }
        V val = temp.value;
        if(val == null) this.size++;
        temp.value = value;
        return val;
    }

    @Override
    public boolean containsKey(K key) {
        return (this.get(key) != null);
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
        if(this.root == null) return keys;
        keysHelper(keys, this.root, new ArrayDeque<A>());
        return keys;
    }

    public void keysHelper(ICollection<K> keys, TrieNode<A, V> node, IDeque<A> key){
        for(A child : node.pointers.keySet()){
            key.addBack(child);
            if(node.pointers.get(child).value != null){
                keys.add(this.collector.apply(key));
            }
            keysHelper(keys, node.pointers.get(child), key);
            key.removeBack();
        }

    }

    @Override
    public ICollection<V> values() {
        ICollection<V> vals = new ArrayDeque<>();
        if(this.root == null) return vals;
        valuesHelper(vals, this.root);
        return vals;
    }

    public void valuesHelper(ICollection<V> vals, TrieNode<A, V> node){
        if(node.value != null) vals.add(node.value);
        for(A child : node.pointers.keySet()){
            valuesHelper(vals, node.pointers.get(child));
        }
    }

    @Override
    public Iterator<K> iterator() {
        return new TrieMapIterator();
    }

    private class TrieMapIterator implements Iterator<K> {
        private IDeque<K> keys;

        public TrieMapIterator() {
             this.keys = (IDeque<K>) TrieMap.this.keys();
        }

        public boolean hasNext() {
            return !this.keys.isEmpty();
        }

        public K next() {
            return this.keys.removeFront();
        }
    }
    
    private static class TrieNode<A, V> {
        public final Map<A, TrieNode<A, V>> pointers;
        public V value;

        public TrieNode() {
            this(null);
        }

        public TrieNode(V value) {
            this.pointers = new HashMap<>();
            this.value = value;
        }

        @Override
        public String toString() {
            StringBuilder b = new StringBuilder();
            if (this.value != null) {
                b.append("[" + this.value + "]-> {\n");
                this.toString(b, 1);
                b.append("}");
            }
            else {
                this.toString(b, 0);
            }
            return b.toString();
        }

        private String spaces(int i) {
            StringBuilder sp = new StringBuilder();
            for (int x = 0; x < i; x++) {
                sp.append(" ");
            }
            return sp.toString();
        }

        protected boolean toString(StringBuilder s, int indent) {
            boolean isSmall = this.pointers.entrySet().size() == 0;

            for (Map.Entry<A, TrieNode<A, V>> entry : this.pointers.entrySet()) {
                A idx = entry.getKey();
                TrieNode<A, V> node = entry.getValue();

                if (node == null) {
                    continue;
                }

                V value = node.value;
                s.append(spaces(indent) + idx + (value != null ? "[" + value + "]" : ""));
                s.append("-> {\n");
                boolean bc = node.toString(s, indent + 2);
                if (!bc) {
                    s.append(spaces(indent) + "},\n");
                }
                else if (s.charAt(s.length() - 5) == '-') {
                    s.delete(s.length() - 5, s.length());
                    s.append(",\n");
                }
            }
            if (!isSmall) {
                s.deleteCharAt(s.length() - 2);
            }
            return isSmall;
        }
    }
}
