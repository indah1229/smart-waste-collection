import service.PengelolaSampah;
import ui.LoginFrame;
import util.DataAwal;

import javax.swing.*;
import java.nio.file.Files;
import java.nio.file.Path;

/** Titik masuk aplikasi Swing. Data dimuat dari folder 'data' bila ada, jika tidak diisi data contoh. */
public class Main {

    public static void main(String[] args) {
        PengelolaSampah service = new PengelolaSampah();
        Path folder = Path.of("data");
        try {
            if (Files.exists(folder.resolve("tps.csv"))) {
                service.muat(folder);
            } else {
                DataAwal.isi(service);
            }
        } catch (Exception e) {
            System.err.println("Gagal memuat data, memakai data contoh: " + e.getMessage());
            service = new PengelolaSampah();
            DataAwal.isi(service);
        }
        PengelolaSampah akhir = service;
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignored) {
                // tetap pakai tampilan bawaan
            }
            new LoginFrame(akhir).setVisible(true);
        });
    }
}
