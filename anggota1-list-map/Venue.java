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
