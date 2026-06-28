package smartroad.structures;

import java.util.*;

public class SmartQueue<T> {
    private static class Node<T> { T data; Node<T> next; Node(T data) { this.data = data; } }
    private Node<T> front, rear; private int size;
    public void enqueue(T data) { Node<T> n = new Node<>(data); if (rear == null) front = rear = n; else { rear.next = n; rear = n; } size++; }
    public T dequeue() { if (isEmpty()) throw new IllegalStateException("Cola vacía."); T d = front.data; front = front.next; if (front == null) rear = null; size--; return d; }
    public T peek() { if (isEmpty()) return null; return front.data; }
    public boolean isEmpty() { return size == 0; }
    public int size() { return size; }
    public List<T> toList() { List<T> r = new ArrayList<>(); for (Node<T> c=front;c!=null;c=c.next) r.add(c.data); return r; }
}
