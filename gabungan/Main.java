import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

// Versi gabungan seluruh kode dalam satu file

// Model data tim peserta dan statistik klasemen dasarnya
class Tim {
    private final String id;
    private final String nama;
    private boolean terverifikasi;
    private int poin;
    private int selisihSkor;

    public Tim(String id, String nama) {
        this.id = id;
        this.nama = nama;
    }

    public String getId() { return id; }
    public String getNama() { return nama; }
    public boolean isTerverifikasi() { return terverifikasi; }
    public void setTerverifikasi(boolean v) { this.terverifikasi = v; }
    public int getPoin() { return poin; }
    public int getSelisihSkor() { return selisihSkor; }

    public void updateHasil(int skorSendiri, int skorLawan) {
        selisihSkor += (skorSendiri - skorLawan);
        if (skorSendiri > skorLawan) poin += 3;
        else if (skorSendiri == skorLawan) poin += 1;
    }

    public void setStatistik(int poin, int selisihSkor) {
        this.poin = poin;
        this.selisihSkor = selisihSkor;
    }

    @Override
    public String toString() {
        return String.format("[%s] %-18s | Verif: %-5s | Poin: %2d | Selisih: %+d",
                id, nama, (terverifikasi ? "YA" : "BELUM"), poin, selisihSkor);
    }
}

// Model data lokasi pertandingan
class Venue {
    private final String id;
    private final String nama;
    private final String lokasi;

    public Venue(String id, String nama, String lokasi) {
        this.id = id;
        this.nama = nama;
        this.lokasi = lokasi;
    }

    public String getId() { return id; }
    public String getNama() { return nama; }
    public String getLokasi() { return lokasi; }

    @Override
    public String toString() {
        return String.format("[%s] %s (%s)", id, nama, lokasi);
    }
}

// Model data pertandingan antar dua tim pada venue tertentu
class Pertandingan {
    private final String idMatch;
    private final String idTimA;
    private final String idTimB;
    private final String idVenue;
    private int skorA;
    private int skorB;
    private boolean selesai;

    public Pertandingan(String idMatch, String idTimA, String idTimB, String idVenue) {
        this.idMatch = idMatch;
        this.idTimA = idTimA;
        this.idTimB = idTimB;
        this.idVenue = idVenue;
    }

    public String getIdMatch() { return idMatch; }
    public String getIdTimA() { return idTimA; }
    public String getIdTimB() { return idTimB; }
    public String getIdVenue() { return idVenue; }
    public int getSkorA() { return skorA; }
    public int getSkorB() { return skorB; }
    public boolean isSelesai() { return selesai; }

    public void catatSkor(int skorA, int skorB) {
        this.skorA = skorA;
        this.skorB = skorB;
        this.selesai = true;
    }

    public void pulihkanSkor(int skorA, int skorB, boolean selesai) {
        this.skorA = skorA;
        this.skorB = skorB;
        this.selesai = selesai;
    }

    @Override
    public String toString() {
        String status = selesai ? (skorA + " - " + skorB + " [Selesai]") : "[Belum Tanding]";
        return String.format("%s: %s vs %s @ %s -> %s", idMatch, idTimA, idTimB, idVenue, status);
    }
}

// [ANGGOTA 1] List untuk urutan data, Map untuk lookup cepat per ID
class RepositoriMaster {
    private final List<Tim> daftarTim = new ArrayList<>();
    private final List<Venue> daftarVenue = new ArrayList<>();
    private final List<Pertandingan> daftarPertandingan = new ArrayList<>();
    private final Map<String, Tim> indeksTimById = new HashMap<>();
    private final Map<String, Venue> indeksVenueById = new HashMap<>();

    public boolean tambahTim(Tim tim) {
        if (indeksTimById.containsKey(tim.getId())) return false;
        daftarTim.add(tim);
        indeksTimById.put(tim.getId(), tim);
        return true;
    }

    public void tambahVenue(Venue venue) {
        if (!indeksVenueById.containsKey(venue.getId())) {
            daftarVenue.add(venue);
            indeksVenueById.put(venue.getId(), venue);
        }
    }

