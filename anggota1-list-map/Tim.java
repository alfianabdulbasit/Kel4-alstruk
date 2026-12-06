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
