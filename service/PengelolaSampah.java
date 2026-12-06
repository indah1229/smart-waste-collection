package service;

import exception.KapasitasPenuhException;
import exception.KendaraanTidakSesuaiException;
import model.Kendaraan;
import model.Penugasan;
import model.Petugas;
import model.RiwayatPengangkutan;
import model.Sampah;
import model.TempatPenampungan;
import util.PenyimpananCsv;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Pusat logika aplikasi (service). UI cukup memanggil method di kelas ini.
 *
 * Konsep PBO:
 *  - Collection : ArrayList dan Map (LinkedHashMap, turunan HashMap yang menjaga urutan input)
 *                 untuk menyimpan data.
 *  - Exception  : meneruskan KapasitasPenuhException dan KendaraanTidakSesuaiException ke UI.
 *  - Dependency : menggunakan seluruh kelas model dan exception.
 */
public class PengelolaSampah {

    private final Map<String, TempatPenampungan> daftarTps = new LinkedHashMap<>();
    private final Map<String, Kendaraan> daftarKendaraan = new LinkedHashMap<>();
    private final Map<String, Petugas> daftarPetugas = new LinkedHashMap<>();
    private final List<Penugasan> daftarPenugasan = new ArrayList<>();
    private final List<RiwayatPengangkutan> riwayat = new ArrayList<>();

    // ================= FR-01 Kelola TPS =================

    public void tambahTps(TempatPenampungan tps) {
        if (daftarTps.containsKey(tps.getId())) {
            throw new IllegalArgumentException("ID TPS sudah dipakai: " + tps.getId());
        }
        daftarTps.put(tps.getId(), tps);
    }

    public void hapusTps(String idTps) {
        TempatPenampungan tps = ambilTps(idTps);
        for (Penugasan p : daftarPenugasan) {
            if (p.getTps() == tps && Penugasan.DIJADWALKAN.equals(p.getStatus())) {
                throw new IllegalStateException("TPS masih memiliki penugasan yang dijadwalkan.");
            }
        }
        daftarTps.remove(idTps);
    }

    public TempatPenampungan ambilTps(String idTps) {
        TempatPenampungan tps = daftarTps.get(idTps);
        if (tps == null) {
            throw new IllegalArgumentException("TPS tidak ditemukan: " + idTps);
        }
        return tps;
    }

    // ================= FR-02 Kelola Kendaraan =================

    public void tambahKendaraan(Kendaraan kendaraan) {
        if (daftarKendaraan.containsKey(kendaraan.getId())) {
            throw new IllegalArgumentException("ID kendaraan sudah dipakai: " + kendaraan.getId());
        }
        daftarKendaraan.put(kendaraan.getId(), kendaraan);
    }

    public void hapusKendaraan(String idKendaraan) {
        Kendaraan k = ambilKendaraan(idKendaraan);
        if (Kendaraan.BERTUGAS.equals(k.getStatus())) {
            throw new IllegalStateException("Kendaraan sedang bertugas dan tidak dapat dihapus.");
        }
        daftarKendaraan.remove(idKendaraan);
    }

    public Kendaraan ambilKendaraan(String idKendaraan) {
        Kendaraan k = daftarKendaraan.get(idKendaraan);
        if (k == null) {
            throw new IllegalArgumentException("Kendaraan tidak ditemukan: " + idKendaraan);
        }
        return k;
    }

    // ================= FR-03 Kelola Petugas =================

    public void tambahPetugas(Petugas petugas) {
        if (daftarPetugas.containsKey(petugas.getId())) {
            throw new IllegalArgumentException("ID petugas sudah dipakai: " + petugas.getId());
        }
        daftarPetugas.put(petugas.getId(), petugas);
    }

    public void hapusPetugas(String idPetugas) {
        Petugas ptg = ambilPetugas(idPetugas);
        for (Penugasan p : daftarPenugasan) {
            if (p.getPetugas() == ptg && Penugasan.DIJADWALKAN.equals(p.getStatus())) {
                throw new IllegalStateException("Petugas masih memiliki penugasan yang dijadwalkan.");
            }
        }
        daftarPetugas.remove(idPetugas);
    }

    public Petugas ambilPetugas(String idPetugas) {
        Petugas p = daftarPetugas.get(idPetugas);
        if (p == null) {
            throw new IllegalArgumentException("Petugas tidak ditemukan: " + idPetugas);
        }
        return p;
    }

    // ================= FR-04 Catat sampah masuk (UC-01) =================

    /**
     * Mencatat sampah masuk ke TPS. Keterisian, status, dan prioritas TPS
     * otomatis ikut berubah (dihitung dari isi TPS).
     * @throws KapasitasPenuhException bila volume melebihi sisa kapasitas
     */
    public Sampah catatSampah(String idTps, String jenis, double volume) throws KapasitasPenuhException {
        TempatPenampungan tps = ambilTps(idTps);
        Sampah sampah = Sampah.buat(jenis, volume); // melempar IllegalArgumentException bila tidak valid
        tps.tambahSampah(sampah);
        return sampah;
    }

    // ================= FR-05 Prioritas pengambilan =================

    /**
     * Semua TPS terurut: prioritas (Tinggi -> Rendah), lalu waktu terakhir diangkut
     * (yang belum pernah / paling lama dulu), lalu keterisian terbesar (aturan 6).
     */
    public List<TempatPenampungan> urutkanPrioritas() {
        List<TempatPenampungan> hasil = new ArrayList<>(daftarTps.values());
        hasil.sort(Comparator
                .comparing(TempatPenampungan::getPrioritas)
                .thenComparing(TempatPenampungan::getTerakhirDiangkut,
                        Comparator.nullsFirst(Comparator.<LocalDateTime>naturalOrder()))
                .thenComparing(TempatPenampungan::hitungKeterisian, Comparator.reverseOrder()));
        return hasil;
    }

