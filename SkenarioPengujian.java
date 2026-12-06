import exception.KapasitasPenuhException;
import exception.KendaraanTidakSesuaiException;
import model.Kendaraan;
import model.MotorRodaTiga;
import model.Penugasan;
import model.Petugas;
import model.Prioritas;
import model.TempatPenampungan;
import model.TrukB3;
import model.TrukSampah;
import service.PengelolaSampah;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Menjalankan skenario pengujian Bab V (nomor 3-12) terhadap model dan service,
 * lalu mencetak hasil aktual dan status LULUS/GAGAL.
 * Skenario 1-2 (login) diuji di tahap UI, jadi ditandai BELUM.
 *
 * Jalankan: java -cp out SkenarioPengujian
 */
public class SkenarioPengujian {

    private static int lulus = 0;
    private static int gagal = 0;

    public static void main(String[] args) throws Exception {
        System.out.println("No | Skenario                         | Hasil aktual                                   | Status");
        System.out.println("---+----------------------------------+------------------------------------------------+--------");
        catat(1, "Login dengan akun valid", "(diuji di UI)", null);
        catat(2, "Login dengan akun salah", "(diuji di UI)", null);
        skenario3();
        skenario4();
        skenario5();
        skenario6();
        skenario7();
        skenario8();
        skenario9();
        skenario10();
        skenario11();
        skenario12();
        System.out.println("\nLULUS: " + lulus + "   GAGAL: " + gagal + "   BELUM: 2 (login)");
    }

    /** Pengelola baru berisi satu TPS (kapasitas 1000), tiga kendaraan, dua petugas. */
    private static PengelolaSampah siap() {
        PengelolaSampah p = new PengelolaSampah();
        p.tambahTps(new TempatPenampungan("TPS-001", "TPS Uji", "Jl. Uji", 1000));
        p.tambahKendaraan(new TrukSampah("KND-01", "B 1 AA", 2000));
        p.tambahKendaraan(new TrukB3("KND-02", "B 2 BB", 1500));
        p.tambahKendaraan(new MotorRodaTiga("KND-03", "B 3 CC", 500));
        p.tambahPetugas(new Petugas("PTG-01", "Petugas 1"));
        p.tambahPetugas(new Petugas("PTG-02", "Petugas 2"));
        return p;
    }

    private static void skenario3() {
        PengelolaSampah p = new PengelolaSampah();
        p.tambahTps(new TempatPenampungan("TPS-009", "TPS Baru", "Jl. Baru", 1000));
        boolean ok = p.getDaftarTps().size() == 1;
        catat(3, "Tambah TPS valid (kap. 1000)", ok ? "TPS tersimpan" : "TPS tidak tersimpan", ok);
    }

    private static void skenario4() {
        try {
            new TempatPenampungan("TPS-X", "TPS Salah", "Jl. Salah", -5);
            catat(4, "Tambah TPS kapasitas negatif", "TPS dibuat (seharusnya ditolak)", false);
        } catch (IllegalArgumentException e) {
            catat(4, "Tambah TPS kapasitas negatif", "Ditolak: " + e.getMessage(), true);
        }
    }

    private static void skenario5() {
        PengelolaSampah p = siap();
        try {
            p.catatSampah("TPS-001", "Organik", 200);
            TempatPenampungan t = p.ambilTps("TPS-001");
            boolean ok = Math.round(t.hitungKeterisian() * 100) == 20 && t.getPrioritas() == Prioritas.RENDAH;
            catat(5, "Catat sampah normal (200/1000)", "Keterisian " + Math.round(t.hitungKeterisian() * 100)
                    + "%, prioritas " + t.getPrioritas(), ok);
        } catch (KapasitasPenuhException e) {
            catat(5, "Catat sampah normal (200/1000)", "Error: " + e.getMessage(), false);
        }
    }

    private static void skenario6() throws Exception {
        PengelolaSampah p = siap();
        p.catatSampah("TPS-001", "Organik", 950);
        try {
            p.catatSampah("TPS-001", "Organik", 100);
            catat(6, "Sampah melebihi sisa kapasitas", "Tersimpan (seharusnya ditolak)", false);
        } catch (KapasitasPenuhException e) {
            boolean ok = Math.round(p.ambilTps("TPS-001").getVolumeTerisi()) == 950;
            catat(6, "Sampah melebihi sisa kapasitas", "KapasitasPenuhException, isi tetap 950 kg", ok);
        }
    }

    private static void skenario7() throws Exception {
        PengelolaSampah p = siap();
        p.catatSampah("TPS-001", "Organik", 900); // tepat 90%
        TempatPenampungan t = p.ambilTps("TPS-001");
        boolean ok = t.isPenuh() && t.getPrioritas() == Prioritas.TINGGI;
        catat(7, "Status otomatis Penuh (90%)", "Penuh=" + t.isPenuh() + ", prioritas " + t.getPrioritas(), ok);
    }

