// [ANGGOTA 2] Stack (LIFO) buatan sendiri dengan linked list, pointer top
class StackManual<T> {
    private static class Node<T> {
        T data;
        Node<T> bawah;
        Node(T data, Node<T> bawah) {
            this.data = data;
            this.bawah = bawah;
        }
    }

    private Node<T> top;
    private int size;

    public void push(T data) {
        top = new Node<>(data, top);
        size++;
    }

    public T pop() {
        if (top == null) return null;
        T data = top.data;
        top = top.bawah;
        size--;
        return data;
    }

    public T peek() { return top == null ? null : top.data; }
    public boolean isEmpty() { return top == null; }
    public int size() { return size; }
}
