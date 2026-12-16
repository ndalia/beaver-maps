package edu.caltech.cs2.datastructures;

import edu.caltech.cs2.interfaces.IDeque;
import edu.caltech.cs2.interfaces.IQueue;
import edu.caltech.cs2.interfaces.IStack;

import java.util.Iterator;

public class ArrayDeque<E> implements IDeque<E>, IQueue<E>, IStack<E> {

    private static final int INITIAL_CAPACITY = 10;
    private static final int GROW_FACTOR = 2;
    private E[] data;
    private int capacity;
    private int start = 0;
    private int end = 0;

    public ArrayDeque () {
        this (INITIAL_CAPACITY);
    }

    public ArrayDeque (int initialCapacity) {
        this.capacity = initialCapacity;
        this.data = (E[]) new Object[initialCapacity];
    }

    /**
     * If there's only one spot left then memory increases!
     */
    private void checkCapacity() {
        if (this.size() == this.capacity - 1) {
            this.capacity = this.capacity * GROW_FACTOR;
            E[] newData = (E[])new Object[this.capacity];
            int i = this.start;
            int initSize = this.size();
            for (int j = 0; j < initSize; j ++) {
                newData[j] = this.data[i];
                i ++;
                if (i == this.data.length) i = 0;
            }
            this.data = newData;
            this.start = 0;
            this.end = initSize;
        }
    }

    @Override
    public void addBack(E e) {
        checkCapacity();
        if (this.start > 0) {
            this.start --;
        } else {
            this.start = this.data.length - 1;
        }
        this.data[this.start] = e;
    }

    @Override
    public void addFront(E e) {
        checkCapacity();
        if (this.end < this.data.length - 1) {
            this.end ++;
            this.data[this.end - 1] = e;
        } else {
            this.end = 0;
            this.data[this.data.length - 1] = e;
        }
    }

    @Override
    public E removeBack() {
        if (this.size() == 0) {
            return null;
        }
        E val = this.data[this.start];
        if (this.start == this.data.length - 1) {
            this.start = 0;
        } else {
            this.start ++;
        }
        return val;
    }

    @Override
    public E removeFront() {
        if (this.size() == 0)
            return null;

        E val = null;
        if (this.end == 0) {
            val = this.data[this.data.length - 1];
            this.end = this.data.length - 1;
        } else {
            val = this.data[this.end - 1];
            this.end --;
        }
        return val;
    }

    @Override
    public boolean enqueue(E e) {
        addFront(e);
        return true;
    }

    @Override
    public E dequeue() {
        return removeBack();
    }

    @Override
    public boolean push(E e) {
        addBack(e);
        return true;
    }

    @Override
    public E pop() {
        return removeBack();
    }

    @Override
    public E peek() {
        return peekBack();
    }

    @Override
    public E peekBack() {
        if (this.size() == 0)
            return null;
        return this.data[this.start];
    }

    @Override
    public E peekFront() {
        if (this.size() == 0)
            return null;
        if (this.end == 0) {
            return this.data[this.data.length - 1];
        }
        return this.data[end - 1];
    }

    @Override
    public Iterator<E> iterator() {
        return new ArrayDequeIterator();
    }

    private class ArrayDequeIterator implements Iterator<E> {
        private int currentIndex;

        public ArrayDequeIterator() {
            this.currentIndex = ArrayDeque.this.end - 1;
            if (this.currentIndex == -1)
                this.currentIndex = ArrayDeque.this.data.length - 1;
        }

        public boolean hasNext() {
            int bad = ArrayDeque.this.start - 1;
            if (bad == -1) bad = ArrayDeque.this.data.length - 1;
            return this.currentIndex != bad;
        }

        public E next() {
            E element = ArrayDeque.this.data[this.currentIndex];
            this.currentIndex--;
            if (this.currentIndex == -1)
                this.currentIndex = ArrayDeque.this.data.length - 1;
            return element;
        }
    }

    @Override
    public int size() {
        if (end >= start) {
            return end - start;
        }
        return end + (data.length - start);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("[");
        for (E e : this) {
            sb.append(e.toString());
            sb.append(", ");
        }
        String s = sb.toString();
        if (s.length() == 1) return "[]";
        return s.substring(0, s.length() - 2) + "]";
    }
}

