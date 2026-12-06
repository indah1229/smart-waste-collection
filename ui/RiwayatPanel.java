package ui;

import model.RiwayatPengangkutan;
import service.PengelolaSampah;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/** Riwayat / laporan pengangkutan (FR-09). */
public class RiwayatPanel extends Halaman {

    private final DefaultTableModel model =
            Tema.modelTabel("Waktu selesai", "TPS", "Jenis sampah", "Volume (kg)", "Kendaraan", "Petugas");
    private final JLabel total = new JLabel(" ");

    public RiwayatPanel(PengelolaSampah service, Runnable ubah) {
        super(service, ubah, "Riwayat / Laporan");
        setBackground(Tema.BG_APP);
        setOpaque(true);

        total.setFont(Tema.F_TEBAL);
        total.setForeground(Tema.NAVY);

        JTable tabel = Tema.tabel(model);
        tabel.setRowHeight(36);

        JPanel kartuTabel = Tema.kartu(new BorderLayout(0, 10));
        kartuTabel.add(Tema.judulKartu("Daftar Riwayat Pengangkutan"), BorderLayout.NORTH);
        kartuTabel.add(Tema.gulung(tabel), BorderLayout.CENTER);

        JPanel bawah = Tema.kartu(new FlowLayout(FlowLayout.LEFT, 10, 4));
        JLabel lencana = new JLabel("Ringkasan");
        lencana.setFont(Tema.F_TEBAL);
        lencana.setForeground(Tema.DENIM_D);
        lencana.setBackground(Tema.SOFT_BIRU);
        lencana.setOpaque(true);
        lencana.setBorder(new EmptyBorder(4, 10, 4, 10));
        bawah.add(lencana);
        bawah.add(total);

        JPanel utama = new JPanel(new BorderLayout(0, 16));
        utama.setOpaque(false);
        utama.setBorder(new EmptyBorder(16, 20, 18, 20));
        utama.add(kartuTabel, BorderLayout.CENTER);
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