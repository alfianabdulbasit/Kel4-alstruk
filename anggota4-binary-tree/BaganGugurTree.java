import java.util.ArrayList;
import java.util.List;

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
