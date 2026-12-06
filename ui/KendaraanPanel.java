package ui;

import model.Kendaraan;
import model.MotorRodaTiga;
import model.TrukB3;
import model.TrukSampah;
import service.PengelolaSampah;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/** Data Kendaraan: tambah, hapus, ubah status (FR-02). */
public class KendaraanPanel extends Halaman {

    private final DefaultTableModel model = Tema.modelTabel("ID", "Plat nomor", "Jenis", "Kapasitas (kg)", "Status");
    private final JTable tabel = Tema.tabel(model, 4);
    private final JComboBox<String> cJenis = Tema.pilihan();
    private final JTextField fPlat = Tema.isian(12);
    private final JTextField fKapasitas = Tema.isian(8);

    public KendaraanPanel(PengelolaSampah service, Runnable ubah) {
        super(service, ubah, "Data Kendaraan");
        setBackground(Tema.BG_APP);
        setOpaque(true);

        cJenis.addItem(TrukSampah.NAMA);
        cJenis.addItem(TrukB3.NAMA);
        cJenis.addItem(MotorRodaTiga.NAMA);

        JButton tambah = Tema.tombol("Tambah", false, true);
        JButton rusak = Tema.tombol("Tandai rusak", false);
        JButton tersedia = Tema.tombol("Tandai tersedia", true);
        JButton hapus = Tema.tombol("Hapus terpilih", false);

        JPanel form = Tema.formDuaBaris(
                new Component[]{
                        Tema.kolomForm("Jenis", cJenis),
                        Tema.kolomForm("Plat nomor", fPlat),
                        Tema.kolomForm("Kapasitas (kg)", fKapasitas)
                },
                tambah, rusak, tersedia, hapus
        );
        JPanel kartuForm = Tema.kartu(new BorderLayout(0, 8));
        kartuForm.add(Tema.judulKartu("Tambah / Kelola Kendaraan"), BorderLayout.NORTH);
        kartuForm.add(form, BorderLayout.CENTER);

        JPanel kartuTabel = Tema.kartu(new BorderLayout(0, 10));
        kartuTabel.add(Tema.judulKartu("Daftar Kendaraan"), BorderLayout.NORTH);
        kartuTabel.add(Tema.gulung(tabel), BorderLayout.CENTER);

        JPanel utama = new JPanel(new BorderLayout(0, 16));
        utama.setOpaque(false);
        utama.setBorder(new EmptyBorder(16, 20, 18, 20));
        utama.add(kartuForm, BorderLayout.NORTH);
        utama.add(kartuTabel, BorderLayout.CENTER);
        add(utama, BorderLayout.CENTER);

        tambah.addActionListener(e -> tambah());
        rusak.addActionListener(e -> ubahStatus(Kendaraan.RUSAK));
        tersedia.addActionListener(e -> ubahStatus(Kendaraan.TERSEDIA));
        hapus.addActionListener(e -> hapus());
        refresh();
    }

    private String idTerpilih() {
        int r = tabel.getSelectedRow();
        if (r < 0) {
            Tema.galat(this, "Pilih satu baris kendaraan terlebih dulu.");
            return null;
        }
        return (String) model.getValueAt(r, 0);
    }

    private void tambah() {
        try {
            double kap = Tema.parseAngka(fKapasitas.getText(), "Kapasitas");
            String id = Tema.idBaru("KND", service.getDaftarKendaraan().stream().map(Kendaraan::getId).toList());
            service.tambahKendaraan(Kendaraan.buat((String) cJenis.getSelectedItem(), id, fPlat.getText(), kap));
            fPlat.setText("");
            fKapasitas.setText("");
            ubah.run();
        } catch (IllegalArgumentException ex) {
            Tema.galat(this, ex.getMessage());
        }
    }

    private void ubahStatus(String status) {
        String id = idTerpilih();
        if (id == null) {
            return;
        }
        Kendaraan k = service.ambilKendaraan(id);
        if (Kendaraan.BERTUGAS.equals(k.getStatus())) {
            Tema.galat(this, "Kendaraan sedang bertugas. Selesaikan penugasannya dulu.");
            return;
        }
        k.setStatus(status);
        ubah.run();
    }

    private void hapus() {
        String id = idTerpilih();
        if (id == null) {
            return;
        }
        try {
            service.hapusKendaraan(id);
            ubah.run();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            Tema.galat(this, ex.getMessage());
        }
    }

    @Override
    public void refresh() {
        model.setRowCount(0);
        for (Kendaraan k : service.getDaftarKendaraan()) {
            model.addRow(new Object[]{k.getId(), k.getPlatNomor(), k.getJenisKendaraan(), k.getKapasitas(), k.getStatus()});
        }
    }
}