    public void tambahPertandingan(Pertandingan p) { daftarPertandingan.add(p); }
    public Tim cariTimById(String id) { return indeksTimById.get(id); }
    public Venue cariVenueById(String id) { return indeksVenueById.get(id); }
    public List<Tim> getDaftarTim() { return daftarTim; }
    public List<Venue> getDaftarVenue() { return daftarVenue; }
    public List<Pertandingan> getDaftarPertandingan() { return daftarPertandingan; }
}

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

// Menyimpan kondisi pertandingan dan statistik tim sebelum input skor dilakukan
class SnapshotSkor {
    final Pertandingan pertandingan;
    final int skorALama;
    final int skorBLama;
    final boolean selesaiLama;
    final Tim timA;
    final Tim timB;
    final int poinALama;
    final int selisihALama;
    final int poinBLama;
    final int selisihBLama;

    SnapshotSkor(Pertandingan pertandingan, Tim timA, Tim timB) {
        this.pertandingan = pertandingan;
        this.skorALama = pertandingan.getSkorA();
        this.skorBLama = pertandingan.getSkorB();
        this.selesaiLama = pertandingan.isSelesai();
        this.timA = timA;
        this.poinALama = timA.getPoin();
        this.selisihALama = timA.getSelisihSkor();
        this.timB = timB;
        this.poinBLama = timB.getPoin();
        this.selisihBLama = timB.getSelisihSkor();
    }
}

// [ANGGOTA 2] Antrean verifikasi (Queue FIFO) dan riwayat undo skor (Stack LIFO)
class LayananVerifikasiDanUndo {
    private final QueueManual<String> antreanVerifikasi = new QueueManual<>();
    private final StackManual<SnapshotSkor> riwayatSkor = new StackManual<>();

    public void masukAntreanVerifikasi(String idTim) {
        antreanVerifikasi.enqueue(idTim);
    }

    public void prosesVerifikasiBerikutnya(RepositoriMaster repo) {
        String idTim = antreanVerifikasi.dequeue();
        if (idTim == null) {
            System.out.println("Antrean verifikasi kosong.");
            return;
        }
        Tim tim = repo.cariTimById(idTim);
        if (tim != null) {
            tim.setTerverifikasi(true);
            System.out.println("Tim terverifikasi (FIFO): " + tim.getId() + " - " + tim.getNama());
        }
    }

    public void tampilkanAntrean() {
        System.out.println("Antrean Verifikasi (FIFO, " + antreanVerifikasi.size() + " tim): " + antreanVerifikasi);
    }

    public void catatSkorDenganUndo(Pertandingan p, Tim timA, Tim timB, int skorA, int skorB) {
        riwayatSkor.push(new SnapshotSkor(p, timA, timB));
        p.catatSkor(skorA, skorB);
        timA.updateHasil(skorA, skorB);
        timB.updateHasil(skorB, skorA);
        System.out.println("Skor berhasil dicatat (snapshot tersimpan di Stack).");
    }

    public void undoSkorTerakhir() {
        SnapshotSkor snap = riwayatSkor.pop();
        if (snap == null) {
            System.out.println("Stack Undo kosong.");
            return;
        }
        snap.pertandingan.pulihkanSkor(snap.skorALama, snap.skorBLama, snap.selesaiLama);
        snap.timA.setStatistik(snap.poinALama, snap.selisihALama);
        snap.timB.setStatistik(snap.poinBLama, snap.selisihBLama);
        System.out.println("UNDO berhasil (LIFO): skor " + snap.pertandingan.getIdMatch() + " dipulihkan.");
    }
}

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

// Node pohon biner: daun = tim peserta, node dalam = laga
class NodeBracket {
    final Tim tim;
    Tim pemenang;
    NodeBracket kiri;
    NodeBracket kanan;
    final int jumlahDaun;

    NodeBracket(Tim tim) {
        this.tim = tim;
        this.pemenang = tim;
        this.jumlahDaun = 1;
    }

    NodeBracket(NodeBracket kiri, NodeBracket kanan) {
        this.tim = null;
        this.kiri = kiri;
        this.kanan = kanan;
        this.jumlahDaun = kiri.jumlahDaun + kanan.jumlahDaun;
    }

