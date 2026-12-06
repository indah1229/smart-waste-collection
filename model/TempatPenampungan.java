package model;

import exception.KapasitasPenuhException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Tempat Penampungan Sementara (TPS).
 *
 * Konsep PBO:
 *  - Constructor   : memvalidasi data awal.
 *  - Encapsulation : semua atribut private; volume terisi hanya berubah lewat
 *                    tambahSampah() dan kurangiVolume().
 *  - Aggregation   : TPS memiliki daftar Sampah (Sampah tetap objek tersendiri).
 *  - Exception     : tambahSampah() melempar KapasitasPenuhException.
 *
 * Aturan bisnis yang diterapkan di sini: 1 (status Penuh), 2 (prioritas), 7 (sisa kapasitas).
 */
public class TempatPenampungan {

    /** Keterisian minimal TPS berstatus Penuh / prioritas Tinggi. */
    public static final double BATAS_PENUH = 0.90;
    /** Keterisian minimal prioritas Sedang. */
    public static final double BATAS_SEDANG = 0.60;

    private static final double EPS = 1e-9;

    private final String id;
    private String nama;
    private String lokasi;
    private double kapasitas; // kg
    private final List<Sampah> daftarSampah = new ArrayList<>();
    private LocalDateTime terakhirDiangkut; // null = belum pernah diangkut

    public TempatPenampungan(String id, String nama, String lokasi, double kapasitas) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("ID TPS wajib diisi.");
        }
        this.id = id;
        setNama(nama);
        setLokasi(lokasi);
        setKapasitas(kapasitas);
    }

    // ---------- Logika bisnis ----------

    /**
     * Menambah sampah ke TPS.
     * @throws KapasitasPenuhException jika volume melebihi sisa kapasitas (data tidak berubah)
     */
    public void tambahSampah(Sampah sampah) throws KapasitasPenuhException {
        double sisa = getSisaKapasitas();
        if (sampah.getVolume() > sisa + EPS) {
            throw new KapasitasPenuhException("Kapasitas TPS " + nama + " tidak cukup. Sisa kapasitas "
                    + format(sisa) + " kg, volume masuk " + format(sampah.getVolume()) + " kg.");
        }
        daftarSampah.add(sampah);
    }

    /**
     * Mengurangi isi TPS saat sampah diangkut (FIFO: sampah yang masuk lebih dulu
     * diangkut lebih dulu). Jika isi menjadi 0, daftar sampah dikosongkan.
     * @throws IllegalArgumentException jika volume tidak valid atau melebihi isi TPS
     */
    public void kurangiVolume(double volume) {
        if (volume <= 0) {
            throw new IllegalArgumentException("Volume terangkut harus lebih dari 0.");
        }
        if (volume > getVolumeTerisi() + EPS) {
            throw new IllegalArgumentException("Volume terangkut (" + format(volume)
                    + " kg) melebihi isi TPS (" + format(getVolumeTerisi()) + " kg).");
        }
        double sisaDiangkut = volume;
        List<Sampah> habis = new ArrayList<>();
        for (Sampah s : daftarSampah) {
            if (sisaDiangkut <= EPS) {
                break;
            }
            if (s.getVolume() <= sisaDiangkut + EPS) {
                sisaDiangkut -= s.getVolume();
                habis.add(s);
            } else {
                s.kurangiVolume(sisaDiangkut);
                sisaDiangkut = 0;
            }
        }
        daftarSampah.removeAll(habis);
        if (getVolumeTerisi() <= EPS) {
            kosongkan();
        }
    }

    public void kosongkan() {
        daftarSampah.clear();
    }

    /** Keterisian = volume terisi / kapasitas (0.0 sampai 1.0). */
    public double hitungKeterisian() {
        return getVolumeTerisi() / kapasitas;
    }

    /** TPS berstatus Penuh bila keterisian >= 90% (aturan 1). */
    public boolean isPenuh() {
        return hitungKeterisian() >= BATAS_PENUH - EPS;
    }

    public boolean mengandungB3() {
        for (Sampah s : daftarSampah) {
            if (s.isBerbahaya()) {
                return true;
            }
        }
        return false;
    }

    /**
     * Prioritas (aturan 2): Tinggi bila keterisian >= 90% atau berisi B3;
     * Sedang bila 60-89%; Rendah bila < 60%.
     */
    public Prioritas getPrioritas() {
        double k = hitungKeterisian();
        if (mengandungB3() || k >= BATAS_PENUH - EPS) {
            return Prioritas.TINGGI;
        }
        if (k >= BATAS_SEDANG - EPS) {
            return Prioritas.SEDANG;
        }
        return Prioritas.RENDAH;
    }

    // ---------- Getter / setter (Encapsulation) ----------

    public String getId() {
        return id;
    }

    public String getNama() {
        return nama;
    }

    public final void setNama(String nama) {
        if (nama == null || nama.isBlank()) {
            throw new IllegalArgumentException("Nama TPS wajib diisi.");
        }
        this.nama = nama.trim();
    }

    public String getLokasi() {
        return lokasi;
    }

    public final void setLokasi(String lokasi) {
        if (lokasi == null || lokasi.isBlank()) {
            throw new IllegalArgumentException("Lokasi TPS wajib diisi.");
        }
        this.lokasi = lokasi.trim();
    }

    public double getKapasitas() {
        return kapasitas;
    }

    public final void setKapasitas(double kapasitas) {
        if (kapasitas <= 0) {
            throw new IllegalArgumentException("Kapasitas harus lebih dari 0.");
        }
        if (kapasitas + EPS < getVolumeTerisi()) {
            throw new IllegalArgumentException("Kapasitas baru lebih kecil dari isi TPS saat ini.");
        }
        this.kapasitas = kapasitas;
    }

    public double getVolumeTerisi() {
        double total = 0;
        for (Sampah s : daftarSampah) {
            total += s.getVolume();
        }
        return total;
    }

    public double getSisaKapasitas() {
        return kapasitas - getVolumeTerisi();
    }

    /** Salinan hanya-baca; perubahan isi harus lewat tambahSampah()/kurangiVolume(). */
    public List<Sampah> getDaftarSampah() {
        return Collections.unmodifiableList(daftarSampah);
    }

    /** Jenis sampah yang sedang ada di TPS, misalnya [Organik, B3]. */
    public Set<String> getJenisSampah() {
        Set<String> jenis = new LinkedHashSet<>();
        for (Sampah s : daftarSampah) {
            jenis.add(s.getJenis());
        }
        return jenis;
    }

    public LocalDateTime getTerakhirDiangkut() {
        return terakhirDiangkut;
    }

    public void setTerakhirDiangkut(LocalDateTime terakhirDiangkut) {
        this.terakhirDiangkut = terakhirDiangkut;
    }

    private static String format(double angka) {
        return String.format("%.1f", angka);
    }

    @Override
    public String toString() {
        return nama + " [" + String.format("%.0f", hitungKeterisian() * 100) + "%, " + getPrioritas() + "]";
    }
}
