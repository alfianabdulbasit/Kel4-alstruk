import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