    boolean isDaun() { return kiri == null && kanan == null; }
}

// [ANGGOTA 4] Bagan gugur berbasis binary tree, dibangun rekursif untuk 4 atau 8 tim
class BaganGugurTree {
    private NodeBracket root;

    public boolean sudahDibuat() { return root != null; }

    // Peringkat 1..n ditempatkan dengan pola seeding (1 vs n, dst.)
    public void bangunDariPeringkat(List<Tim> peringkat) {
        List<Tim> susunan = new ArrayList<>();
        for (int seed : urutanSeed(peringkat.size())) susunan.add(peringkat.get(seed - 1));
        root = bangunRekursif(susunan);
    }

    private List<Integer> urutanSeed(int n) {
        if (n == 1) {
            List<Integer> dasar = new ArrayList<>();
            dasar.add(1);
            return dasar;
        }
        List<Integer> hasil = new ArrayList<>();
        for (int s : urutanSeed(n / 2)) {
            hasil.add(s);
            hasil.add(n + 1 - s);
        }
        return hasil;
    }

    private NodeBracket bangunRekursif(List<Tim> tim) {
        if (tim.size() == 1) return new NodeBracket(tim.get(0));
        int mid = tim.size() / 2;
        return new NodeBracket(bangunRekursif(tim.subList(0, mid)), bangunRekursif(tim.subList(mid, tim.size())));
    }

    private String labelLaga(NodeBracket n) {
        if (n.jumlahDaun == root.jumlahDaun) return "Final";
        if (n.jumlahDaun * 2 == root.jumlahDaun) return "Semifinal";
        if (n.jumlahDaun * 4 == root.jumlahDaun) return "Perempat Final";
        return "Babak Awal";
    }

    private String namaPeserta(NodeBracket n) {
        return n.pemenang == null ? "?" : n.pemenang.getId() + " " + n.pemenang.getNama();
    }

    // Daftar laga (node dalam) dari babak awal hingga final, diambil level-order lalu dibalik
    private List<NodeBracket> daftarLaga() {
        List<NodeBracket> hasil = new ArrayList<>();
        if (root == null) return hasil;
        QueueManual<NodeBracket> antre = new QueueManual<>();
        antre.enqueue(root);
        while (!antre.isEmpty()) {
            NodeBracket n = antre.dequeue();
            if (n.isDaun()) continue;
            hasil.add(n);
            antre.enqueue(n.kiri);
            antre.enqueue(n.kanan);
        }
        java.util.Collections.reverse(hasil);
        return hasil;
    }

    public void cetakDaftarLaga() {
        List<NodeBracket> laga = daftarLaga();
        for (int i = 0; i < laga.size(); i++) {
            NodeBracket n = laga.get(i);
            String info = (n.pemenang != null) ? " -> Pemenang: " + namaPeserta(n) : "";
            System.out.printf("%d. %s: %s vs %s%s%n", (i + 1), labelLaga(n),
                    namaPeserta(n.kiri), namaPeserta(n.kanan), info);
        }
    }

    // Mengembalikan pesan error, atau null bila promosi berhasil
    public String promosikan(int nomorLaga, String idPemenang) {
        List<NodeBracket> laga = daftarLaga();
        if (nomorLaga < 1 || nomorLaga > laga.size()) return "Nomor laga tidak valid.";
        NodeBracket n = laga.get(nomorLaga - 1);
        if (n.pemenang != null) return "Laga ini sudah memiliki pemenang.";
        if (n.kiri.pemenang == null || n.kanan.pemenang == null) return "Peserta laga belum lengkap, selesaikan babak sebelumnya.";
        if (n.kiri.pemenang.getId().equalsIgnoreCase(idPemenang)) n.pemenang = n.kiri.pemenang;
        else if (n.kanan.pemenang.getId().equalsIgnoreCase(idPemenang)) n.pemenang = n.kanan.pemenang;
        else return "Pemenang harus salah satu peserta laga ini.";
        return null;
    }

