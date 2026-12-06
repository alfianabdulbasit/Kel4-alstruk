import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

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
