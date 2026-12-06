package model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Penugasan: menghubungkan TPS, Kendaraan, Petugas, dan Jadwal.
 *
 * Konsep PBO:
 *  - Association : terhubung ke TempatPenampungan, Kendaraan, Petugas.
 *  - Composition : JadwalPengangkutan dibuat di dalam constructor Penugasan.
 *  - Encapsulation: status hanya berubah lewat proses() dan selesaikan().
 */
public class Penugasan {

    public static final String DIJADWALKAN = "Dijadwalkan";
    public static final String SELESAI = "Selesai";

    private final String id;
    private final TempatPenampungan tps;
    private final Kendaraan kendaraan;
    private final Petugas petugas;
    private final JadwalPengangkutan jadwal;
    private String status;
    private double volumeTerangkut; // terisi setelah selesai

    public Penugasan(String id, TempatPenampungan tps, Kendaraan kendaraan, Petugas petugas,
                     LocalDate tanggal, LocalTime jam) {
        this.id = id;
        this.tps = tps;
        this.kendaraan = kendaraan;
        this.petugas = petugas;
        this.jadwal = new JadwalPengangkutan(tanggal, jam); // Composition
        this.status = DIJADWALKAN;
    }

    /** Memulai penugasan: kendaraan menjadi Bertugas (UC-02 langkah 5). */
    public void proses() {
        kendaraan.setStatus(Kendaraan.BERTUGAS);
        status = DIJADWALKAN;
    }

    /**
     * Menyelesaikan pengangkutan (UC-03). Semua validasi dilakukan sebelum ada
     * perubahan, jadi bila gagal tidak ada data yang berubah.
     * @throws IllegalArgumentException volume tidak valid / melebihi isi TPS atau kapasitas kendaraan
     * @throws IllegalStateException    penugasan sudah selesai
     */
    public void selesaikan(double volume) {
        if (SELESAI.equals(status)) {
            throw new IllegalStateException("Penugasan " + id + " sudah selesai.");
        }
        if (volume > kendaraan.getKapasitas()) {
            throw new IllegalArgumentException("Volume terangkut melebihi kapasitas kendaraan.");
        }
        tps.kurangiVolume(volume); // melempar IllegalArgumentException bila tidak valid
        tps.setTerakhirDiangkut(LocalDateTime.now());
        kendaraan.setStatus(Kendaraan.TERSEDIA);
        volumeTerangkut = volume;
        status = SELESAI;
    }

    /** Memulihkan status dari file (dipakai penyimpanan; tidak mengubah TPS/kendaraan). */
    public void pulihkan(String status, double volumeTerangkut) {
        this.status = status;
        this.volumeTerangkut = volumeTerangkut;
    }

    public String getId() {
        return id;
    }

    public TempatPenampungan getTps() {
        return tps;
    }

    public Kendaraan getKendaraan() {
        return kendaraan;
    }

    public Petugas getPetugas() {
        return petugas;
    }

    public JadwalPengangkutan getJadwal() {
        return jadwal;
    }

    public String getStatus() {
        return status;
    }

    public double getVolumeTerangkut() {
        return volumeTerangkut;
    }

    @Override
    public String toString() {
        return id + ": " + tps.getNama() + " <- " + kendaraan.getPlatNomor() + " / " + petugas.getNama()
                + " @ " + jadwal + " [" + status + "]";
    }
}
