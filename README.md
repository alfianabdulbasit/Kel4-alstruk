# Sistem Manajemen Turnamen & Logistik Kompetisi

Tugas besar Algoritma dan Struktur Data (Java). Satu anggota memegang satu ADT.

| Anggota | ADT / Algoritma | Folder | Kelas utama |
|---|---|---|---|
| 1 | List & Map | `anggota1-list-map` | `RepositoriMaster`, `Tim`, `Venue`, `Pertandingan` |
| 2 | Queue & Stack | `anggota2-queue-stack` | `QueueManual`, `StackManual`, `LayananVerifikasiDanUndo` |
| 3 | Sorting, Searching, Heap | `anggota3-sorting-searching` | `LayananKlasemenDanCari`, `HeapManual` |
| 4 | Binary Tree | `anggota4-binary-tree` | `BaganGugurTree` |
| 5 | Graph & Integrasi | `anggota5-graph-main` | `GrafRuteVenue`, `Main` |

`gabungan/Main.java` adalah seluruh kode dalam satu file.

## Menjalankan

Versi per anggota (semua folder dikompilasi bersama):

    javac -d out anggota*/*.java
    java -cp out Main

Versi gabungan:

    cd gabungan
    javac Main.java
    java Main
