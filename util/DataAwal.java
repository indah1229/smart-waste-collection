package util;

import model.MotorRodaTiga;
import model.Petugas;
import model.TempatPenampungan;
import model.TrukB3;
import model.TrukSampah;
import service.PengelolaSampah;

/** Data contoh agar aplikasi tidak kosong saat pertama dijalankan (tanpa folder data). */
public final class DataAwal {

    private DataAwal() { }

    public static void isi(PengelolaSampah p) {
        try {
            p.tambahTps(new TempatPenampungan("TPS-001", "TPS Pasar Induk", "Jl. Pasar Induk No. 1", 1000));
            p.tambahTps(new TempatPenampungan("TPS-002", "TPS Terminal Barat", "Jl. Terminal Barat", 1000));
            p.tambahTps(new TempatPenampungan("TPS-003", "TPS Perumahan Melati", "Perumahan Melati", 1000));
            p.tambahTps(new TempatPenampungan("TPS-004", "TPS Taman Kota", "Jl. Taman Kota", 1000));
            p.tambahKendaraan(new TrukSampah("KND-001", "Z 1001 AA", 2000));
            p.tambahKendaraan(new TrukB3("KND-002", "Z 1002 AB", 1500));
            p.tambahKendaraan(new MotorRodaTiga("KND-003", "Z 1003 AC", 500));
            p.tambahPetugas(new Petugas("PTG-001", "Petugas 1"));
            p.tambahPetugas(new Petugas("PTG-002", "Petugas 2"));
            p.catatSampah("TPS-001", "Organik", 950);
            p.catatSampah("TPS-002", "B3", 100);
            p.catatSampah("TPS-003", "Anorganik", 740);
            p.catatSampah("TPS-004", "Organik", 350);
        } catch (exception.KapasitasPenuhException e) {
            throw new IllegalStateException(e);
        }
    }
}
