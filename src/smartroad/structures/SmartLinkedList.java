package smartroad.structures;

import java.util.*;
import java.util.function.Consumer;

public class SmartLinkedList<T> implements Iterable<T> {
    private static class Node<T> { T data; Node<T> next; Node(T data) { this.data = data; } }
    private Node<T> head, tail; private int size;
    public void addLast(T data) { Node<T> n = new Node<>(data); if (head == null) head = tail = n; else { tail.next = n; tail = n; } size++; }
    public void addFirst(T data) { Node<T> n = new Node<>(data); n.next = head; head = n; if (tail == null) tail = n; size++; }
    public T get(int index) { if (index < 0 || index >= size) throw new IndexOutOfBoundsException(); Node<T> c = head; for (int i=0;i<index;i++) c = c.next; return c.data; }
    public boolean isEmpty() { return size == 0; }
    public int size() { return size; }
    public List<T> toList() { List<T> list = new ArrayList<>(); forEach(list::add); return list; }
    @Override public void forEach(Consumer<? super T> action) { for (Node<T> c=head; c!=null; c=c.next) action.accept(c.data); }
    @Override public Iterator<T> iterator() { return toList().iterator(); }
}
