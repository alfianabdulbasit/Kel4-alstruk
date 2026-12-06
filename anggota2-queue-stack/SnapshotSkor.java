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
