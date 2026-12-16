package edu.caltech.cs2.datastructures;

import edu.caltech.cs2.interfaces.IDeque;
import edu.caltech.cs2.interfaces.IQueue;
import edu.caltech.cs2.interfaces.IStack;

import java.util.Iterator;


public class LinkedDeque<E> implements IDeque<E>, IQueue<E>, IStack<E> {
    private Node<E> head;
    private Node<E> tail;
    private int size;

    private static class Node<E> {
        private final E value;
        private Node<E> next;
        private Node<E> last;

        public Node(E value) {
            this (value, null, null);
        }

        public Node(E value, Node<E> next, Node<E> last) {
            this.value = value;
            this.next = next;
            this.last = last;
        }

        public E getValue() {
            return value;
        }

        public Node<E> getNext() {
            return next;
        }

        public Node<E> getLast() {
            return last;
        }

        public void setNext(Node<E> next) {
            this.next = next;
        }

        public void setLast(Node<E> last) {
            this.last = last;
        }
    }

    public LinkedDeque () {
        this.head = null;
        this.tail = null;
        this.size = 0;
    }

    @Override
    public void addFront(E e) {
        Node<E> added = new Node<E>(e, this.head, null);
        if (this.head != null)
            this.head.setLast(added);
        else
            this.tail = added;
        this.head = added;
        this.size ++;
    }

    @Override
    public void addBack(E e) {
        Node<E> added = new Node<E>(e, null, this.tail);
        if (this.tail != null)
            this.tail.setNext(added);
        else
            this.head = added;
        this.tail = added;
        this.size ++;
    }

    @Override
    public E removeFront() {
        if (this.size() == 0) {
            return null;
        }
        E val = this.head.getValue();
        this.head = this.head.getNext();
        if (this.head == null) {
            this.tail = null;
        } else {
            this.head.setLast(null);
        }
        this.size --;
        return val;
    }

    @Override
    public E removeBack() {
        if (this.size() == 0) {
            return null;
        }
        E val = this.tail.getValue();
        this.tail = this.tail.getLast();
        if (this.tail == null) {
            this.head = null;
        } else {
            this.tail.setNext(null);
        }
        this.size --;
        return val;
    }

    @Override
    public boolean enqueue(E e) {
        addBack(e);
        return true;
    }

    @Override
    public E dequeue() {
        return removeFront();
    }

    @Override
    public boolean push(E e) {
        addFront(e);
        return true;
    }

    @Override
    public E pop() {
        return removeFront();
    }

    @Override
    public E peek() {
        return peekFront();
    }

    @Override
    public E peekFront() {
        if (this.size() == 0)
            return null;
        return this.head.getValue();
    }

    @Override
    public E peekBack() {
        if (this.size() == 0)
            return null;
        return this.tail.getValue();
    }

    @Override
    public Iterator<E> iterator() {
        return new LinkedDequeIterator();
    }

    private class LinkedDequeIterator implements Iterator<E> {
        private Node<E> currentNode;

        public LinkedDequeIterator() {
            this.currentNode = LinkedDeque.this.head;
        }

        public boolean hasNext() {
            return this.currentNode != null;
        }

        public E next() {
            E element = this.currentNode.getValue();
            this.currentNode = this.currentNode.getNext();
            return element;
        }
    }

    @Override
    public int size() {
        return this.size;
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

