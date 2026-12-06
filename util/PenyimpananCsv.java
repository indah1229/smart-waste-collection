package util;

import exception.KapasitasPenuhException;
import model.Kendaraan;
import model.Penugasan;
import model.Petugas;
import model.RiwayatPengangkutan;
import model.Sampah;
import model.TempatPenampungan;
import service.PengelolaSampah;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Menyimpan dan memuat data ke file teks CSV (pemisah titik koma ';' supaya
 * langsung terbaca rapi di Excel versi Indonesia).
 *
 * File: tps.csv, kendaraan.csv, petugas.csv, penugasan.csv, riwayat.csv
 * Baris pertama setiap file adalah judul kolom.
 */
public final class PenyimpananCsv {

    private static final String PEMISAH = ";";

    private PenyimpananCsv() {
    }

    // ==================== SIMPAN ====================

    public static void simpan(Path folder, PengelolaSampah pengelola) throws IOException {
        Files.createDirectories(folder);

        List<String> tps = new ArrayList<>();
        tps.add("id;nama;lokasi;kapasitas;terakhirDiangkut;sampah");
        for (TempatPenampungan t : pengelola.getDaftarTps()) {
            StringBuilder sampah = new StringBuilder();
            for (Sampah s : t.getDaftarSampah()) {
                if (sampah.length() > 0) {
                    sampah.append('|');
                }
                sampah.append(s.getJenis()).append(':').append(s.getVolume());
            }
            tps.add(String.join(PEMISAH, bersih(t.getId()), bersih(t.getNama()), bersih(t.getLokasi()),
                    String.valueOf(t.getKapasitas()),
                    t.getTerakhirDiangkut() == null ? "" : t.getTerakhirDiangkut().toString(),
                    sampah.toString()));
        }
        tulis(folder.resolve("tps.csv"), tps);

        List<String> kendaraan = new ArrayList<>();
        kendaraan.add("id;jenis;platNomor;kapasitas;status");
        for (Kendaraan k : pengelola.getDaftarKendaraan()) {
            kendaraan.add(String.join(PEMISAH, bersih(k.getId()), k.getJenisKendaraan(),
                    bersih(k.getPlatNomor()), String.valueOf(k.getKapasitas()), k.getStatus()));
        }
        tulis(folder.resolve("kendaraan.csv"), kendaraan);

        List<String> petugas = new ArrayList<>();
        petugas.add("id;nama;peran");
        for (Petugas p : pengelola.getDaftarPetugas()) {
            petugas.add(String.join(PEMISAH, bersih(p.getId()), bersih(p.getNama()), bersih(p.getPeran())));
        }
        tulis(folder.resolve("petugas.csv"), petugas);

        List<String> penugasan = new ArrayList<>();
        penugasan.add("id;idTps;idKendaraan;idPetugas;tanggal;jam;status;volumeTerangkut");
        for (Penugasan p : pengelola.getDaftarPenugasan()) {
            penugasan.add(String.join(PEMISAH, p.getId(), p.getTps().getId(), p.getKendaraan().getId(),
                    p.getPetugas().getId(), p.getJadwal().getTanggal().toString(),
                    p.getJadwal().getJam().toString(), p.getStatus(),
                    String.valueOf(p.getVolumeTerangkut())));
        }
        tulis(folder.resolve("penugasan.csv"), penugasan);

        List<String> riwayat = new ArrayList<>();
        riwayat.add("idPenugasan;waktuSelesai;namaTps;jenisSampah;volumeTerangkut;platNomor;namaPetugas");
        for (RiwayatPengangkutan r : pengelola.getRiwayat()) {
            riwayat.add(String.join(PEMISAH, r.getIdPenugasan(), r.getWaktuSelesai().toString(),
                    bersih(r.getNamaTps()), bersih(r.getJenisSampah()),
                    String.valueOf(r.getVolumeTerangkut()), bersih(r.getPlatNomor()),
                    bersih(r.getNamaPetugas())));
        }
        tulis(folder.resolve("riwayat.csv"), riwayat);
    }

    // ==================== MUAT ====================

    /** Mengisi pengelola dari file. File yang belum ada dilewati (dianggap kosong). */
    public static void muat(Path folder, PengelolaSampah pengelola) throws IOException {
        try {
            for (String[] f : baca(folder.resolve("petugas.csv"))) {
                pengelola.tambahPetugas(new Petugas(f[0], f[1], f[2]));
            }
            for (String[] f : baca(folder.resolve("kendaraan.csv"))) {
                Kendaraan k = Kendaraan.buat(f[1], f[0], f[2], Double.parseDouble(f[3]));
                k.setStatus(f[4]);
                pengelola.tambahKendaraan(k);
            }
            for (String[] f : baca(folder.resolve("tps.csv"))) {
                TempatPenampungan t = new TempatPenampungan(f[0], f[1], f[2], Double.parseDouble(f[3]));
                if (!f[5].isEmpty()) {
                    for (String item : f[5].split("\\|")) {
                        String[] bagian = item.split(":");
                        t.tambahSampah(Sampah.buat(bagian[0], Double.parseDouble(bagian[1])));
                    }
                }
                if (!f[4].isEmpty()) {
                    t.setTerakhirDiangkut(LocalDateTime.parse(f[4]));
                }
                pengelola.tambahTps(t);
            }
            for (String[] f : baca(folder.resolve("penugasan.csv"))) {
                Penugasan p = new Penugasan(f[0], pengelola.ambilTps(f[1]), pengelola.ambilKendaraan(f[2]),
                        pengelola.ambilPetugas(f[3]), LocalDate.parse(f[4]), LocalTime.parse(f[5]));
                p.pulihkan(f[6], Double.parseDouble(f[7]));
                pengelola.pulihkanPenugasan(p);
            }
            for (String[] f : baca(folder.resolve("riwayat.csv"))) {
                pengelola.pulihkanRiwayat(new RiwayatPengangkutan(f[0], LocalDateTime.parse(f[1]), f[2], f[3],
                        Double.parseDouble(f[4]), f[5], f[6]));
            }
        } catch (KapasitasPenuhException | RuntimeException e) {
            throw new IOException("Data tersimpan rusak atau tidak konsisten: " + e.getMessage(), e);
        }
    }

    // ==================== Pembantu ====================

    private static void tulis(Path berkas, List<String> baris) throws IOException {
        Files.write(berkas, baris, StandardCharsets.UTF_8);
    }

    /** Membaca file tanpa baris judul; mengembalikan daftar kolom per baris. */
    private static List<String[]> baca(Path berkas) throws IOException {
        List<String[]> hasil = new ArrayList<>();
        if (!Files.exists(berkas)) {
            return hasil;
        }
        List<String> baris = Files.readAllLines(berkas, StandardCharsets.UTF_8);
        for (int i = 1; i < baris.size(); i++) { // lewati judul
            if (!baris.get(i).isBlank()) {
                hasil.add(baris.get(i).split(PEMISAH, -1));
            }
        }
        return hasil;
    }

    /** Membuang karakter yang akan merusak format file. */
    private static String bersih(String teks) {
        return teks.replace(';', ',').replace('\n', ' ').replace('\r', ' ');
    }
}
