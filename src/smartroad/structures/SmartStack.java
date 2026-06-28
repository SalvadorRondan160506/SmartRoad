package smartroad.structures;

import java.util.*;

public class SmartStack<T> {
    private static class Node<T> { T data; Node<T> next; Node(T data) { this.data = data; } }
    private Node<T> top; private int size;
    public void push(T data) { Node<T> n = new Node<>(data); n.next = top; top = n; size++; }
    public T pop() { if (isEmpty()) throw new IllegalStateException("Pila vacía."); T d = top.data; top = top.next; size--; return d; }
    public T peek() { return top == null ? null : top.data; }
    public boolean isEmpty() { return size == 0; }
    public int size() { return size; }
    public List<T> toList() { List<T> r = new ArrayList<>(); for(Node<T> c=top;c!=null;c=c.next) r.add(c.data); return r; }
}
