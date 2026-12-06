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
