import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

// [ANGGOTA 3] Merge sort manual, binary search manual, dan heap untuk peringkat teratas
class LayananKlasemenDanCari {
    // Poin terbesar dulu, lalu selisih skor, lalu nama A-Z
    static final Comparator<Tim> URUTAN_KLASEMEN = (a, b) -> {
        if (a.getPoin() != b.getPoin()) return Integer.compare(b.getPoin(), a.getPoin());
        if (a.getSelisihSkor() != b.getSelisihSkor()) return Integer.compare(b.getSelisihSkor(), a.getSelisihSkor());
        return a.getNama().compareToIgnoreCase(b.getNama());
    };

    static final Comparator<Tim> URUTAN_ID = (a, b) -> a.getId().compareToIgnoreCase(b.getId());

    // Merge sort rekursif, stabil, O(n log n)
    public List<Tim> mergeSort(List<Tim> sumber, Comparator<Tim> cmp) {
        if (sumber.size() <= 1) return new ArrayList<>(sumber);
        int mid = sumber.size() / 2;
        List<Tim> kiri = mergeSort(sumber.subList(0, mid), cmp);
        List<Tim> kanan = mergeSort(sumber.subList(mid, sumber.size()), cmp);
        List<Tim> hasil = new ArrayList<>();
        int i = 0, j = 0;
        while (i < kiri.size() && j < kanan.size()) {
            if (cmp.compare(kiri.get(i), kanan.get(j)) <= 0) hasil.add(kiri.get(i++));
            else hasil.add(kanan.get(j++));
        }
        while (i < kiri.size()) hasil.add(kiri.get(i++));
        while (j < kanan.size()) hasil.add(kanan.get(j++));
        return hasil;
    }

    public List<Tim> urutkanKlasemen(List<Tim> sumber) {
        return mergeSort(sumber, URUTAN_KLASEMEN);
    }

    public void tampilkanKlasemen(List<Tim> sumber) {
        List<Tim> klasemen = urutkanKlasemen(sumber);
        System.out.println("\n=== KLASEMEN SEMENTARA (Merge Sort) ===");
        for (int i = 0; i < klasemen.size(); i++) {
            System.out.printf("Peringkat %d: %s%n", (i + 1), klasemen.get(i));
        }
    }

    // Mengambil n tim terverifikasi teratas memakai heap (ADT Priority Queue)
    public List<Tim> ambilPeringkatTeratas(List<Tim> sumber, int n) {
        HeapManual<Tim> heap = new HeapManual<>(URUTAN_KLASEMEN);
        for (Tim t : sumber) {
            if (t.isTerverifikasi()) heap.offer(t);
        }
        List<Tim> hasil = new ArrayList<>();
        while (hasil.size() < n && !heap.isEmpty()) hasil.add(heap.poll());
        return hasil;
    }

    // Binary search berdasarkan ID pada daftar yang sudah diurutkan menurut ID
    public Tim binarySearchById(List<Tim> terurutById, String id) {
        int lo = 0, hi = terurutById.size() - 1;
        while (lo <= hi) {
            int mid = (lo + hi) / 2;
            int c = terurutById.get(mid).getId().compareToIgnoreCase(id);
            if (c == 0) return terurutById.get(mid);
            if (c < 0) lo = mid + 1;
            else hi = mid - 1;
        }
        return null;
    }

    // Linear search nama (substring), ditambah hasil binary search ID
    public List<Tim> cariTim(List<Tim> sumber, String kataKunci) {
        String q = kataKunci.trim();
        List<Tim> cocok = new ArrayList<>();
        if (q.isEmpty()) return cocok;

        Tim byId = binarySearchById(mergeSort(sumber, URUTAN_ID), q);
        if (byId != null) cocok.add(byId);

        String qKecil = q.toLowerCase();
        for (Tim t : sumber) {
            if (t.getNama().toLowerCase().contains(qKecil) && !cocok.contains(t)) cocok.add(t);
        }
        return cocok;
    }
}
