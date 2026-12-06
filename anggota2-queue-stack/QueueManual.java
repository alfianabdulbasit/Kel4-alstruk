// [ANGGOTA 2] Queue (FIFO) buatan sendiri dengan linked list, pointer head dan tail
class QueueManual<T> {
    private static class Node<T> {
        T data;
        Node<T> next;
        Node(T data) { this.data = data; }
    }

    private Node<T> head;
    private Node<T> tail;
    private int size;

    public void enqueue(T data) {
        Node<T> baru = new Node<>(data);
        if (tail == null) {
            head = baru;
            tail = baru;
        } else {
            tail.next = baru;
            tail = baru;
        }
        size++;
    }

    public T dequeue() {
        if (head == null) return null;
        T data = head.data;
        head = head.next;
        if (head == null) tail = null;
        size--;
        return data;
    }

    public T peek() { return head == null ? null : head.data; }
    public boolean isEmpty() { return head == null; }
    public int size() { return size; }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        for (Node<T> n = head; n != null; n = n.next) {
            sb.append(n.data);
            if (n.next != null) sb.append(", ");
        }
        return sb.append("]").toString();
    }
}
