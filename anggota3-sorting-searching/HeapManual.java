import java.util.Arrays;
import java.util.Comparator;

// [ANGGOTA 3 dan 5] Priority queue (binary heap berbasis array) buatan sendiri.
// Elemen yang "lebih kecil" menurut comparator keluar lebih dulu.
class HeapManual<T> {
    private Object[] data = new Object[16];
    private int size;
    private final Comparator<T> cmp;

    public HeapManual(Comparator<T> cmp) {
        this.cmp = cmp;
    }

    @SuppressWarnings("unchecked")
    private T at(int i) { return (T) data[i]; }

    private void tukar(int i, int j) {
        Object t = data[i];
        data[i] = data[j];
        data[j] = t;
    }

    public void offer(T x) {
        if (size == data.length) data = Arrays.copyOf(data, size * 2);
        data[size] = x;
        int i = size++;
        while (i > 0) {
            int p = (i - 1) / 2;
            if (cmp.compare(at(i), at(p)) < 0) {
                tukar(i, p);
                i = p;
            } else break;
        }
    }

    public T poll() {
        if (size == 0) return null;
        T atas = at(0);
        data[0] = data[--size];
        data[size] = null;
        int i = 0;
        while (true) {
            int l = 2 * i + 1, r = l + 1, m = i;
            if (l < size && cmp.compare(at(l), at(m)) < 0) m = l;
            if (r < size && cmp.compare(at(r), at(m)) < 0) m = r;
            if (m == i) break;
            tukar(i, m);
            i = m;
        }
        return atas;
    }

    public boolean isEmpty() { return size == 0; }
    public int size() { return size; }
}