    public void cetakBagan() {
        System.out.println("\n=== BAGAN GUGUR (BINARY TREE) ===");
        if (root == null) {
            System.out.println("Bagan belum dibuat.");
            return;
        }
        cetakNode(root, 0);
        if (root.pemenang != null) System.out.println("JUARA: " + namaPeserta(root));
    }

    private void cetakNode(NodeBracket n, int level) {
        String indent = "  ".repeat(level);
        if (n.isDaun()) {
            System.out.println(indent + "- " + namaPeserta(n));
            return;
        }
        String info = (n.pemenang != null) ? " -> Pemenang: " + namaPeserta(n) : "";
        System.out.printf("%s[%s] %s vs %s%s%n", indent, labelLaga(n), namaPeserta(n.kiri), namaPeserta(n.kanan), info);
        cetakNode(n.kiri, level + 1);
        cetakNode(n.kanan, level + 1);
    }

    private String namaNode(NodeBracket n) {
        return n.isDaun() ? n.tim.getNama() : labelLaga(n);
    }

    public void cetakTraversal() {
        if (root == null) {
            System.out.println("Bagan belum dibuat.");
            return;
        }
        StringBuilder pre = new StringBuilder(), in = new StringBuilder(), post = new StringBuilder();
        preorder(root, pre);
        inorder(root, in);
        postorder(root, post);
        System.out.println("Preorder  : " + pre);
        System.out.println("Inorder   : " + in);
        System.out.println("Postorder : " + post);
    }

    private void preorder(NodeBracket n, StringBuilder sb) {
        if (n == null) return;
        sb.append(namaNode(n)).append("; ");
        preorder(n.kiri, sb);
        preorder(n.kanan, sb);
    }

    private void inorder(NodeBracket n, StringBuilder sb) {
        if (n == null) return;
        inorder(n.kiri, sb);
        sb.append(namaNode(n)).append("; ");
        inorder(n.kanan, sb);
    }

    private void postorder(NodeBracket n, StringBuilder sb) {
        if (n == null) return;
        postorder(n.kiri, sb);
        postorder(n.kanan, sb);
        sb.append(namaNode(n)).append("; ");
    }
}

// Sisi graf berbobot: venue tujuan dan jarak (km)
class SisiRute {
    final String tujuanVenueId;
    final double jarakKm;

    SisiRute(String tujuanVenueId, double jarakKm) {
        this.tujuanVenueId = tujuanVenueId;
        this.jarakKm = jarakKm;
    }
}

// Pasangan (venue, jarak) untuk antrean prioritas Dijkstra
class NodeJarak {
    final String id;
    final double jarak;

    NodeJarak(String id, double jarak) {
        this.id = id;
        this.jarak = jarak;
    }
}

// [ANGGOTA 5] Graf tak berarah berbobot (adjacency list) dan Dijkstra dengan heap manual
class GrafRuteVenue {
    private final Map<String, List<SisiRute>> adjacency = new LinkedHashMap<>();

    public void tambahVenueKeGraf(String idVenue) {
        adjacency.putIfAbsent(idVenue, new ArrayList<>());
    }

    public void hubungkanVenue(String idAsal, String idTujuan, double jarakKm) {
        tambahVenueKeGraf(idAsal);
        tambahVenueKeGraf(idTujuan);
        adjacency.get(idAsal).add(new SisiRute(idTujuan, jarakKm));
        adjacency.get(idTujuan).add(new SisiRute(idAsal, jarakKm));
    }

    private String label(RepositoriMaster repo, String id) {
        Venue v = repo.cariVenueById(id);
        return (v != null) ? v.getId() + " (" + v.getNama() + ")" : id;
    }

    public void tampilkanJalurVenue(RepositoriMaster repo) {
        System.out.println("\n=== PETA JALUR & JARAK ANTAR-VENUE (GRAPH) ===");
        for (Map.Entry<String, List<SisiRute>> e : adjacency.entrySet()) {
            System.out.println("Dari " + label(repo, e.getKey()) + ":");
            for (SisiRute s : e.getValue()) {
                System.out.printf("   -> ke %-28s | Jarak: %.1f km%n", label(repo, s.tujuanVenueId), s.jarakKm);
            }
        }
    }

