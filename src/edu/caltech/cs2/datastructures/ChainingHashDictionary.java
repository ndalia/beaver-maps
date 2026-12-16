package edu.caltech.cs2.datastructures;

import edu.caltech.cs2.interfaces.ICollection;
import edu.caltech.cs2.interfaces.IDeque;
import edu.caltech.cs2.interfaces.IDictionary;

import java.util.Iterator;
import java.util.function.Supplier;

public class ChainingHashDictionary<K, V> implements IDictionary<K, V> {
    private Supplier<IDictionary<K, V>> chain;
    private IDictionary<K, V> [] hash;
    private final int MAXLOAD = 2;
    private int size;
    private int primeIDX;
    private int[] primes;

    public ChainingHashDictionary(Supplier<IDictionary<K, V>> chain) {
        this.chain = chain;
        this.primeIDX = 0;
        this.primes = new int[] {2, 5, 7, 17, 31, 67, 127, 257, 509, 1021, 2053, 4099, 8191, 16381, 32771, 65537, 131071, 262147, 399989};
        this.hash = new IDictionary[this.primes[primeIDX]];
    }

    /**
     * @param key
     * @return value corresponding to key
     */
    @Override
    public V get(K key) {
        int h = Math.abs(key.hashCode());
        IDictionary<K, V> tab = hash[h % hash.length];
        if(tab == null) return null;
        return tab.get(key);
    }

    @Override
    public V remove(K key) {
        int h = Math.abs(key.hashCode());
        IDictionary<K, V> tab = hash[h % hash.length];
        if(tab == null) return null;
        V val = tab.remove(key);
        if(val != null) this.size--;
        hash[h % hash.length] = tab;
        return val;
    }

    @Override
    public V put(K key, V value) {
        int h = Math.abs(key.hashCode());
        IDictionary<K, V> tab = hash[h % hash.length];
        if(tab == null){
            tab = this.chain.get();
            tab.put(key, value);
            hash[h % hash.length] = tab;
            size++;
            return null;
        }
        V val = tab.put(key, value);
        if(val == null) size++;
        hash[h % hash.length] = tab;
        if(this.size/hash.length >= MAXLOAD) resize();
        return val;
    }

    public void resize(){
        this.primeIDX++;
        IDictionary<K, V> [] temp = new IDictionary[this.primes[this.primeIDX]];
        for(K key : this.keys()){
            V val = this.get(key);
            int h = Math.abs(key.hashCode());
            IDictionary<K, V> tab = temp[h % temp.length];
            if(tab == null){
                tab = this.chain.get();
                tab.put(key, val);
                temp[h % temp.length] = tab;
            }
            tab.put(key, val);
            temp[h % temp.length] = tab;
        }
        this.hash = temp;
    }

    @Override
    public boolean containsKey(K key) {
        int h = Math.abs(key.hashCode());
        IDictionary<K, V> tab = hash[h % hash.length];
        if(tab == null) return false;
        return tab.containsKey(key);
    }

    /**
     * @param value
     * @return true if the HashDictionary contains a key-value pair with
     * this value, and false otherwise
     */
    @Override
    public boolean containsValue(V value) {
        return values().contains(value);
    }

    /**
     * @return number of key-value pairs in the HashDictionary
     */
    @Override
    public int size() {
        return this.size;
    }

    @Override
    public ICollection<K> keys() {
        ICollection<K> keys = new ArrayDeque<>();
        for(int i = 0; i < hash.length; i++){
            IDictionary<K, V> tab = hash[i];
            if(tab != null){
                for(K key : tab.keys()){
                    keys.add(key);
                }
            }
        }
        return keys;
    }

    @Override
    public ICollection<V> values() {
        ICollection<V> vals = new ArrayDeque<>();
        for(int i = 0; i < hash.length; i++){
            IDictionary<K, V> tab = hash[i];
            if(tab != null){
                for(V val : tab.values()){
                    vals.add(val);
                }
            }
        }
        return vals;
    }

    /**
     * @return An iterator for all entries in the HashDictionary
     */
    @Override
    public Iterator<K> iterator() {
        return new ChainingHashDictionaryIterator();
    }

    private class ChainingHashDictionaryIterator implements Iterator<K> {
        private IDeque<K> keys;

        public ChainingHashDictionaryIterator() {
            this.keys = (IDeque<K>) ChainingHashDictionary.this.keys();
        }

        public boolean hasNext() {
            return !this.keys.isEmpty();
        }

        public K next() {
            return this.keys.removeFront();
        }
    }
}
