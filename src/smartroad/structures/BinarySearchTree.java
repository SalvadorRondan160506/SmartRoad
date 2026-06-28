package smartroad.structures;

import java.util.*;

public class BinarySearchTree<T extends Comparable<T>> {
    private static class Node<T> { T data; Node<T> left, right; Node(T data) { this.data = data; } }
    private Node<T> root; private int size;
    public void insert(T data) { root = insert(root, data); }
    private Node<T> insert(Node<T> n, T data) { if (n == null) { size++; return new Node<>(data); } int cmp = data.compareTo(n.data); if (cmp < 0) n.left = insert(n.left, data); else if (cmp > 0) n.right = insert(n.right, data); else n.data = data; return n; }
    public T search(T key) { Node<T> c = root; while (c != null) { int cmp = key.compareTo(c.data); if (cmp == 0) return c.data; c = cmp < 0 ? c.left : c.right; } return null; }
    public List<T> inOrder() { List<T> r = new ArrayList<>(); inOrder(root, r); return r; }
    private void inOrder(Node<T> n, List<T> r) { if (n == null) return; inOrder(n.left, r); r.add(n.data); inOrder(n.right, r); }
    public int size() { return size; }
}