    public void cariRuteTerpendek(String idMulai, String idAkhir) {
        if (!adjacency.containsKey(idMulai) || !adjacency.containsKey(idAkhir)) {
            System.out.println("ID Venue tidak ditemukan di graf.");
            return;
        }

        Map<String, Double> jarakMin = new HashMap<>();
        Map<String, String> sebelumnya = new HashMap<>();
        for (String node : adjacency.keySet()) jarakMin.put(node, Double.POSITIVE_INFINITY);
        jarakMin.put(idMulai, 0.0);

        HeapManual<NodeJarak> pq = new HeapManual<>((a, b) -> Double.compare(a.jarak, b.jarak));
        pq.offer(new NodeJarak(idMulai, 0.0));

        while (!pq.isEmpty()) {
            NodeJarak cur = pq.poll();
            if (cur.jarak > jarakMin.get(cur.id)) continue; // entri usang
            if (cur.id.equals(idAkhir)) break;
            for (SisiRute s : adjacency.get(cur.id)) {
                double calon = cur.jarak + s.jarakKm;
                if (calon < jarakMin.get(s.tujuanVenueId)) {
                    jarakMin.put(s.tujuanVenueId, calon);
                    sebelumnya.put(s.tujuanVenueId, cur.id);
                    pq.offer(new NodeJarak(s.tujuanVenueId, calon));
                }
            }
        }

        if (Double.isInfinite(jarakMin.get(idAkhir))) {
            System.out.println("Tidak ada jalur terhubung antara " + idMulai + " dan " + idAkhir);
            return;
        }

        List<String> jalur = new ArrayList<>();
        for (String at = idAkhir; at != null; at = sebelumnya.get(at)) jalur.add(at);
        Collections.reverse(jalur);

        System.out.printf("Rute terpendek %s -> %s: %s (Total: %.1f km)%n",
                idMulai, idAkhir, String.join(" -> ", jalur), jarakMin.get(idAkhir));
    }
}

// Class utama yang menyatukan seluruh fitur dalam menu interaktif
public class Main {
    private static final RepositoriMaster repo = new RepositoriMaster();
    private static final LayananVerifikasiDanUndo verifUndo = new LayananVerifikasiDanUndo();
    private static final LayananKlasemenDanCari klasemenCari = new LayananKlasemenDanCari();
    private static final BaganGugurTree bagan = new BaganGugurTree();
    private static final GrafRuteVenue grafVenue = new GrafRuteVenue();

    public static void main(String[] args) {
        muatDataAwal();
        Scanner input = new Scanner(System.in);
        int menu;

        do {
            cetakMenu();
            menu = bacaInt(input, "Pilih menu: ");
            switch (menu) {
                case 1 -> tampilkanDataMaster();
                case 2 -> daftarkanTimBaru(input);
                case 3 -> verifUndo.prosesVerifikasiBerikutnya(repo);
                case 4 -> inputSkorPertandingan(input);
                case 5 -> verifUndo.undoSkorTerakhir();
                case 6 -> klasemenCari.tampilkanKlasemen(repo.getDaftarTim());
                case 7 -> menuCariTim(input);
                case 8 -> menuBaganGugur(input);
                case 9 -> menuRuteVenue(input);
                case 10 -> jadwalkanPertandingan(input);
                case 0 -> System.out.println("Program selesai.");
                default -> System.out.println("Pilihan menu tidak tersedia.");
            }
        } while (menu != 0);

        input.close();
    }

