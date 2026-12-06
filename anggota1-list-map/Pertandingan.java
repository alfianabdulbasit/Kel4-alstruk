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
