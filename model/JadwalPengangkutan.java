package model;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Jadwal pengangkutan (tanggal dan jam). Dibuat dan dimiliki oleh Penugasan
 * (Composition: jadwal tidak berdiri sendiri tanpa penugasan).
 */
public class JadwalPengangkutan {

    private final LocalDate tanggal;
    private final LocalTime jam;

    public JadwalPengangkutan(LocalDate tanggal, LocalTime jam) {
        if (tanggal == null || jam == null) {
            throw new IllegalArgumentException("Tanggal dan jam jadwal wajib diisi.");
        }
        this.tanggal = tanggal;
        this.jam = jam;
    }

    public LocalDate getTanggal() {
        return tanggal;
    }

    public LocalTime getJam() {
        return jam;
    }

    @Override
    public String toString() {
        return tanggal + " " + jam;
    }
}
