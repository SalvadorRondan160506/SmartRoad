package smartroad.structures;

import java.util.*;

public class AVLTree<T extends Comparable<T>> {
    private static class Node<T> { T data; Node<T> left,right; int height=1; Node(T data){this.data=data;} }
    private Node<T> root; private int size;
    public void insert(T data) { root = insert(root, data); }
    private Node<T> insert(Node<T> n, T data) {
        if (n == null) { size++; return new Node<>(data); }
        int cmp = data.compareTo(n.data);
        if (cmp < 0) n.left = insert(n.left, data); else if (cmp > 0) n.right = insert(n.right, data); else { n.data = data; return n; }
        update(n); return balance(n);
    }
    public T search(T key) { Node<T> c=root; while(c!=null){ int cmp=key.compareTo(c.data); if(cmp==0)return c.data; c=cmp<0?c.left:c.right;} return null; }
    private int h(Node<T> n){return n==null?0:n.height;} private void update(Node<T> n){n.height=1+Math.max(h(n.left),h(n.right));} private int bf(Node<T> n){return h(n.left)-h(n.right);} 
    private Node<T> balance(Node<T> n){ int b=bf(n); if(b>1){ if(bf(n.left)<0)n.left=rotateLeft(n.left); return rotateRight(n);} if(b<-1){ if(bf(n.right)>0)n.right=rotateRight(n.right); return rotateLeft(n);} return n; }
    private Node<T> rotateRight(Node<T> y){ Node<T>x=y.left,t=x.right; x.right=y; y.left=t; update(y); update(x); return x; }
    private Node<T> rotateLeft(Node<T> x){ Node<T>y=x.right,t=y.left; y.left=x; x.right=t; update(x); update(y); return y; }
    public List<T> inOrder(){ List<T>r=new ArrayList<>(); inOrder(root,r); return r; } private void inOrder(Node<T>n,List<T>r){ if(n==null)return; inOrder(n.left,r); r.add(n.data); inOrder(n.right,r); }
    public int size(){return size;} public int height(){return h(root);} 
}