    private static void skenario8() throws Exception {
        PengelolaSampah p = siap();
        p.catatSampah("TPS-001", "Organik", 400);
        Penugasan pg = p.buatPenugasan("TPS-001", "KND-01", "PTG-01", LocalDate.now(), LocalTime.of(8, 0));
        boolean ok = pg.getStatus().equals(Penugasan.DIJADWALKAN)
                && p.ambilKendaraan("KND-01").getStatus().equals(Kendaraan.BERTUGAS);
        catat(8, "Penugasan sesuai (organik+TrukSampah)", pg.getStatus() + ", kendaraan " + p.ambilKendaraan("KND-01").getStatus(), ok);
    }

    private static void skenario9() throws Exception {
        PengelolaSampah p = siap();
        p.catatSampah("TPS-001", "B3", 100);
        try {
            p.buatPenugasan("TPS-001", "KND-01", "PTG-01", LocalDate.now(), LocalTime.of(8, 0));
            catat(9, "TPS B3 dengan TrukSampah", "Dibuat (seharusnya ditolak)", false);
        } catch (KendaraanTidakSesuaiException e) {
            catat(9, "TPS B3 dengan TrukSampah", "KendaraanTidakSesuaiException", p.getDaftarPenugasan().isEmpty());
        }
    }

    private static void skenario10() throws Exception {
        PengelolaSampah p = siap();
        p.catatSampah("TPS-001", "Organik", 300);
        p.ambilKendaraan("KND-01").setStatus(Kendaraan.BERTUGAS);
        try {
            p.buatPenugasan("TPS-001", "KND-01", "PTG-01", LocalDate.now(), LocalTime.of(8, 0));
            catat(10, "Kendaraan sedang bertugas", "Dibuat (seharusnya ditolak)", false);
        } catch (KendaraanTidakSesuaiException e) {
            catat(10, "Kendaraan sedang bertugas", "Ditolak: " + e.getMessage(), true);
        }
    }

    private static void skenario11() throws Exception {
        PengelolaSampah p = siap();
        p.catatSampah("TPS-001", "Organik", 500);
        Penugasan pg = p.buatPenugasan("TPS-001", "KND-01", "PTG-01", LocalDate.now(), LocalTime.of(8, 0));
        p.selesaikanPengangkutan(pg.getId(), 300);
        boolean ok = Math.round(p.ambilTps("TPS-001").getVolumeTerisi()) == 200
                && p.getRiwayat().size() == 1
                && p.ambilKendaraan("KND-01").isTersedia()
                && pg.getStatus().equals(Penugasan.SELESAI);
        catat(11, "Selesaikan pengangkutan (300 kg)", "Isi TPS " + Math.round(p.ambilTps("TPS-001").getVolumeTerisi())
                + " kg, riwayat " + p.getRiwayat().size() + ", kendaraan " + p.ambilKendaraan("KND-01").getStatus(), ok);
    }

    private static void skenario12() throws Exception {
        // Simpan ke folder sementara, "tutup aplikasi", lalu muat ke objek baru.
        PengelolaSampah p = siap();
        p.tambahTps(new TempatPenampungan("TPS-002", "TPS Dua", "Jl. Dua", 800));
        p.catatSampah("TPS-001", "Organik", 500);
        p.catatSampah("TPS-002", "B3", 120);
        Penugasan pg = p.buatPenugasan("TPS-001", "KND-01", "PTG-01", LocalDate.now(), LocalTime.of(8, 0));
        p.selesaikanPengangkutan(pg.getId(), 200);
        Penugasan pg2 = p.buatPenugasan("TPS-002", "KND-02", "PTG-02", LocalDate.now(), LocalTime.of(10, 0));

        Path folder = Files.createTempDirectory("swc-uji");
        p.simpan(folder);

        PengelolaSampah baru = new PengelolaSampah();
        baru.muat(folder);
        boolean ok = baru.getDaftarTps().size() == 2
                && baru.getDaftarKendaraan().size() == 3
                && baru.getDaftarPetugas().size() == 2
                && baru.getDaftarPenugasan().size() == 2
                && baru.getRiwayat().size() == 1
                && Math.round(baru.ambilTps("TPS-001").getVolumeTerisi()) == 300
                && baru.ambilTps("TPS-002").mengandungB3()
                && baru.ambilKendaraan("KND-02").getStatus().equals(Kendaraan.BERTUGAS)
                && baru.ambilPenugasan(pg2.getId()).getStatus().equals(Penugasan.DIJADWALKAN);
        catat(12, "Persistensi data (simpan lalu muat)", "TPS " + baru.getDaftarTps().size() + ", penugasan "
                + baru.getDaftarPenugasan().size() + ", riwayat " + baru.getRiwayat().size()
                + ", isi TPS-001 " + Math.round(baru.ambilTps("TPS-001").getVolumeTerisi()) + " kg", ok);
    }

    private static void catat(int no, String skenario, String hasil, Boolean lulusAtauNull) {
        String status = lulusAtauNull == null ? "BELUM" : (lulusAtauNull ? "LULUS" : "GAGAL");
        if (lulusAtauNull != null) {
            if (lulusAtauNull) {
                lulus++;
            } else {
                gagal++;
            }
        }
        System.out.printf("%2d | %-32s | %-46s | %s%n", no, potong(skenario, 32), potong(hasil, 46), status);
    }

    private static String potong(String s, int maks) {
        return s.length() <= maks ? s : s.substring(0, maks - 1) + "…";
    }
}