    private static int bacaInt(Scanner input, String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(input.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Masukkan angka bulat.");
            }
        }
    }

    private static int bacaSkor(Scanner input, String prompt) {
        while (true) {
            int skor = bacaInt(input, prompt);
            if (skor >= 0) return skor;
            System.out.println("Skor tidak boleh negatif.");
        }
    }

    private static void cetakMenu() {
        System.out.println("\n==========================================================");
        System.out.println("  SISTEM MANAJEMEN TURNAMEN & LOGISTIK KOMPETISI");
        System.out.println("==========================================================");
        System.out.println("1.  Lihat Data Master Tim & Pertandingan (List & Map)");
        System.out.println("2.  Daftar Tim Baru -> Masuk Antrean Verifikasi (Queue)");
        System.out.println("3.  Proses Verifikasi Tim Terdepan (Queue FIFO)");
        System.out.println("4.  Catat Skor Pertandingan");
        System.out.println("5.  UNDO Input Skor Terakhir (Stack LIFO)");
        System.out.println("6.  Lihat Klasemen Terurut (Merge Sort)");
        System.out.println("7.  Cari Tim Berdasarkan ID / Nama (Binary Search)");
        System.out.println("8.  Bagan Gugur dari Klasemen (Binary Tree + Heap)");
        System.out.println("9.  Lihat Jalur & Cari Rute Terpendek Venue (Graph)");
        System.out.println("10. Jadwalkan Pertandingan Baru");
        System.out.println("0.  Keluar");
        System.out.println("==========================================================");
    }

    private static void muatDataAwal() {
        repo.tambahVenue(new Venue("V01", "GOR Utama", "Bandung"));
        repo.tambahVenue(new Venue("V02", "Hall Timur", "Arcamanik"));
        repo.tambahVenue(new Venue("V03", "Stadion Selatan", "Buahbatu"));

        Tim t1 = new Tim("T01", "Garuda Muda");
        Tim t2 = new Tim("T02", "Nusantara FC");
        Tim t3 = new Tim("T03", "Siliwangi United");
        Tim t4 = new Tim("T04", "Pasundan Lions");
        t1.setTerverifikasi(true);
        t2.setTerverifikasi(true);

        for (Tim tim : Arrays.asList(t1, t2, t3, t4)) {
            repo.tambahTim(tim);
            if (!tim.isTerverifikasi()) verifUndo.masukAntreanVerifikasi(tim.getId());
        }

        repo.tambahPertandingan(new Pertandingan("M01", "T01", "T02", "V01"));
        repo.tambahPertandingan(new Pertandingan("M02", "T03", "T04", "V02"));

        grafVenue.hubungkanVenue("V01", "V02", 6.5);
        grafVenue.hubungkanVenue("V02", "V03", 5.0);
        grafVenue.hubungkanVenue("V01", "V03", 14.0);
    }

    private static void tampilkanDataMaster() {
        System.out.println("\n--- Daftar Tim ---");
        for (Tim tim : repo.getDaftarTim()) System.out.println(tim);
        System.out.println("\n--- Daftar Venue ---");
        for (Venue v : repo.getDaftarVenue()) System.out.println(v);
        System.out.println("\n--- Daftar Pertandingan ---");
        for (Pertandingan p : repo.getDaftarPertandingan()) System.out.println(p);
        System.out.println();
        verifUndo.tampilkanAntrean();
    }

    private static void daftarkanTimBaru(Scanner input) {
        System.out.print("ID Tim (cth T05): ");
        String id = input.nextLine().trim().toUpperCase();
        System.out.print("Nama Tim: ");
        String nama = input.nextLine().trim();
        if (id.isEmpty() || nama.isEmpty()) {
            System.out.println("ID dan nama tim tidak boleh kosong.");
            return;
        }
        if (repo.tambahTim(new Tim(id, nama))) {
            verifUndo.masukAntreanVerifikasi(id);
            System.out.println("Tim terdaftar dan masuk antrean verifikasi.");
        } else {
            System.out.println("ID Tim sudah digunakan.");
        }
    }

    private static void jadwalkanPertandingan(Scanner input) {
        System.out.print("ID Tim A: ");
        Tim a = repo.cariTimById(input.nextLine().trim().toUpperCase());
        System.out.print("ID Tim B: ");
        Tim b = repo.cariTimById(input.nextLine().trim().toUpperCase());
        System.out.print("ID Venue: ");
        Venue v = repo.cariVenueById(input.nextLine().trim().toUpperCase());
        if (a == null || b == null || v == null) {
            System.out.println("Tim atau venue tidak ditemukan.");
            return;
        }
        if (a == b) {
            System.out.println("Tim A dan Tim B tidak boleh sama.");
            return;
        }
        String idMatch = String.format("M%02d", repo.getDaftarPertandingan().size() + 1);
        repo.tambahPertandingan(new Pertandingan(idMatch, a.getId(), b.getId(), v.getId()));
        System.out.println("Pertandingan " + idMatch + " dijadwalkan.");
    }

    private static void inputSkorPertandingan(Scanner input) {
        List<Pertandingan> list = repo.getDaftarPertandingan();
        if (list.isEmpty()) {
            System.out.println("Belum ada pertandingan.");
            return;
        }
        for (int i = 0; i < list.size(); i++) System.out.println((i + 1) + ". " + list.get(i));

        int no = bacaInt(input, "Pilih nomor pertandingan: ");
        if (no < 1 || no > list.size()) {
            System.out.println("Nomor tidak valid.");
            return;
        }

        Pertandingan p = list.get(no - 1);
        if (p.isSelesai()) {
            System.out.println("Pertandingan sudah selesai. Gunakan UNDO bila skor perlu diubah.");
            return;
        }

        Tim timA = repo.cariTimById(p.getIdTimA());
        Tim timB = repo.cariTimById(p.getIdTimB());
        if (timA == null || timB == null) {
            System.out.println("Data tim pertandingan tidak ditemukan.");
            return;
        }
        if (!timA.isTerverifikasi() || !timB.isTerverifikasi()) {
            System.out.println("Skor ditolak: kedua tim harus sudah terverifikasi.");
            return;
        }

        int skorA = bacaSkor(input, "Skor " + timA.getNama() + ": ");
        int skorB = bacaSkor(input, "Skor " + timB.getNama() + ": ");
        verifUndo.catatSkorDenganUndo(p, timA, timB, skorA, skorB);
    }

    private static void menuCariTim(Scanner input) {
        System.out.print("Masukkan ID atau nama tim: ");
        List<Tim> hasil = klasemenCari.cariTim(repo.getDaftarTim(), input.nextLine());
        if (hasil.isEmpty()) {
            System.out.println("Tim tidak ditemukan.");
        } else {
            for (Tim tim : hasil) System.out.println("Ditemukan: " + tim);
        }
    }

    private static boolean buatBagan() {
        int verif = 0;
        for (Tim t : repo.getDaftarTim()) if (t.isTerverifikasi()) verif++;
        if (verif < 4) {
            System.out.println("Bagan butuh minimal 4 tim terverifikasi (saat ini " + verif + ").");
            return false;
        }
        int n = (verif >= 8) ? 8 : 4;
        List<Tim> teratas = klasemenCari.ambilPeringkatTeratas(repo.getDaftarTim(), n);
        bagan.bangunDariPeringkat(teratas);
        System.out.println("Bagan dibangun dari " + n + " tim teratas klasemen.");
        return true;
    }

    private static void menuBaganGugur(Scanner input) {
        if (!bagan.sudahDibuat() && !buatBagan()) return;

        int pilih;
        do {
            bagan.cetakBagan();
            System.out.println("\n1. Promosikan pemenang laga");
            System.out.println("2. Tampilkan traversal (preorder, inorder, postorder)");
            System.out.println("3. Bangun ulang dari klasemen");
            System.out.println("0. Kembali");
            pilih = bacaInt(input, "Pilih: ");
            switch (pilih) {
                case 1 -> {
                    bagan.cetakDaftarLaga();
                    int no = bacaInt(input, "Nomor laga: ");
                    System.out.print("ID tim pemenang: ");
                    String err = bagan.promosikan(no, input.nextLine().trim());
                    System.out.println(err == null ? "Pemenang berhasil dipromosikan." : err);
                }
                case 2 -> bagan.cetakTraversal();
                case 3 -> buatBagan();
                case 0 -> { }
                default -> System.out.println("Pilihan tidak tersedia.");
            }
        } while (pilih != 0);
    }

    private static void menuRuteVenue(Scanner input) {
        grafVenue.tampilkanJalurVenue(repo);
        System.out.print("ID Venue asal (cth V01): ");
        String asal = input.nextLine().trim().toUpperCase();
        System.out.print("ID Venue tujuan (cth V03): ");
        String tujuan = input.nextLine().trim().toUpperCase();
        grafVenue.cariRuteTerpendek(asal, tujuan);
    }
}