    // ================= FR-06/07 Penugasan (UC-02) =================

    /**
     * Membuat penugasan setelah memvalidasi kendaraan (aturan 3, 4, 5).
     * @throws KendaraanTidakSesuaiException kendaraan tidak tersedia, jenis sampah tidak
     *         sesuai, atau kapasitas kendaraan kurang (penugasan tidak dibuat)
     */
    public Penugasan buatPenugasan(String idTps, String idKendaraan, String idPetugas,
                                   LocalDate tanggal, LocalTime jam) throws KendaraanTidakSesuaiException {
        TempatPenampungan tps = ambilTps(idTps);
        Kendaraan kendaraan = ambilKendaraan(idKendaraan);
        Petugas petugas = ambilPetugas(idPetugas);

        if (tps.getDaftarSampah().isEmpty()) {
            throw new IllegalStateException("TPS " + tps.getNama() + " belum berisi sampah.");
        }
        if (!kendaraan.isTersedia()) {
            throw new KendaraanTidakSesuaiException("Kendaraan " + kendaraan.getPlatNomor()
                    + " berstatus " + kendaraan.getStatus() + " dan tidak dapat ditugaskan.");
        }
        for (Sampah s : tps.getDaftarSampah()) { // polymorphism: aturan tiap jenis kendaraan berbeda
            if (!kendaraan.bisaMengangkut(s)) {
                throw new KendaraanTidakSesuaiException(kendaraan.getJenisKendaraan()
                        + " tidak dapat mengangkut sampah " + s.getJenis() + ".");
            }
        }
        if (tps.getVolumeTerisi() > kendaraan.getKapasitas()) {
            throw new KendaraanTidakSesuaiException("Kapasitas kendaraan kurang. Isi TPS "
                    + String.format("%.1f", tps.getVolumeTerisi()) + " kg, kapasitas kendaraan "
                    + String.format("%.1f", kendaraan.getKapasitas()) + " kg.");
        }

        Penugasan penugasan = new Penugasan(nomorPenugasanBerikut(), tps, kendaraan, petugas, tanggal, jam);
        penugasan.proses(); // kendaraan -> Bertugas
        daftarPenugasan.add(penugasan);
        return penugasan;
    }

    // ================= FR-08 Selesaikan pengangkutan (UC-03) =================

    /**
     * Menyelesaikan penugasan: isi TPS berkurang, kendaraan kembali Tersedia, riwayat disimpan.
     * @throws IllegalArgumentException bila volume melebihi isi TPS (UI meminta input ulang)
     */
    public Penugasan selesaikanPengangkutan(String idPenugasan, double volume) {
        Penugasan p = ambilPenugasan(idPenugasan);
        String jenis = String.join(", ", p.getTps().getJenisSampah()); // dicatat sebelum TPS berkurang
        p.selesaikan(volume);
        simpanRiwayat(p, jenis);
        return p;
    }

    private void simpanRiwayat(Penugasan p, String jenisSampah) {
        riwayat.add(new RiwayatPengangkutan(p.getId(), p.getTps().getTerakhirDiangkut(),
                p.getTps().getNama(), jenisSampah, p.getVolumeTerangkut(),
                p.getKendaraan().getPlatNomor(), p.getPetugas().getNama()));
    }

    public Penugasan ambilPenugasan(String idPenugasan) {
        for (Penugasan p : daftarPenugasan) {
            if (p.getId().equals(idPenugasan)) {
                return p;
            }
        }
        throw new IllegalArgumentException("Penugasan tidak ditemukan: " + idPenugasan);
    }

    private String nomorPenugasanBerikut() {
        return String.format("PGS-%03d", daftarPenugasan.size() + 1);
    }

    // ================= Data untuk tampilan (hanya-baca) =================

    public List<TempatPenampungan> getDaftarTps() {
        return Collections.unmodifiableList(new ArrayList<>(daftarTps.values()));
    }

    public List<Kendaraan> getDaftarKendaraan() {
        return Collections.unmodifiableList(new ArrayList<>(daftarKendaraan.values()));
    }

    public List<Petugas> getDaftarPetugas() {
        return Collections.unmodifiableList(new ArrayList<>(daftarPetugas.values()));
    }

    public List<Penugasan> getDaftarPenugasan() {
        return Collections.unmodifiableList(daftarPenugasan);
    }

    public List<RiwayatPengangkutan> getRiwayat() {
        return Collections.unmodifiableList(riwayat);
    }

    // ================= Penyimpanan (NFR-03) =================

    /** Menyimpan seluruh data ke file CSV di folder tertentu. */
    public void simpan(Path folder) throws IOException {
        PenyimpananCsv.simpan(folder, this);
    }

    /** Memuat data dari file CSV (mengganti isi yang ada). Folder kosong = data kosong. */
    public void muat(Path folder) throws IOException {
        daftarTps.clear();
        daftarKendaraan.clear();
        daftarPetugas.clear();
        daftarPenugasan.clear();
        riwayat.clear();
        PenyimpananCsv.muat(folder, this);
    }

    /** Dipakai PenyimpananCsv saat memuat data (tanpa validasi bisnis penugasan). */
    public void pulihkanPenugasan(Penugasan penugasan) {
        daftarPenugasan.add(penugasan);
    }

    /** Dipakai PenyimpananCsv saat memuat data riwayat. */
    public void pulihkanRiwayat(RiwayatPengangkutan r) {
        riwayat.add(r);
    }
}
