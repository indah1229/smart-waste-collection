import exception.KapasitasPenuhException;
import exception.KendaraanTidakSesuaiException;
import model.Kendaraan;
import model.MotorRodaTiga;
import model.Penugasan;
import model.Petugas;
import model.TempatPenampungan;
import model.TrukB3;
import model.TrukSampah;
import service.PengelolaSampah;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Demo sederhana lewat layar teks (console) untuk mencoba model dan service
 * tanpa tampilan Swing. Jalankan file ini untuk melihat alurnya.
 */
public class Demo {

    public static void main(String[] args) throws Exception {
        PengelolaSampah pengelola = new PengelolaSampah();

        // --- Data awal ---
        pengelola.tambahTps(new TempatPenampungan("TPS-001", "TPS Pasar Induk", "Jl. Contoh No. 1", 1000));
        pengelola.tambahTps(new TempatPenampungan("TPS-002", "TPS Terminal Barat", "Jl. Contoh No. 2", 1000));
        pengelola.tambahTps(new TempatPenampungan("TPS-003", "TPS Taman Kota", "Jl. Contoh No. 3", 1000));
        pengelola.tambahKendaraan(new TrukSampah("KND-01", "B 0000 XX", 2000));
        pengelola.tambahKendaraan(new TrukB3("KND-02", "B 0000 YY", 1500));
        pengelola.tambahKendaraan(new MotorRodaTiga("KND-03", "B 0000 ZZ", 500));
        pengelola.tambahPetugas(new Petugas("PTG-01", "Petugas 1"));
        pengelola.tambahPetugas(new Petugas("PTG-02", "Petugas 2"));

        // --- UC-01 Catat sampah masuk ---
        System.out.println("== Catat sampah masuk ==");
        pengelola.catatSampah("TPS-001", "Organik", 950);   // 95% -> Penuh, prioritas Tinggi
        pengelola.catatSampah("TPS-002", "B3", 100);        // 10% tapi B3 -> prioritas Tinggi
        pengelola.catatSampah("TPS-003", "Anorganik", 350); // 35% -> Rendah
        cetakPrioritas(pengelola);

        System.out.println("\n== Volume melebihi sisa kapasitas ==");
        try {
            pengelola.catatSampah("TPS-001", "Organik", 100); // sisa hanya 50 kg
        } catch (KapasitasPenuhException e) {
            System.out.println("DITOLAK: " + e.getMessage());
        }

        // --- UC-02 Tugaskan kendaraan ---
        System.out.println("\n== Penugasan ==");
        try {
            // TPS B3 dengan Truk Sampah -> harus ditolak
            pengelola.buatPenugasan("TPS-002", "KND-01", "PTG-01", LocalDate.now(), LocalTime.of(8, 0));
        } catch (KendaraanTidakSesuaiException e) {
            System.out.println("DITOLAK: " + e.getMessage());
        }
        Penugasan p1 = pengelola.buatPenugasan("TPS-002", "KND-02", "PTG-02", LocalDate.now(), LocalTime.of(10, 0));
        System.out.println("BERHASIL: " + p1);
        Penugasan p2 = pengelola.buatPenugasan("TPS-001", "KND-01", "PTG-01", LocalDate.now(), LocalTime.of(8, 0));
        System.out.println("BERHASIL: " + p2);
        try {
            // Truk Sampah sudah Bertugas -> harus ditolak
            pengelola.buatPenugasan("TPS-003", "KND-01", "PTG-01", LocalDate.now(), LocalTime.of(13, 0));
        } catch (KendaraanTidakSesuaiException e) {
            System.out.println("DITOLAK: " + e.getMessage());
        }

        // --- UC-03 Selesaikan pengangkutan ---
        System.out.println("\n== Selesaikan pengangkutan ==");
        try {
            pengelola.selesaikanPengangkutan(p2.getId(), 1200); // isi TPS hanya 950 kg
        } catch (IllegalArgumentException e) {
            System.out.println("DITOLAK: " + e.getMessage());
        }
        pengelola.selesaikanPengangkutan(p2.getId(), 950);
        pengelola.selesaikanPengangkutan(p1.getId(), 100);
        for (Kendaraan k : pengelola.getDaftarKendaraan()) {
            System.out.println("  " + k);
        }
        System.out.println("Riwayat:");
        pengelola.getRiwayat().forEach(r -> System.out.println("  " + r));
        cetakPrioritas(pengelola);

        // --- Penyimpanan ---
        pengelola.simpan(java.nio.file.Path.of("data"));
        System.out.println("\nData tersimpan di folder 'data'.");
    }

    private static void cetakPrioritas(PengelolaSampah pengelola) {
        System.out.println("Urutan pengambilan:");
        int no = 1;
        for (TempatPenampungan t : pengelola.urutkanPrioritas()) {
            System.out.println("  " + (no++) + ". " + t + " " + t.getJenisSampah());
        }
    }
}
