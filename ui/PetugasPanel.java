package ui;

import model.Petugas;
import service.PengelolaSampah;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/** Data Petugas: tambah dan hapus (FR-03). */
public class PetugasPanel extends Halaman {

    private final DefaultTableModel model = Tema.modelTabel("ID", "Nama", "Peran");
    private final JTable tabel = Tema.tabel(model);
    private final JTextField fNama = Tema.isian(18);
    private final JTextField fPeran = Tema.isian(18);

    public PetugasPanel(PengelolaSampah service, Runnable ubah) {
        super(service, ubah, "Data Petugas");
        setBackground(Tema.BG_APP);
        setOpaque(true);

        fPeran.setText("Petugas Pengangkut");

        JButton tambah = Tema.tombol("Tambah", false, true);
        JButton hapus = Tema.tombol("Hapus terpilih", false);

        JPanel form = Tema.formDuaBaris(
                new Component[]{
                        Tema.kolomForm("Nama", fNama),
                        Tema.kolomForm("Peran", fPeran)
                },
                tambah, hapus
        );
        JPanel kartuForm = Tema.kartu(new BorderLayout(0, 8));
        kartuForm.add(Tema.judulKartu("Tambah / Kelola Petugas"), BorderLayout.NORTH);
        kartuForm.add(form, BorderLayout.CENTER);

        JPanel kartuTabel = Tema.kartu(new BorderLayout(0, 10));
        kartuTabel.add(Tema.judulKartu("Daftar Petugas"), BorderLayout.NORTH);
        kartuTabel.add(Tema.gulung(tabel), BorderLayout.CENTER);

        JPanel utama = new JPanel(new BorderLayout(0, 16));
        utama.setOpaque(false);
        utama.setBorder(new EmptyBorder(16, 20, 18, 20));
        utama.add(kartuForm, BorderLayout.NORTH);
        utama.add(kartuTabel, BorderLayout.CENTER);
        add(utama, BorderLayout.CENTER);

        tambah.addActionListener(e -> {
            try {
                String id = Tema.idBaru("PTG", service.getDaftarPetugas().stream().map(Petugas::getId).toList());
                Petugas p = new Petugas(id, fNama.getText());
                p.setPeran(fPeran.getText());
                service.tambahPetugas(p);
                fNama.setText("");
                ubah.run();
            } catch (IllegalArgumentException ex) {
                Tema.galat(this, ex.getMessage());
            }
        });
        hapus.addActionListener(e -> {
            int r = tabel.getSelectedRow();
            if (r < 0) {
                Tema.galat(this, "Pilih satu baris petugas terlebih dulu.");
                return;
            }
            try {
                service.hapusPetugas((String) model.getValueAt(r, 0));
                ubah.run();
            } catch (IllegalArgumentException | IllegalStateException ex) {
                Tema.galat(this, ex.getMessage());
            }
        });
        refresh();
    }

    @Override
    public void refresh() {
        model.setRowCount(0);
        for (Petugas p : service.getDaftarPetugas()) {
            model.addRow(new Object[]{p.getId(), p.getNama(), p.getPeran()});
        }
    }
}