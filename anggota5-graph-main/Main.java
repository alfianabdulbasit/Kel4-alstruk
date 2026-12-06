import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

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
