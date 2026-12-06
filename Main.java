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
                UIManager.put("Panel.background", ui.Tema.BG_APP);
                UIManager.put("OptionPane.background", java.awt.Color.WHITE);
                UIManager.put("OptionPane.messageForeground", ui.Tema.NAVY);
                UIManager.put("Button.font", ui.Tema.F_TEBAL);
                UIManager.put("Label.font", ui.Tema.F_BIASA);
                UIManager.put("TextField.font", ui.Tema.F_BIASA);
                UIManager.put("ComboBox.font", ui.Tema.F_BIASA);
                UIManager.put("Table.font", ui.Tema.F_BIASA);
                UIManager.put("TableHeader.font", ui.Tema.F_TEBAL);
            } catch (Exception ignored) {
                // tetap pakai tampilan bawaan
            }
            new LoginFrame(akhir).setVisible(true);
        });
    }
}
