package ui;

import model.RiwayatPengangkutan;
import service.PengelolaSampah;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/** Riwayat / laporan pengangkutan (FR-09). */
public class RiwayatPanel extends Halaman {

    private final DefaultTableModel model =
            Tema.modelTabel("Waktu selesai", "TPS", "Jenis sampah", "Volume (kg)", "Kendaraan", "Petugas");
    private final JLabel total = new JLabel(" ");

    public RiwayatPanel(PengelolaSampah service, Runnable ubah) {
        super(service, ubah, "Riwayat / Laporan");
        total.setFont(Tema.F_TEBAL);
        total.setForeground(Tema.NAVY);
        JPanel utama = new JPanel(new BorderLayout(0, 14));
        utama.setOpaque(false);
        utama.add(Tema.gulung(Tema.tabel(model)), BorderLayout.CENTER);
        JPanel bawah = Tema.kartu(new FlowLayout(FlowLayout.LEFT));
        bawah.add(total);
        utama.add(bawah, BorderLayout.SOUTH);
        add(utama, BorderLayout.CENTER);
        refresh();
    }

    @Override
    public void refresh() {
        model.setRowCount(0);
        double jumlah = 0;
        for (RiwayatPengangkutan r : service.getRiwayat()) {
            model.addRow(new Object[]{r.getWaktuSelesai() == null ? "-" : r.getWaktuSelesai().format(DashboardPanel.FORMAT_WAKTU),
                    r.getNamaTps(), r.getJenisSampah(), r.getVolumeTerangkut(), r.getPlatNomor(), r.getNamaPetugas()});
            jumlah += r.getVolumeTerangkut();
        }
        total.setText(String.format("Total pengangkutan: %d kali, %.1f kg", service.getRiwayat().size(), jumlah));
    }
}
