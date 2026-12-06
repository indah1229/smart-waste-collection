package model;

import java.time.LocalDateTime;

/**
 * Catatan riwayat satu pengangkutan yang sudah selesai (disimpan ke riwayat.csv).
 * Menyimpan nama/plat sebagai teks supaya riwayat tetap utuh walau data TPS,
 * kendaraan, atau petugas kemudian diubah atau dihapus.
 */
public class RiwayatPengangkutan {

    private final String idPenugasan;
    private final LocalDateTime waktuSelesai;
    private final String namaTps;
    private final String jenisSampah;
    private final double volumeTerangkut;
    private final String platNomor;
    private final String namaPetugas;

    public RiwayatPengangkutan(String idPenugasan, LocalDateTime waktuSelesai, String namaTps,
                               String jenisSampah, double volumeTerangkut, String platNomor,
                               String namaPetugas) {
        this.idPenugasan = idPenugasan;
        this.waktuSelesai = waktuSelesai;
        this.namaTps = namaTps;
        this.jenisSampah = jenisSampah;
        this.volumeTerangkut = volumeTerangkut;
        this.platNomor = platNomor;
        this.namaPetugas = namaPetugas;
    }

    public String getIdPenugasan() {
        return idPenugasan;
    }

    public LocalDateTime getWaktuSelesai() {
        return waktuSelesai;
    }

    public String getNamaTps() {
        return namaTps;
    }

    public String getJenisSampah() {
        return jenisSampah;
    }

    public double getVolumeTerangkut() {
        return volumeTerangkut;
    }

    public String getPlatNomor() {
        return platNomor;
    }

    public String getNamaPetugas() {
        return namaPetugas;
    }

    @Override
    public String toString() {
        return waktuSelesai + " | " + namaTps + " | " + jenisSampah + " | " + volumeTerangkut + " kg | "
                + platNomor + " | " + namaPetugas;
    }
}
